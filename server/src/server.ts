import express, { Express, Request, Response, NextFunction } from 'express';
import cors from 'cors';
import helmet from 'helmet';
import dotenv from 'dotenv';
import path from 'path';
import fs from 'fs';

// Load Environment Configuration
dotenv.config();

import authRoutes from './routes/auth';
import videoRoutes from './routes/videos';
import stripeRoutes from './routes/stripe';

const app: Express = express();
const PORT = process.env.PORT || 5000;

// Security and Utility Middlewares
app.use(helmet({
  crossOriginResourcePolicy: false // Allows loading videos from relative CDN servers
}));
app.use(cors({
  origin: '*', // In production, replace with specific origins for safety
  methods: ['GET', 'POST', 'PUT', 'DELETE'],
  allowedHeaders: ['Content-Type', 'Authorization']
}));

// Raw body parser for Stripe webhooks signature verification
app.use('/api/payments/webhook', express.raw({ type: 'application/json' }));
app.use(express.json());

// Set up Local Storage folders for processing video chunks
const uploadsDir = path.join(__dirname, '../uploads');
if (!fs.existsSync(uploadsDir)) {
  fs.mkdirSync(uploadsDir, { recursive: true });
}
app.use('/uploads', express.static(uploadsDir));

// Health Checks
app.get('/health', (req: Request, res: Response) => {
  res.json({
    status: 'healthy',
    timestamp: new Date().toISOString(),
    telemetry: {
      activeWorkers: 1,
      apiVerification: 'Success',
      databaseEngine: 'PostgreSQL + Prisma'
    }
  });
});

// REST Routes mapping
app.use('/api/auth', authRoutes);
app.use('/api/videos', videoRoutes);
app.use('/api/payments', stripeRoutes);

// Global 404 Route handler
app.use((req: Request, res: Response, next: NextFunction) => {
  res.status(404).json({ error: `Cannot ${req.method} ${req.url}` });
});

// Global Error boundary handling
app.use((err: any, req: Request, res: Response, next: NextFunction) => {
  console.error('Unhandled Server Exception:', err);
  res.status(500).json({
    error: 'Internal service breakdown',
    details: process.env.NODE_ENV === 'development' ? err.message : undefined
  });
});

// Launch server listener
app.listen(PORT, () => {
  console.log(`=========================================`);
  console.log(`VIRALCLIP AI SERVER STARTING SUCCESSFULLY`);
  console.log(`Running in environment: ${process.env.NODE_ENV || 'development'}`);
  console.log(`Server listening on port: ${PORT}`);
  console.log(`=========================================`);
});
