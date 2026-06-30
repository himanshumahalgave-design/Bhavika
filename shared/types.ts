export interface User {
  id: string;
  email: string;
  name: string;
  subscriptionTier: 'FREE' | 'CREATOR_PRO' | 'STUDIO_MAX';
  creditsRemaining: number;
  createdAt: string;
}

export interface Video {
  id: string;
  userId: string;
  title: string;
  sourceUrl: string;
  videoType: 'UPLOAD' | 'YOUTUBE';
  durationSeconds: number;
  status: 'QUEUED' | 'TRANSCRIBING' | 'ANALYZING_AI' | 'CLIPPING' | 'COMPLETED' | 'FAILED';
  createdAt: string;
}

export interface WordSubtitle {
  word: string;
  startMs: number;
  endMs: number;
}

export interface Clip {
  id: string;
  videoId: string;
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
  createdAt: string;
}

export interface StripeSessionResponse {
  sessionId: string;
  url: string;
}

export interface ServiceTelemetry {
  totalConversions: number;
  registeredUsers: number;
  activeThreads: number;
  apiStatus: string;
}
