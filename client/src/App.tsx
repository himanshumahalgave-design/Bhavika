import React, { useState, useEffect, useRef } from 'react';
import {
  Sparkles,
  Upload,
  Link,
  Play,
  Pause,
  Download,
  Settings,
  LogOut,
  Plus,
  Trash2,
  TrendingUp,
  Info,
  CreditCard,
  Check,
  ChevronRight,
  Database,
  Users,
  Video as VideoIcon,
  Moon,
  Sun,
  ShieldCheck,
  Mail,
  Loader2,
  Volume2
} from 'lucide-react';

// Interfaces mapping shared module schema
interface User {
  id: string;
  email: string;
  name: string;
  subscriptionTier: 'FREE' | 'CREATOR_PRO' | 'STUDIO_MAX';
  creditsRemaining: number;
}

interface WordSubtitle {
  word: string;
  startMs: number;
  endMs: number;
}

interface Clip {
  id: string;
  title: string;
  description: string;
  hashtags: string;
  startTimeSeconds: number;
  endTimeSeconds: number;
  viralityScore: number;
  viralityReason: string;
  subtitles: WordSubtitle[];
  subtitleStyle: 'HORMOZI' | 'MRBEAST' | 'MINIMAL';
  language: string;
  downloadUrl?: string;
}

interface Video {
  id: string;
  title: string;
  sourceUrl: string;
  videoType: 'UPLOAD' | 'YOUTUBE';
  durationSeconds: number;
  status: 'QUEUED' | 'TRANSCRIBING' | 'ANALYZING_AI' | 'CLIPPING' | 'COMPLETED' | 'FAILED';
  clips: Clip[];
}

export default function App() {
  const [currentScreen, setCurrentScreen] = useState<'login' | 'dashboard' | 'upload' | 'editor' | 'pricing' | 'admin'>('login');
  const [isDark, setIsDark] = useState(true);

  // Auth States
  const [user, setUser] = useState<User | null>({
    id: 'user-default',
    email: 'creator@clipai.io',
    name: 'Viral Creator',
    subscriptionTier: 'FREE',
    creditsRemaining: 30
  });
  const [emailInput, setEmailInput] = useState('creator@clipai.io');
  const [nameInput, setNameInput] = useState('Viral Creator');
  const [isSignUp, setIsSignUp] = useState(false);

  // Dashboard Data
  const [videos, setVideos] = useState<Video[]>([
    {
      id: 'vid-sample-joe-rogan',
      title: 'Joe Rogan Experience #2140 - AI Revolution & Human Future',
      sourceUrl: 'https://www.youtube.com/watch?v=sample_rogan',
      videoType: 'YOUTUBE',
      durationSeconds: 1200,
      status: 'COMPLETED',
      clips: [
        {
          id: 'clip-r1',
          title: 'The Terrifying Speed of Artificial Intelligence',
          description: 'Joe and his guest dive into why the current AI scaling law is different than anything humans have ever engineered. Growth is not linear, it is vertical.',
          hashtags: '#joerogan #jre #ai #singularity #viral',
          startTimeSeconds: 12,
          endTimeSeconds: 32,
          viralityScore: 98,
          viralityReason: 'High emotional resonance and immediate attention grabber. Mentions famous figures.',
          subtitles: [
            { word: 'You', startMs: 0, endMs: 300 },
            { word: 'know,', startMs: 300, endMs: 600 },
            { word: 'I', startMs: 600, endMs: 800 },
            { word: 'was', startMs: 800, endMs: 1100 },
            { word: 'talking', startMs: 1100, endMs: 1500 },
            { word: 'to', startMs: 1500, endMs: 1700 },
            { word: 'some', startMs: 1700, endMs: 1900 },
            { word: 'experts', startMs: 1900, endMs: 2400 },
            { word: 'about', startMs: 2400, endMs: 2600 },
            { word: 'this,', startMs: 2600, endMs: 3000 },
            { word: 'and', startMs: 3000, endMs: 3200 },
            { word: 'they', startMs: 3200, endMs: 3400 },
            { word: 'are', startMs: 3400, endMs: 3600 },
            { word: 'genuinely', startMs: 3600, endMs: 4200 },
            { word: 'terrified.', startMs: 4200, endMs: 5000 }
          ],
          subtitleStyle: 'HORMOZI',
          language: 'English',
          downloadUrl: '#'
        },
        {
          id: 'clip-r2',
          title: 'Why Humanoid Robots are Releasing in 2026',
          description: 'The hardware is finally catching up to the software. Humanoid robotics is about to replace basic labor inside factory lines.',
          hashtags: '#robotics #tesla #futuretech #engineering #joerogan',
          startTimeSeconds: 180,
          endTimeSeconds: 198,
          viralityScore: 94,
          viralityReason: 'Visual conceptualization and tech release window targets high curiosity audiences.',
          subtitles: [
            { word: 'Think', startMs: 0, endMs: 300 },
            { word: 'about', startMs: 300, endMs: 600 },
            { word: 'the', startMs: 600, endMs: 800 },
            { word: 'sheer', startMs: 800, endMs: 1100 },
            { word: 'number', startMs: 1100, endMs: 1500 },
            { word: 'of', startMs: 1500, endMs: 1700 },
            { word: 'humanoid', startMs: 1700, endMs: 2200 },
            { word: 'robots.', startMs: 2200, endMs: 3000 }
          ],
          subtitleStyle: 'MRBEAST',
          language: 'English',
          downloadUrl: '#'
        }
      ]
    }
  ]);

  // Upload States
  const [uploadMode, setUploadMode] = useState<'YOUTUBE' | 'FILE'>('YOUTUBE');
  const [videoTitle, setVideoTitle] = useState('');
  const [sourceUrl, setSourceUrl] = useState('https://www.youtube.com/watch?v=9v0XvV0Zg10');
  const [selectedFile, setSelectedFile] = useState<string | null>(null);
  const [customContext, setCustomContext] = useState('');

  // Editor States
  const [selectedVideo, setSelectedVideo] = useState<Video | null>(null);
  const [selectedClip, setSelectedClip] = useState<Clip | null>(null);
  const [activePlaybackTimeMs, setActivePlaybackTimeMs] = useState(0);
  const [isPlaying, setIsPlaying] = useState(false);
  const [showMetadata, setShowMetadata] = useState(false);
  const [isExporting, setIsExporting] = useState(false);
  const [exportProgress, setExportProgress] = useState(0);

  // Background Processing states
  const [isProcessing, setIsProcessing] = useState(false);
  const [processingProgress, setProcessingProgress] = useState(0);
  const [processingStatusText, setProcessingStatusText] = useState('');

  // Pricing / Stripe checkout simulation states
  const [selectedTier, setSelectedTier] = useState<string | null>(null);
  const [isPaying, setIsPaying] = useState(false);

  // Local state ticker for active playback subtitle sync
  useEffect(() => {
    let timer: any;
    if (isPlaying && selectedClip) {
      const clipDurationMs = (selectedClip.endTimeSeconds - selectedClip.startTimeSeconds) * 1000;
      timer = setInterval(() => {
        setActivePlaybackTimeMs((prev) => {
          if (prev >= clipDurationMs) {
            return 0; // Loop playback
          }
          return prev + 100;
        });
      }, 100);
    }
    return () => clearInterval(timer);
  }, [isPlaying, selectedClip]);

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault();
    setUser({
      id: 'user-' + Date.now(),
      email: emailInput,
      name: nameInput,
      subscriptionTier: 'FREE',
      creditsRemaining: 30
    });
    setCurrentScreen('dashboard');
  };

  const handleFileUploadSimulate = () => {
    setSelectedFile('finance_coaching_interview_2026.mp4');
    if (!videoTitle) setVideoTitle('Finance Coaching Interview');
  };

  const startPipelineProcessing = () => {
    if (!user) return;
    if (user.creditsRemaining < 5) {
      alert('Insufficient processing credits! Please upgrade.');
      setCurrentScreen('pricing');
      return;
    }

    // Deduct credits
    setUser({ ...user, creditsRemaining: user.creditsRemaining - 5 });
    setIsProcessing(true);
    setProcessingProgress(15);
    setProcessingStatusText('Connecting to upload servers...');
    setCurrentScreen('dashboard');

    setTimeout(() => {
      setProcessingProgress(35);
      setProcessingStatusText('Extracting audio and formatting tracks...');
    }, 1500);

    setTimeout(() => {
      setProcessingProgress(65);
      setProcessingStatusText('Analyzing best viral hooks with Gemini AI...');
    }, 3000);

    setTimeout(() => {
      setProcessingProgress(85);
      setProcessingStatusText('Slicing 9:16 vertical video layers...');
    }, 4500);

    setTimeout(() => {
      const newVideoId = 'vid-' + Date.now();
      const newVideo: Video = {
        id: newVideoId,
        title: videoTitle || (uploadMode === 'YOUTUBE' ? 'YouTube Podcast Highlight' : 'Local Video File'),
        sourceUrl: uploadMode === 'YOUTUBE' ? sourceUrl : 'local_file://' + selectedFile,
        videoType: uploadMode,
        durationSeconds: 180,
        status: 'COMPLETED',
        clips: [
          {
            id: 'clip-new-1',
            title: 'Why Adaptability Rules in 2026',
            description: 'The complete framework of remaining relevant through exponential technology curves.',
            hashtags: '#future #ai #growth #mindset',
            startTimeSeconds: 15,
            endTimeSeconds: 35,
            viralityScore: 97,
            viralityReason: 'Strong hook, conversational flow, and clear, structured logic.',
            subtitles: [
              { word: 'You', startMs: 0, endMs: 300 },
              { word: 'have', startMs: 300, endMs: 500 },
              { word: 'to', startMs: 500, endMs: 700 },
              { word: 'adapt', startMs: 700, endMs: 1200 },
              { word: 'to', startMs: 1200, endMs: 1400 },
              { word: 'thrive.', startMs: 1400, endMs: 2000 }
            ],
            subtitleStyle: 'HORMOZI',
            language: 'English',
            downloadUrl: '#'
          }
        ]
      };

      setVideos([newVideo, ...videos]);
      setIsProcessing(false);
      setProcessingProgress(0);
      setProcessingStatusText('');
      // Clean upload form
      setVideoTitle('');
      setSelectedFile(null);
    }, 6000);
  };

  const handleStripeCheckoutSimulate = () => {
    setIsPaying(true);
    setTimeout(() => {
      setIsPaying(false);
      if (user && selectedTier) {
        setUser({
          ...user,
          subscriptionTier: selectedTier === 'creator_pro' ? 'CREATOR_PRO' : 'STUDIO_MAX',
          creditsRemaining: user.creditsRemaining + (selectedTier === 'creator_pro' ? 150 : 500)
        });
      }
      setSelectedTier(null);
      setCurrentScreen('dashboard');
    }, 2000);
  };

  const handleExportSimulate = () => {
    setIsExporting(true);
    setExportProgress(10);
    const interval = setInterval(() => {
      setExportProgress((prev) => {
        if (prev >= 100) {
          clearInterval(interval);
          setTimeout(() => {
            setIsExporting(false);
            alert('Your 9:16 short clip was successfully exported and burned with style templates!');
          }, 800);
          return 100;
        }
        return prev + 15;
      });
    }, 300);
  };

  // Find currently active word in playback subtitle array
  const getActiveWord = () => {
    if (!selectedClip) return '';
    const wordObj = selectedClip.subtitles.find(
      (sub) => activePlaybackTimeMs >= sub.startMs && activePlaybackTimeMs <= sub.endMs
    );
    return wordObj ? wordObj.word : '';
  };

  const activeWord = getActiveWord();

  return (
    <div className={`min-h-screen ${isDark ? 'bg-darkBg text-white' : 'bg-slate-50 text-slate-900'} transition-colors duration-200 font-sans`}>
      {/* HEADER NAVBAR */}
      {currentScreen !== 'login' && (
        <header className="border-b border-white/5 backdrop-blur-md sticky top-0 z-40 bg-darkBg/90 px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3 cursor-pointer" onClick={() => setCurrentScreen('dashboard')}>
            <div className="bg-neonGreen/10 border border-neonGreen/30 p-2 rounded-xl">
              <Sparkles className="w-5 h-5 text-[#00FFCC]" />
            </div>
            <span className="font-extrabold tracking-wider text-xl bg-gradient-to-r from-white via-slate-300 to-neonGreen bg-clip-text text-transparent">
              VIRALCLIP AI
            </span>
          </div>

          <div className="flex items-center gap-4">
            <button
              onClick={() => setIsDark(!isDark)}
              className="p-2.5 rounded-xl border border-white/5 hover:bg-white/5 transition-colors text-slate-400"
            >
              {isDark ? <Sun className="w-4 h-4 text-[#00FFCC]" /> : <Moon className="w-4 h-4 text-indigo-600" />}
            </button>

            {user?.subscriptionTier === 'FREE' && (
              <button
                onClick={() => setCurrentScreen('pricing')}
                className="bg-[#00FFCC]/10 hover:bg-[#00FFCC]/20 border border-[#00FFCC]/30 text-[#00FFCC] font-bold px-4 py-2 rounded-xl text-xs tracking-wider transition-colors flex items-center gap-1.5"
              >
                <CreditCard className="w-3.5 h-3.5" />
                UPGRADE
              </button>
            )}

            <button
              onClick={() => setCurrentScreen('admin')}
              className="p-2.5 rounded-xl border border-white/5 hover:bg-white/5 transition-colors text-slate-400"
              title="Admin Console"
            >
              <Settings className="w-4 h-4" />
            </button>

            <div className="h-6 w-[1px] bg-white/10" />

            <div className="flex items-center gap-3">
              <div className="text-right hidden sm:block">
                <p className="text-sm font-bold text-white">{user?.name}</p>
                <p className="text-xs text-slate-400 uppercase tracking-wider font-semibold">
                  {user?.subscriptionTier.replace('_', ' ')}
                </p>
              </div>
              <button
                onClick={() => {
                  setUser(null);
                  setCurrentScreen('login');
                }}
                className="p-2.5 rounded-xl border border-white/5 hover:bg-red-500/10 hover:text-red-400 transition-all text-slate-400"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          </div>
        </header>
      )}

      {/* CORE SCREENS ROUTING */}
      <main className="max-w-7xl mx-auto p-6">
        {/* LOGIN SCREEN */}
        {currentScreen === 'login' && (
          <div className="min-h-[85vh] flex flex-col justify-center items-center py-12 px-4 sm:px-6 lg:px-8">
            <div className="max-w-md w-full space-y-8 bg-white/5 p-10 rounded-3xl border border-white/5 shadow-2xl backdrop-blur-md">
              <div className="flex flex-col items-center">
                <div className="bg-[#00FFCC]/10 border border-[#00FFCC]/30 p-4 rounded-3xl mb-4">
                  <Sparkles className="w-10 h-10 text-[#00FFCC]" />
                </div>
                <h2 className="text-center text-3xl font-extrabold tracking-tight text-white">
                  VIRALCLIP AI
                </h2>
                <p className="mt-2 text-center text-sm text-slate-400">
                  Convert long video files & podcasts into viral 9:16 portrait clips in seconds.
                </p>
              </div>

              <form className="mt-8 space-y-6" onSubmit={handleLogin}>
                <div className="space-y-4">
                  {isSignUp && (
                    <div>
                      <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">Full Name</label>
                      <input
                        type="text"
                        required
                        value={nameInput}
                        onChange={(e) => setNameInput(e.target.value)}
                        className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white placeholder-slate-500 focus:outline-none focus:border-[#00FFCC] transition-colors"
                        placeholder="Viral Creator"
                      />
                    </div>
                  )}

                  <div>
                    <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">Email Address</label>
                    <input
                      type="email"
                      required
                      value={emailInput}
                      onChange={(e) => setEmailInput(e.target.value)}
                      className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white placeholder-slate-500 focus:outline-none focus:border-[#00FFCC] transition-colors"
                      placeholder="creator@clipai.io"
                    />
                  </div>

                  <div>
                    <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">Password</label>
                    <input
                      type="password"
                      required
                      disabled
                      value="••••••••"
                      className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-slate-400 focus:outline-none cursor-not-allowed"
                    />
                  </div>
                </div>

                <button
                  type="submit"
                  className="w-full bg-[#00FFCC] hover:shadow-lg hover:shadow-[#00FFCC]/20 text-[#07050A] font-extrabold py-3.5 rounded-xl tracking-wider transition-all"
                >
                  {isSignUp ? 'CREATE ACCOUNT' : 'SIGN IN'}
                </button>
              </form>

              <button
                onClick={() => setUser({ id: 'mock', email: 'google.user@gmail.com', name: 'Google Creator', subscriptionTier: 'FREE', creditsRemaining: 30 })}
                className="w-full border border-white/10 bg-transparent hover:bg-white/5 text-white font-bold py-3.5 rounded-xl tracking-wider transition-all flex items-center justify-center gap-2"
              >
                Continue with Google
              </button>

              <div className="text-center">
                <button
                  onClick={() => setIsSignUp(!isSignUp)}
                  className="text-xs font-bold text-[#00FFCC] hover:underline"
                >
                  {isSignUp ? 'Already have an account? Sign In' : 'New to ClipAI? Create Account'}
                </button>
              </div>
            </div>
          </div>
        )}

        {/* DASHBOARD SCREEN */}
        {currentScreen === 'dashboard' && (
          <div className="space-y-8">
            {/* Banner block */}
            <div className="bg-white/5 border border-white/5 rounded-3xl p-6 sm:p-8 flex flex-col md:flex-row md:items-center justify-between gap-6">
              <div className="space-y-2">
                <h2 className="text-2xl sm:text-3xl font-extrabold text-white">
                  Welcome back, {user?.name}!
                </h2>
                <div className="flex flex-wrap items-center gap-3">
                  <span className="bg-[#00FFCC]/10 border border-[#00FFCC]/20 text-[#00FFCC] px-3 py-1 rounded-full text-xs font-bold uppercase">
                    {user?.subscriptionTier.replace('_', ' ')}
                  </span>
                  <span className="text-slate-400 text-sm font-bold flex items-center gap-1">
                    <Volume2 className="w-4 h-4 text-[#00FFCC]" />
                    {user?.creditsRemaining} processing credits remaining
                  </span>
                </div>
              </div>

              <button
                onClick={() => setCurrentScreen('upload')}
                className="bg-[#00FFCC] hover:shadow-lg hover:shadow-[#00FFCC]/20 text-[#07050A] font-extrabold px-6 py-3.5 rounded-2xl tracking-wider transition-all flex items-center justify-center gap-2"
              >
                <Plus className="w-5 h-5" />
                NEW VIDEO HIGHLIGHT
              </button>
            </div>

            {/* Background processing queue */}
            {isProcessing && (
              <div className="bg-[#00FFCC]/5 border border-[#00FFCC]/20 rounded-2xl p-6 space-y-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <Loader2 className="w-5 h-5 text-[#00FFCC] animate-spin" />
                    <span className="font-extrabold tracking-wide text-xs text-[#00FFCC]">ACTIVE QUEUE RENDERING</span>
                  </div>
                  <span className="text-xs font-bold text-[#00FFCC]">{processingProgress}%</span>
                </div>
                <p className="text-sm text-white">{processingStatusText}</p>
                <div className="w-full bg-white/5 h-2 rounded-full overflow-hidden">
                  <div className="bg-[#00FFCC] h-full transition-all duration-300" style={{ width: `${processingProgress}%` }} />
                </div>
              </div>
            )}

            {/* History grid lists */}
            <div className="space-y-4">
              <h3 className="text-xs font-bold tracking-wider text-slate-400 uppercase">Your Creations</h3>

              {videos.length === 0 ? (
                <div className="bg-white/2 border border-white/5 rounded-3xl p-12 text-center space-y-4">
                  <VideoIcon className="w-12 h-12 text-slate-600 mx-auto" />
                  <h4 className="text-lg font-bold">No creations yet</h4>
                  <p className="text-sm text-slate-400 max-w-sm mx-auto">
                    Upload an MP4 file or paste a YouTube podcast URL to generate ultra-viral short clips in seconds!
                  </p>
                  <button
                    onClick={() => setCurrentScreen('upload')}
                    className="bg-[#00FFCC] text-[#07050A] font-extrabold px-5 py-3 rounded-xl transition-all"
                  >
                    Get Started
                  </button>
                </div>
              ) : (
                <div className="grid grid-cols-1 gap-4">
                  {videos.map((video) => (
                    <div
                      key={video.id}
                      className="bg-white/2 border border-white/5 hover:border-white/10 rounded-2xl p-5 transition-all space-y-4"
                    >
                      <div className="flex items-center justify-between gap-4">
                        <div className="flex items-center gap-4">
                          <div className="p-3 bg-white/5 rounded-xl">
                            <VideoIcon className="w-6 h-6 text-[#00E5FF]" />
                          </div>
                          <div>
                            <h4 className="font-bold text-white">{video.title}</h4>
                            <p className="text-xs text-slate-400">
                              {Math.floor(video.durationSeconds / 60)}m {video.durationSeconds % 60}s | {video.clips.length} clips generated
                            </p>
                          </div>
                        </div>

                        <button
                          onClick={() => setVideos(videos.filter((v) => v.id !== video.id))}
                          className="p-2 hover:bg-red-500/10 text-slate-500 hover:text-red-400 rounded-xl transition-colors"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>

                      {/* Generated Clips segments inside video project */}
                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-2">
                        {video.clips.map((clip) => (
                          <div
                            key={clip.id}
                            onClick={() => {
                              setSelectedVideo(video);
                              setSelectedClip(clip);
                              setCurrentScreen('editor');
                            }}
                            className="bg-white/5 hover:bg-white/10 border border-white/5 hover:border-[#00FFCC]/20 rounded-xl p-4 cursor-pointer transition-all flex items-center justify-between gap-4"
                          >
                            <div className="space-y-1">
                              <p className="font-bold text-sm text-white line-clamp-1">{clip.title}</p>
                              <p className="text-xs text-slate-400">
                                {clip.startTimeSeconds}s - {clip.endTimeSeconds}s ({clip.endTimeSeconds - clip.startTimeSeconds}s)
                              </p>
                            </div>
                            <div className="flex items-center gap-3">
                              <div className="bg-[#00FFCC]/10 border border-[#00FFCC]/20 px-2.5 py-1 rounded-lg text-right">
                                <p className="text-[#00FFCC] font-extrabold text-xs">{clip.viralityScore}</p>
                                <p className="text-[7px] text-[#00FFCC] font-bold tracking-wide uppercase">SCORE</p>
                              </div>
                              <ChevronRight className="w-4 h-4 text-slate-500" />
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

        {/* UPLOAD SCREEN */}
        {currentScreen === 'upload' && (
          <div className="max-w-2xl mx-auto space-y-8">
            <h2 className="text-2xl font-extrabold text-white uppercase tracking-wider">Add Video Source</h2>

            {/* Upload segment toggle */}
            <div className="grid grid-cols-2 bg-white/5 border border-white/10 rounded-2xl p-1">
              <button
                onClick={() => setUploadMode('YOUTUBE')}
                className={`py-3.5 rounded-xl font-bold text-sm flex items-center justify-center gap-2 transition-all ${
                  uploadMode === 'YOUTUBE' ? 'bg-white/5 text-white' : 'text-slate-400'
                }`}
              >
                <Link className="w-4 h-4" />
                YouTube URL
              </button>
              <button
                onClick={() => setUploadMode('FILE')}
                className={`py-3.5 rounded-xl font-bold text-sm flex items-center justify-center gap-2 transition-all ${
                  uploadMode === 'FILE' ? 'bg-white/5 text-white' : 'text-slate-400'
                }`}
              >
                <Upload className="w-4 h-4" />
                Local MP4 Video File
              </button>
            </div>

            {/* Upload details inputs card */}
            <div className="bg-white/5 border border-white/5 rounded-3xl p-6 sm:p-8 space-y-6">
              <div>
                <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">Video Project Title</label>
                <input
                  type="text"
                  value={videoTitle}
                  onChange={(e) => setVideoTitle(e.target.value)}
                  className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white placeholder-slate-500 focus:outline-none focus:border-[#00FFCC] transition-colors"
                  placeholder="e.g. My Podcast Interview #2"
                />
              </div>

              {uploadMode === 'YOUTUBE' ? (
                <div>
                  <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">YouTube URL</label>
                  <input
                    type="url"
                    value={sourceUrl}
                    onChange={(e) => setSourceUrl(e.target.value)}
                    className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white placeholder-slate-500 focus:outline-none focus:border-[#00FFCC] transition-colors"
                    placeholder="https://www.youtube.com/watch?v=..."
                  />
                </div>
              ) : (
                <div>
                  <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">Upload MP4, MOV, AVI File</label>
                  <div
                    onClick={handleFileUploadSimulate}
                    className="border-2 border-dashed border-white/10 hover:border-[#00FFCC]/40 rounded-xl p-8 text-center cursor-pointer transition-all bg-white/2"
                  >
                    <Upload className="w-8 h-8 text-[#00E5FF] mx-auto mb-3" />
                    <p className="font-bold text-sm mb-1">
                      {selectedFile ? selectedFile : 'Click to select local file'}
                    </p>
                    <p className="text-xs text-slate-500">Supports up to 100MB video size</p>
                  </div>
                </div>
              )}

              <div>
                <label className="text-xs font-bold uppercase tracking-wider text-slate-400 block mb-2">
                  Custom AI Analysis context (Optional)
                </label>
                <textarea
                  value={customContext}
                  onChange={(e) => setCustomContext(e.target.value)}
                  className="w-full bg-white/5 border border-white/10 rounded-xl px-4 py-3 text-white placeholder-slate-500 focus:outline-none focus:border-[#00FFCC] transition-colors"
                  rows={3}
                  placeholder="What is this video about? Help the AI find the exact segments you care about..."
                />
              </div>
            </div>

            {/* Submit generate */}
            <button
              onClick={startPipelineProcessing}
              disabled={uploadMode === 'FILE' && !selectedFile}
              className="w-full bg-[#00FFCC] hover:shadow-lg hover:shadow-[#00FFCC]/20 text-[#07050A] font-extrabold py-4 rounded-xl tracking-wider transition-all flex items-center justify-center gap-2"
            >
              <Sparkles className="w-5 h-5" />
              GENERATE VIRAL SHORT CLIPS
            </button>
          </div>
        )}

        {/* EDITOR SCREEN */}
        {currentScreen === 'editor' && selectedClip && (
          <div className="space-y-6">
            <div className="flex items-center gap-4">
              <button
                onClick={() => {
                  setIsPlaying(false);
                  setCurrentScreen('dashboard');
                }}
                className="p-2 border border-white/10 hover:bg-white/5 rounded-xl transition-colors"
              >
                Back to Dashboard
              </button>
              <h2 className="text-xl font-bold">AI CLIP EDITOR</h2>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
              {/* Left Viewport column */}
              <div className="lg:col-span-7 xl:col-span-8 flex flex-col items-center justify-center bg-black border border-white/5 rounded-3xl p-6 min-h-[500px] relative overflow-hidden">
                {/* 9:16 portrait mock player */}
                <div className="aspect-[9/16] w-full max-w-[320px] bg-[#13101E] rounded-2xl relative shadow-2xl border border-white/10 flex flex-col items-center justify-center overflow-hidden">
                  {/* Waveform indicator */}
                  <div className="flex flex-col items-center justify-center text-center space-y-4">
                    <div className="w-24 h-24 rounded-full border-2 border-[#00FFCC] flex items-center justify-center bg-[#07050A] relative">
                      <div className={`absolute w-32 h-32 rounded-full border border-[#00FFCC]/20 transition-transform duration-300 ${isPlaying ? 'scale-110' : 'scale-100'}`} />
                      <VideoIcon className="w-8 h-8 text-[#00FFCC]" />
                    </div>
                    <p className="text-xs font-bold text-slate-400">9:16 VERTICAL PLAYER PREVIEW</p>
                  </div>

                  {/* Caption template overlay synced to playback ticks */}
                  {activeWord && (
                    <div className="absolute bottom-20 left-4 right-4 text-center">
                      {selectedClip.subtitleStyle === 'HORMOZI' && (
                        <span className="bg-[#FFFFEA00] text-black text-2xl font-black px-4 py-2 rounded-lg tracking-wide uppercase border-2 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
                          {activeWord}
                        </span>
                      )}
                      {selectedClip.subtitleStyle === 'MRBEAST' && (
                        <span className="text-[#FF1744] text-3xl font-black tracking-wide uppercase italic rotate-[-4deg] drop-shadow-[0_2px_2px_rgba(0,0,0,1)]">
                          {activeWord}!!
                        </span>
                      )}
                      {selectedClip.subtitleStyle === 'MINIMAL' && (
                        <span className="bg-black/60 text-white text-base font-bold px-3 py-1.5 rounded-md">
                          {activeWord}
                        </span>
                      )}
                    </div>
                  )}
                </div>

                {/* Player controller timeline */}
                <div className="w-full max-w-[480px] bg-white/5 border border-white/5 rounded-2xl p-4 mt-6 flex items-center gap-4">
                  <button
                    onClick={() => setIsPlaying(!isPlaying)}
                    className="p-3 bg-[#00FFCC] text-[#07050A] hover:scale-105 rounded-xl transition-all"
                  >
                    {isPlaying ? <Pause className="w-5 h-5" /> : <Play className="w-5 h-5" />}
                  </button>

                  <div className="flex-1 space-y-1">
                    <div className="w-full bg-white/10 h-2 rounded-full overflow-hidden relative">
                      <div
                        className="bg-[#00FFCC] h-full"
                        style={{
                          width: `${
                            (activePlaybackTimeMs / ((selectedClip.endTimeSeconds - selectedClip.startTimeSeconds) * 1000)) * 100000 / 1000
                          }%`
                        }}
                      />
                    </div>
                    <div className="flex justify-between text-[10px] text-slate-400">
                      <span>{Math.floor(activePlaybackTimeMs / 1000)}s</span>
                      <span>{selectedClip.endTimeSeconds - selectedClip.startTimeSeconds}s</span>
                    </div>
                  </div>
                </div>
              </div>

              {/* Right panel settings Column */}
              <div className="lg:col-span-5 xl:col-span-4 space-y-6">
                {/* Virality badge */}
                <div className="bg-white/5 border border-white/5 rounded-2xl p-4 flex items-center gap-3">
                  <TrendingUp className="w-6 h-6 text-[#00FFCC]" />
                  <div>
                    <h4 className="font-bold text-sm text-white">VIRALITY SCORE: {selectedClip.viralityScore}%</h4>
                    <p className="text-xs text-slate-400">High hook retention potential detected</p>
                  </div>
                </div>

                {/* Subtitle styles list */}
                <div className="space-y-3">
                  <h4 className="text-xs font-bold text-slate-400 tracking-wider uppercase">Subtitle Style Templates</h4>
                  <div className="grid grid-cols-3 bg-white/5 border border-white/10 rounded-xl p-1">
                    {(['HORMOZI', 'MRBEAST', 'MINIMAL'] as const).map((style) => (
                      <button
                        key={style}
                        onClick={() => setSelectedClip({ ...selectedClip, subtitleStyle: style })}
                        className={`py-2 rounded-lg text-xs font-bold transition-all ${
                          selectedClip.subtitleStyle === style ? 'bg-[#00FFCC] text-[#07050A]' : 'text-slate-400 hover:text-white'
                        }`}
                      >
                        {style}
                      </button>
                    ))}
                  </div>
                </div>

                {/* Multi-language Translation */}
                <div className="space-y-3">
                  <h4 className="text-xs font-bold text-slate-400 tracking-wider uppercase">Multi-Language Caption Translations</h4>
                  <div className="grid grid-cols-2 gap-2">
                    {['English', 'Spanish', 'French', 'Hindi'].map((lang) => (
                      <button
                        key={lang}
                        onClick={() => setSelectedClip({ ...selectedClip, language: lang })}
                        className={`p-2.5 rounded-lg text-xs font-bold text-center border transition-all ${
                          selectedClip.language === lang
                            ? 'border-[#00FFCC] bg-[#00FFCC]/10 text-[#00FFCC]'
                            : 'border-white/5 bg-white/2 text-slate-400 hover:text-white'
                        }`}
                      >
                        {lang}
                      </button>
                    ))}
                  </div>
                </div>

                {/* Details analytics dropdown drawer */}
                <button
                  onClick={() => setShowMetadata(!showMetadata)}
                  className="w-full flex items-center justify-between p-4 bg-white/3 hover:bg-white/5 border border-white/5 rounded-xl text-sm font-bold transition-all"
                >
                  <div className="flex items-center gap-2">
                    <Info className="w-4 h-4 text-[#00E5FF]" />
                    AI METADATA & TAGS
                  </div>
                  <ChevronRight className="w-4 h-4 text-slate-500" />
                </button>

                {showMetadata && (
                  <div className="bg-white/2 border border-white/5 rounded-xl p-4 space-y-4">
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-slate-400 uppercase">Suggested Caption Title</p>
                      <p className="text-sm font-bold text-white">{selectedClip.title}</p>
                    </div>
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-slate-400 uppercase">Description Summarization</p>
                      <p className="text-xs text-slate-300 leading-relaxed">{selectedClip.description}</p>
                    </div>
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-slate-400 uppercase">Hashtags</p>
                      <p className="text-xs text-[#00E5FF] font-bold">{selectedClip.hashtags}</p>
                    </div>
                    <div className="space-y-1">
                      <p className="text-[10px] font-bold text-slate-400 uppercase">Why this works</p>
                      <p className="text-xs text-slate-400 leading-relaxed">{selectedClip.viralityReason}</p>
                    </div>
                  </div>
                )}

                {/* Export Button */}
                <button
                  onClick={handleExportSimulate}
                  className="w-full bg-[#00FFCC] hover:shadow-lg hover:shadow-[#00FFCC]/20 text-[#07050A] font-extrabold py-4 rounded-xl tracking-wider transition-all flex items-center justify-center gap-2"
                >
                  <Download className="w-5 h-5" />
                  EXPORT PORTRAIT CLIP
                </button>
              </div>
            </div>
          </div>
        )}

        {/* PRICING / STRIPE CHECKOUT SCREEN */}
        {currentScreen === 'pricing' && (
          <div className="max-w-4xl mx-auto space-y-8">
            <div className="text-center space-y-3">
              <h2 className="text-3xl font-extrabold text-white">CHOOSE YOUR SUBSCRIPTION PLAN</h2>
              <p className="text-slate-400 max-w-md mx-auto text-sm">
                Unlock higher resolution exports, premium subtitle template engines, and translations.
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6 pt-4">
              {/* Creator Pro Plan */}
              <div className="bg-white/2 border border-[#00E5FF]/20 hover:border-[#00E5FF]/50 rounded-3xl p-6 sm:p-8 space-y-6 flex flex-col justify-between">
                <div className="space-y-4">
                  <div className="flex justify-between items-start">
                    <div>
                      <h3 className="text-xl font-extrabold text-white">Creator Pro</h3>
                      <p className="text-slate-400 text-xs">Best for content creators</p>
                    </div>
                    <span className="text-[#00E5FF] font-black text-3xl">$29<span className="text-xs text-slate-400 font-bold">/mo</span></span>
                  </div>
                  <div className="h-[1px] bg-white/5" />
                  <ul className="space-y-3 text-slate-300 text-sm">
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#00E5FF]" /> 150 min AI video processing</li>
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#00E5FF]" /> Advanced caption styling templates</li>
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#00E5FF]" /> Multi-language translation packs</li>
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#00E5FF]" /> HD portrait downloads</li>
                  </ul>
                </div>
                <button
                  onClick={() => setSelectedTier('creator_pro')}
                  className="w-full bg-[#00E5FF] text-[#07050A] font-extrabold py-3.5 rounded-xl transition-all"
                >
                  Subscribe Creator Pro
                </button>
              </div>

              {/* Studio Max Plan */}
              <div className="bg-white/2 border border-[#FFD54F]/20 hover:border-[#FFD54F]/50 rounded-3xl p-6 sm:p-8 space-y-6 flex flex-col justify-between">
                <div className="space-y-4">
                  <div className="flex justify-between items-start">
                    <div>
                      <h3 className="text-xl font-extrabold text-white">Studio Max</h3>
                      <p className="text-slate-400 text-xs">Best for editing teams & agencies</p>
                    </div>
                    <span className="text-[#FFD54F] font-black text-3xl">$99<span className="text-xs text-slate-400 font-bold">/mo</span></span>
                  </div>
                  <div className="h-[1px] bg-white/5" />
                  <ul className="space-y-3 text-slate-300 text-sm">
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#FFD54F]" /> 500 min AI video processing</li>
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#FFD54F]" /> 4K Ultra-HD portrait exports</li>
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#FFD54F]" /> Full custom subtitle branding</li>
                    <li className="flex items-center gap-2"><Check className="w-4 h-4 text-[#FFD54F]" /> Dynamic translation voice cloning</li>
                  </ul>
                </div>
                <button
                  onClick={() => setSelectedTier('studio_max')}
                  className="w-full bg-[#FFD54F] text-[#07050A] font-extrabold py-3.5 rounded-xl transition-all"
                >
                  Subscribe Studio Max
                </button>
              </div>
            </div>
          </div>
        )}

        {/* ADMIN CONSOLE SCREEN */}
        {currentScreen === 'admin' && (
          <div className="space-y-8">
            <h2 className="text-2xl font-extrabold text-white uppercase tracking-wider">ADMIN PANEL & TELEMETRY</h2>

            {/* Telemetry Stats */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              {[
                { label: 'Total video conversions', value: '1,842 clips', icon: VideoIcon, color: 'text-neonGreen' },
                { label: 'Registered users', value: '312 creators', icon: Users, color: 'text-neonCyan' },
                { label: 'Active server threads', value: '4 running', icon: Database, color: 'text-orange-500' },
                { label: 'API Status verification', value: 'Active (REST)', icon: ShieldCheck, color: 'text-yellow-400' }
              ].map((stat, idx) => (
                <div key={idx} className="bg-white/5 border border-white/5 rounded-2xl p-5 flex items-center gap-4">
                  <div className={`p-3 bg-white/3 rounded-xl ${stat.color}`}>
                    <stat.icon className="w-6 h-6" />
                  </div>
                  <div>
                    <p className="text-xs text-slate-400">{stat.label}</p>
                    <p className="text-lg font-bold text-white">{stat.value}</p>
                  </div>
                </div>
              ))}
            </div>

            {/* Notification triggers */}
            <div className="space-y-4">
              <h3 className="text-xs font-bold tracking-wider text-slate-400 uppercase">EMAIL NOTIFICATION LAYOUTS</h3>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {[
                  {
                    subject: 'Your Viral Clips are Ready! 🚀',
                    body: 'Hey Creator, your video has been successfully analyzed by ClipAI! We found 3 hyper-viral moments with subtitles and hashtags waiting for you. Open your dashboard to view them.'
                  },
                  {
                    subject: 'Subscription upgraded - Pro Tier',
                    body: 'Thank you for upgrading! Your account has been credited with 150 processing minutes. Go make some hits!'
                  }
                ].map((item, idx) => (
                  <div key={idx} className="bg-white/3 border border-white/5 rounded-xl p-5 space-y-3">
                    <div className="flex items-center gap-2">
                      <Mail className="w-4 h-4 text-neonGreen" />
                      <h4 className="font-bold text-sm text-white">{item.subject}</h4>
                    </div>
                    <p className="text-xs text-slate-400 leading-relaxed">{item.body}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </main>

      {/* STRIPE PAYMENT SIMULATION MODAL OVERLAY */}
      {selectedTier && (
        <div className="fixed inset-0 bg-black/80 backdrop-blur-md flex items-center justify-center z-50 p-4">
          <div className="bg-[#13101E] border border-white/10 rounded-3xl p-6 sm:p-8 max-w-sm w-full space-y-6">
            <h3 className="text-lg font-bold text-white flex items-center gap-2">
              <CreditCard className="w-5 h-5 text-neonGreen" />
              STRIPE SECURE CHECKOUT
            </h3>

            {isPaying ? (
              <div className="flex flex-col items-center py-8 space-y-4">
                <Loader2 className="w-8 h-8 text-neonGreen animate-spin" />
                <p className="text-sm font-bold text-white">Verifying Transaction...</p>
              </div>
            ) : (
              <div className="space-y-4">
                <div className="bg-white/5 p-4 rounded-xl flex justify-between items-center text-sm font-bold">
                  <span>Selected Package:</span>
                  <span className="text-neonGreen uppercase">{selectedTier.replace('_', ' ')}</span>
                </div>

                <div className="space-y-3">
                  <div>
                    <label className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block mb-1">Card Number</label>
                    <input
                      type="text"
                      disabled
                      value="•••• •••• •••• 4242"
                      className="w-full bg-white/5 border border-white/15 rounded-xl px-4 py-2.5 text-slate-400 text-sm focus:outline-none"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-3">
                    <div>
                      <label className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block mb-1">Expires</label>
                      <input
                        type="text"
                        disabled
                        value="12 / 29"
                        className="w-full bg-white/5 border border-white/15 rounded-xl px-4 py-2.5 text-slate-400 text-sm focus:outline-none"
                      />
                    </div>
                    <div>
                      <label className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block mb-1">CVC</label>
                      <input
                        type="password"
                        disabled
                        value="•••"
                        className="w-full bg-white/5 border border-white/15 rounded-xl px-4 py-2.5 text-slate-400 text-sm focus:outline-none"
                      />
                    </div>
                  </div>
                </div>

                <div className="flex gap-3 pt-2">
                  <button
                    onClick={() => setSelectedTier(null)}
                    className="flex-1 border border-white/10 hover:bg-white/5 text-white font-bold py-3 rounded-xl text-xs transition-colors"
                  >
                    CANCEL
                  </button>
                  <button
                    onClick={handleStripeCheckoutSimulate}
                    className="flex-1 bg-neonGreen text-[#07050A] font-extrabold py-3 rounded-xl text-xs hover:shadow-md transition-all"
                  >
                    PAY SECURELY
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      )}

      {/* BURNING CAPTIONS EXPORT OVERLAY MODAL */}
      {isExporting && (
        <div className="fixed inset-0 bg-black/90 backdrop-blur-md flex items-center justify-center z-50 p-4">
          <div className="bg-[#13101E] border border-white/10 rounded-3xl p-6 sm:p-8 max-w-sm w-full space-y-4 text-center">
            <Loader2 className="w-8 h-8 text-neonGreen animate-spin mx-auto" />
            <h3 className="text-lg font-bold text-white">BURNING IN TEMPLATE CAPTIONS...</h3>
            <p className="text-xs text-slate-400 leading-relaxed">
              Applying selected visual styles, overlaying synchronized audio channels, and encoding vertical 9:16 portrait video layers...
            </p>
            <div className="w-full bg-white/10 h-2 rounded-full overflow-hidden">
              <div className="bg-neonGreen h-full transition-all duration-300" style={{ width: `${exportProgress}%` }} />
            </div>
            <p className="text-xs font-bold text-neonGreen">{exportProgress}% Rendered</p>
          </div>
        </div>
      )}
    </div>
  );
}
