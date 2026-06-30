# Remix: ViralClip AI 🚀

A complete, production-grade, full-stack AI web application (and fully compiled Android companion client) that automatically detects high-impact viral moments from long videos/podcasts and slices them into optimized **9:16 vertical shorts** complete with animated captions and metadata.

---

## 🛠️ Technical Architecture

This workspace hosts two production-ready application clients that sync together:
1. **Full-Stack Web App** (`/client`, `/server`): Powered by a high-retention React client, a high-throughput Express.js worker backend, PostgreSQL with Prisma ORM, FFmpeg video slicing engine, OpenAI Whisper transcription, and Gemini AI context mining.
2. **Android Native App** (`/app`): A native Jetpack Compose companion app mirroring the entire editing suite, with full Room database storage, Retrofit network communication, custom audio engines, and a complete mock preview pipeline.

### Web Tech Stack

- **Frontend Client**: React, TypeScript, Vite, Tailwind CSS, Lucide Icons, Axios.
- **Backend Server**: Node.js, Express, TypeScript, Multer, Helmet, CORS.
- **Database Layer**: PostgreSQL database managed via Prisma ORM.
- **AI Pipelines**:
  - **Google Gemini API**: Analyzes transcripts, selects high-impact viral clips, rates virality scores, and designs captivating titles, descriptions, and tag listings.
  - **OpenAI Whisper API**: Generates word-level timelines for animated subtitles.
- **Media Engine**: FFmpeg crops wide 16:9 videos into 9:16 vertical frames (`crop=ih*9/16:ih`) and extracts short MP4 clips.
- **File Storage**: Cloudinary secure video storage and lightning-fast CDN deliveries.
- **Payments Security**: Stripe subscription checkout pages and subscription webhook web-servers.

---

## 📂 Codebase Directory Layout

```text
/
├── app/                  # Android Native companion workspace (Jetpack Compose, Room, MVVM)
├── client/               # React + TS + Tailwind Web Frontend Client
├── server/               # Express.js + TS Video Processing Server
├── shared/               # Shared TypeScript schemas and models
├── prisma/               # Prisma Database Schemas (PostgreSQL)
├── docker/               # Docker & Compose deployment configurations
├── .env.example          # Unified environment configurations template
└── README.md             # Project roadmap and guide documentation
```

---

## 🚦 Getting Started (Local Setup)

### Option A: Running with Docker Compose 🐳

To run the entire suite (PostgreSQL database, Node.js server, and React client) in a single command, execute from the `docker/` directory:

```bash
cd docker
docker-compose --env-file ../.env up --build
```

- **Frontend Client Viewport**: Accessible at `http://localhost:80` (or `http://localhost:5173` if running dev server)
- **REST Api Server Gateway**: Listening on `http://localhost:5000`
- **Postgres Database Port**: Port `5432`

### Option B: Step-by-Step Manual Installation 💻

#### 1. Configure Environment Variables
Copy the `.env.example` file and configure your API keys:
```bash
cp .env.example .env
```

#### 2. Initialize PostgreSQL Database
Enter the root of the workspace and run:
```bash
npx prisma generate
npx prisma db push
```

#### 3. Spin up Server Backend (`/server`)
```bash
cd server
npm install
npm run dev
```

#### 4. Spin up Client Frontend (`/client`)
In a separate terminal window:
```bash
cd client
npm install
npm run dev
```

---

## 🌟 Primary Features

- **Automated Clipping**: Upload local files or paste YouTube URLs. Our AI automatically isolates high-retention highlights.
- **Dynamic Captions**: Render text captions styled after top creators (e.g. Hormozi bold overlays, MrBeast slant highlights).
- **Multi-Language Translation**: Translate captions and summaries into Spanish, French, or Hindi instantly.
- **Virality Score Metrics**: High-retention analytics stating WHY a clip will perform on social channels.
- **Stripe Subscriptions**: Seamless plan selection for **Creator Pro** or **Studio Max** tiers.
