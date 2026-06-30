import { v2 as cloudinary } from 'cloudinary';

cloudinary.config({
  cloud_name: process.env.CLOUDINARY_CLOUD_NAME || '',
  api_key: process.env.CLOUDINARY_API_KEY || '',
  api_secret: process.env.CLOUDINARY_API_SECRET || ''
});

/**
 * Uploads a local video/file path directly to Cloudinary storage buckets
 */
export async function uploadVideoToCloudinary(filePath: string, publicId?: string): Promise<string> {
  if (!process.env.CLOUDINARY_API_KEY) {
    console.warn('Cloudinary not configured. Returning simulated CDN link.');
    return `https://res.cloudinary.com/demo/video/upload/v1633964697/${publicId || 'sample_viral_short'}.mp4`;
  }

  try {
    const result = await cloudinary.uploader.upload(filePath, {
      resource_type: 'video',
      public_id: publicId,
      folder: 'viralclips_ai'
    });
    return result.secure_url;
  } catch (error) {
    console.error('Cloudinary upload failed:', error);
    throw error;
  }
}
