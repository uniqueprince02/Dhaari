# Dhaari (ದಾರಿ) — Build Your Right Path

Dhaari is an Android student roadmap, skills checklist, exam tracker, and institution discovery guide for India, starting with Karnataka.

## Features

- **Onboarding & Auth**: Name, 10th board (State SSLC / CBSE), goal selection, Guest Mode (offline-first DataStore), and optional Google Sign-In via Credential Manager for Firestore cloud sync.
- **Explore**: Interactive `Board → Route (PUC / Diploma / ITI) → Stream / Branch / Trade → Detail` guide with visual roadmap timelines, skills checklists, DCET/apprenticeship lateral entry highlights, bookmarks, and direct Discover filtering.
- **Discover**: Searchable Karnataka & India institutions (Government, Aided, Private, Deemed, Autonomous across School, PUC, Diploma, ITI, UG, PG) with filters, "Near me" GPS sorting, interactive campus map radar, up-to-10 shortlist comparison, institution details, student reviews, and a Gemini AI comparison helper via Firebase AI Logic.
- **Planner**: Study, exam prep, project, and application goals with due dates, reminders, weekly progress bar, and streak counter.
- **Exams**: Tracker for KCET, NEET UG, JEE Main/Advanced, CUET UG, CA Foundation, CLAT, NATA, NDA, NCHM JEE, DCET, GATE, and PGCET.
- **More**: PUC vs Diploma vs ITI comparison, scholarships (NSP, Karnataka SSP, AICTE Pragati & Saksham), free learning links, documents checklist, career explorer, 5-question "How to choose" quiz, progress badges, English/Kannada toggle, JSON export/import, and Admin moderation console.

## Setup

1. Configure Firebase in AI Studio (`ProvisionFirebase` with `firestore` and `ai_logic`), which generates `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`.
2. Deploy `firestore.rules` to your provisioned Firestore database.
3. Build with `./gradlew assembleDebug`.

## Disclaimer

Information from public sources and student reviews. Rules, fees, cut-offs and dates change every year. Verify on official websites.
