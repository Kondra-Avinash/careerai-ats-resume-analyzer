# AI ATS Resume Analyzer

Upload a resume, paste a job description, and get an instant ATS-style
compatibility score, matched/missing skills and keywords, formatting
feedback, and actionable recommendations.

Built as the first module of a larger planned **CareerAI** career platform
(resume building, mock interviews, job tracking, etc. — see [Roadmap](#roadmap)).

---

## Features

- Drag-and-drop resume upload (PDF / DOCX, up to 5 MB) with clear validation
- Job description input with a minimum-length check
- **Deterministic** ATS scoring engine (not AI-generated) covering:
  - Keyword match
  - Skills match (required vs. preferred)
  - Job title relevance
  - Experience relevance
  - Resume structure
  - ATS formatting concerns
- Optional AI-generated summary, strengths, weaknesses and recommendations,
  strictly grounded in the resume/job description text — the AI is never
  allowed to invent skills, employers, achievements, or metrics, and the
  app works fully without it if no API key is configured
- Results dashboard with score breakdown, skill/keyword badges, prioritized
  recommendations, and a job-description summary

## Architecture

```
ats-resume-analyzer/
├── backend/     Spring Boot REST API (Java 17, Maven)
├── frontend/    Angular 17 standalone-component SPA
└── sample-data/ Fictional sample resume + job description for testing
```

### Why a deterministic engine first?

The product rule for this app is: **the AI never sets the score.** A set of
plain Java analyzers (`KeywordAnalyzer`, `SkillsAnalyzer`, `JobTitleAnalyzer`,
`ExperienceAnalyzer`, `StructureAnalyzer`, `FormattingAnalyzer`) each produce
a 0–100 sub-score from text alone, and `ScoringEngine` combines them with a
fixed, documented weighting:

| Component             | Weight |
|------------------------|-------:|
| Keyword Match          | 25%    |
| Skills Match            | 25%    |
| Experience Relevance    | 20%    |
| Job Title Relevance     | 10%    |
| Resume Structure         | 10%    |
| ATS Formatting            | 10%    |

Given the same resume text and job description, the score is always the
same. The AI service (`AiAnalysisService` → `OpenAiAnalysisService`) is only
ever asked to *explain* that score and suggest improvements — and if it's
unavailable or fails for any reason, the deterministic analysis and a
rule-based set of fallback recommendations are still returned in full.

### Backend package layout

```
controller/   REST endpoints + global exception handling
service/      Use-case orchestration (validate → extract → analyze → AI → respond)
parser/       ResumeTextExtractor abstraction (PDF via PDFBox, DOCX via POI)
analyzer/     Deterministic ATS analysis engine and sub-analyzers
ai/           AiAnalysisService abstraction + OpenAI implementation
dto/          Request/response shapes
exception/    Typed exceptions + centralized friendly-error handling
util/         File validation, keyword/skill dictionary & normalization
```

### Frontend layout

```
core/models/       TypeScript interfaces mirroring backend DTOs
core/services/     ResumeAnalyzerService (HTTP client)
shared/components/ Navbar, footer, ad placeholder, reusable score-ring visual
features/home/     Landing page
features/resume-analyzer/  Upload, job-description input, results dashboard, page
```

---

## Running locally

### Prerequisites

- Java 17+
- Maven 3.9+ (or use `./mvnw` if you generate a wrapper)
- Node.js 20+ and npm

### Backend

```bash
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. Health check: `GET /api/health`.

### Frontend

```bash
cd frontend
npm install
npm start
```

The app starts on `http://localhost:4200` and proxies `/api/*` requests to
`http://localhost:8080` (see `proxy.conf.json`).

### Docker (full stack)

```bash
OPENAI_API_KEY=sk-... docker compose up --build
```

Frontend: `http://localhost:4200` · Backend: `http://localhost:8080`

---

## Environment variables

Set these on the **backend** process (never commit real values):

| Variable                | Required | Default                                   | Purpose                              |
|--------------------------|:--------:|--------------------------------------------|---------------------------------------|
| `OPENAI_API_KEY`         | No*      | *(empty)*                                  | Enables AI-generated recommendations |
| `OPENAI_MODEL`           | No       | `gpt-4o-mini`                              | OpenAI chat model to use             |
| `OPENAI_BASE_URL`        | No       | `https://api.openai.com/v1/chat/completions` | Override for a compatible endpoint |
| `OPENAI_TIMEOUT_SECONDS` | No       | `20`                                        | HTTP connect timeout                 |
| `AI_ENABLED`             | No       | `true`                                      | Set `false` to force deterministic-only mode |
| `CORS_ALLOWED_ORIGINS`   | No       | `http://localhost:4200`                    | Comma-separated allowed origins      |

\* If omitted, the app still works — every response falls back to the
deterministic analysis and rule-based recommendations, with `aiAvailable:
false` in the response.

Example `.env` (for your own reference — do not commit):

```
OPENAI_API_KEY=your-key-here
```

---

## API

### `POST /api/resume/analyze`

`multipart/form-data` with fields:

- `resume` — file (PDF or DOCX, ≤ 5 MB)
- `jobDescription` — text (≥ 50 characters)

Returns `200 OK` with an `AnalyzeResponseDto` JSON body (see
`dto/AnalyzeResponseDto.java` for the full shape), or a `4xx`/`5xx` with:

```json
{ "message": "...", "code": "...", "timestamp": "..." }
```

### `GET /api/health`

Simple liveness check.

---

## Testing

### Backend

```bash
cd backend
mvn test
```

Covers: PDF/DOCX text extraction (against generated fixtures), keyword
matching, skills matching (including alias normalization), score
calculation/weighting, job-description parsing, and file validation edge
cases.

### Frontend

```bash
cd frontend
npm test
```

Covers: upload validation (type/size/removal), job-description length
validation, the analyzer API service (success, backend error, network
error), and results-dashboard rendering (score, badges, recommendation
sorting, AI-unavailable fallback).

---

## Sample data

`sample-data/` contains a fictional resume (`sample-resume-alex-morgan.pdf`
and `.docx`) and a matching `sample-job-description.txt`. The job
description intentionally includes skills the sample resume has (Java,
Spring Boot, SQL, REST APIs, Git) and skills it's missing (Docker,
Kubernetes, AWS, Kafka) so you can see both matched and missing results in
one run. Regenerate them with `python3 sample-data/generate_samples.py` and
`generate_pdf_sample.py` if you want to tweak the content.

---

## Important product notes

- The score is explicitly presented as an **ATS-style compatibility
  estimate**, not the exact score any specific employer's ATS produces —
  different ATS systems use different, often proprietary, algorithms.
- Uploaded files are processed and then discarded; this MVP does not persist
  resumes or job descriptions to a database. Resume/job-description contents
  are never written to application logs.
- No database is required for this MVP. The codebase is structured so
  PostgreSQL can be added later (e.g. to save analysis history) without
  restructuring the analysis pipeline.

---

## What's implemented vs. simplified in this pass

**Fully implemented and working:**
- End-to-end flow: upload → extract → deterministic analysis → optional AI
  enrichment → results dashboard
- All six deterministic sub-analyzers and the weighted scoring engine
- PDF and DOCX extraction with friendly error handling for corrupted files
- AI abstraction with a real OpenAI implementation and graceful fallback
- File validation, filename sanitization, centralized error handling with
  no leaked stack traces
- Backend and frontend unit tests for the core logic
- Docker support and this README

**Simplified for this MVP (called out explicitly, not hidden):**
- Skill/keyword recognition uses a curated static dictionary rather than an
  NLP model — broad coverage of common tech-role terms, not exhaustive
- Formatting analysis works from extracted text only; things like true
  multi-column detection or embedded images are flagged as "potential"
  concerns at best, since plain-text extraction can't confirm them
- No rate limiting is implemented yet (noted as a Phase-2-ish hardening
  item; the spec asked for it "where practical" and it's the one backend
  security item deferred here)
- No persistence layer/database — by design for this MVP, per the spec

## Roadmap

Phase 2: AI Resume Builder · Phase 3: Tailored Resume Generator · Phase 4:
AI Interview Preparation · Phase 5: AI Mock Interview · Phase 6: Voice
Interview · Phase 7: Job Application Tracker · Phase 8: User accounts &
saved analyses · Phase 9: Premium subscriptions · Phase 10: Google AdSense
integration (placeholder components already exist: `AdPlaceholderComponent`).

None of these are implemented yet — the project structure (Angular
`features/` folders, Spring `controller/service/analyzer` layering) is
intentionally set up so each can be added as a new module later.
