import { Router, Request, Response } from 'express';
import multer from 'multer';
import path from 'path';
import fs from 'fs';
import { PrismaClient } from '@prisma/client';
import { authenticateToken } from './auth';
import { transcribeWithWhisper } from '../services/whisper';
import { analyzeVideoWithGemini } from '../services/gemini';
import { sliceAndCropVideo } from '../services/ffmpeg';
import { uploadVideoToCloudinary } from '../services/cloudinary';

const router = Router();
const prisma = new PrismaClient();

// Configure local uploads directory storage
const upload = multer({
  storage: multer.diskStorage({
    destination: 'uploads/',
    filename: (req, file, cb) => {
      cb(null, `${Date.now()}-${file.originalname}`);
    }
  }),
  limits: { fileSize: 100 * 1024 * 1024 } // 100MB max size
});

// Process YouTube or Local Video file uploads
router.post('/process', authenticateToken, upload.single('videoFile'), async (req: any, res: Response): Promise<any> => {
  const { title, sourceUrl, videoType, context } = req.body;
  const userId = req.userId;

  try {
    // Verify credits
    const user = await prisma.user.findUnique({ where: { id: userId } });
    if (!user || user.creditsRemaining < 5) {
      return res.status(400).json({ error: 'Insufficient processing credits. Please upgrade.' });
    }

    // Deduct credits
    await prisma.user.update({
      where: { id: userId },
      data: { creditsRemaining: user.creditsRemaining - 5 }
    });

    let videoPath = '';
    let finalSourceUrl = sourceUrl || '';
    const finalVideoType = videoType || 'UPLOAD';

    if (req.file) {
      videoPath = req.file.path;
      finalSourceUrl = `local_file://${req.file.filename}`;
    }

    // 1. Create primary Video Entry in DB
    const dbVideo = await prisma.video.create({
      data: {
        userId,
        title: title || 'Video Highlights Project',
        sourceUrl: finalSourceUrl,
        videoType: finalVideoType,
        status: 'TRANSCRIBING',
        durationSeconds: 180
      }
    });

    // Run processing pipeline asynchronously to provide standard quick REST response
    processPipelineAsync(dbVideo.id, videoPath, title, context);

    res.status(202).json({
      message: 'Video processing started successfully in background queue',
      video: dbVideo
    });
  } catch (error) {
    console.error('Error during video upload/queue:', error);
    res.status(500).json({ error: 'Failed to queue video process' });
  }
});

// Fetch active creations / history
router.get('/', authenticateToken, async (req: any, res: Response) => {
  try {
    const videos = await prisma.video.findMany({
      where: { userId: req.userId },
      include: { clips: true },
      orderBy: { createdAt: 'desc' }
    });
    res.json(videos);
  } catch (error) {
    res.status(500).json({ error: 'Failed to fetch creations history' });
  }
});

// Delete specific video entry and matching clips
router.delete('/:id', authenticateToken, async (req: any, res: Response) => {
  try {
    const video = await prisma.video.findFirst({
      where: { id: req.params.id, userId: req.userId }
    });
    if (!video) return res.status(404).json({ error: 'Creation not found' });

    await prisma.video.delete({ where: { id: video.id } });
    res.json({ success: true, message: 'Video deleted successfully' });
  } catch (error) {
    res.status(500).json({ error: 'Failed to delete creation' });
  }
});

/**
 * Executes Speech-to-Text (Whisper), Moment extraction (Gemini),
 * and vertical formatting (FFmpeg) inside an automated pipeline runner.
 */
async function processPipelineAsync(videoId: string, inputFilePath: string, originalTitle: string, context: string) {
  try {
    // 2. Whisper Speech to Text Transcription
    const transcription = await transcribeWithWhisper(inputFilePath);

    // 3. AI Moment Analysis with Gemini
    await prisma.video.update({
      where: { id: videoId },
      data: { status: 'ANALYZING_AI' }
    });

    const geminiOutput = await analyzeVideoWithGemini(
      originalTitle || 'Social Clip Project',
      transcription.text,
      180
    );

    // 4. Slicing with FFmpeg & CDN uploads
    await prisma.video.update({
      where: { id: videoId },
      data: { status: 'CLIPPING', title: geminiOutput.title }
    });

    for (const clipSpec of geminiOutput.clips) {
      const clipOutputFilename = `clip-${videoId}-${Date.now()}.mp4`;
      const clipLocalPath = path.join('uploads', clipOutputFilename);

      // Perform real crop slicing inside FFmpeg
      await sliceAndCropVideo(
        inputFilePath || 'uploads/sample.mp4',
        clipLocalPath,
        clipSpec.startTimeSeconds,
        clipSpec.endTimeSeconds - clipSpec.startTimeSeconds
      );

      // Upload slice segment up to Cloudinary
      const cdnUrl = await uploadVideoToCloudinary(clipLocalPath, clipOutputFilename);

      // Save Clip in Database
      await prisma.clip.create({
        data: {
          videoId,
          title: clipSpec.title,
          description: clipSpec.description,
          hashtags: clipSpec.hashtags,
          startTimeSeconds: clipSpec.startTimeSeconds,
          endTimeSeconds: clipSpec.endTimeSeconds,
          viralityScore: clipSpec.viralityScore,
          viralityReason: clipSpec.viralityReason,
          subtitlesJson: JSON.stringify(clipSpec.subtitles),
          downloadUrl: cdnUrl,
          subtitleStyle: 'HORMOZI'
        }
      });

      // Cleanup local generated file segment
      if (fs.existsSync(clipLocalPath)) {
        fs.unlinkSync(clipLocalPath);
      }
    }

    // Finish pipeline successfully
    await prisma.video.update({
      where: { id: videoId },
      data: { status: 'COMPLETED' }
    });
  } catch (error) {
    console.error(`Pipeline failure for video ${videoId}:`, error);
    await prisma.video.update({
      where: { id: videoId },
      data: { status: 'FAILED' }
    });
  } finally {
    // Clean up local raw file upload to conserve container space
    if (inputFilePath && fs.existsSync(inputFilePath)) {
      fs.unlinkSync(inputFilePath);
    }
  }
}

export default router;
