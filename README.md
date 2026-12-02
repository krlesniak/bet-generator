# ValueLine — Football Analytics & Market Value Engine

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-2563EB?style=for-the-badge&logo=java&logoColor=white)
![Gemini AI](https://img.shields.io/badge/Powered%20By-Gemini%20AI-D97736?style=for-the-badge&logo=googlegemini&logoColor=white)
![Agent Skill](https://img.shields.io/badge/AI%20Agent%20Skill-SKILL.md-10B981?style=for-the-badge)

**ValueLine** is a quantitative football analytics and market-value desktop application (also packaged as a portable **AI Agent Skill** for Claude Code, Cursor, Codex, and Agensi.io). It combines live European bookmaker odds across **8 competitions** with Poisson goal modeling, historical club metrics, implied fair-odds edge (`+EV%`) analysis, and an integrated **Gemini AI Quantitative Analyst**.

---

## Dashboard Preview

### Smart Accumulator Slip Builder
![Smart Slip Dashboard](bet-gen/src/main/resources/images/main_dashboard.png)
*Refined charcoal & muted-amber dark interface featuring target multiplier presets, risk profiles, fixture window toggles (`24H` / `3D` / `7D`), live payout calculator, and one-click slip export.*

### BTTS Probability & Expected Goals Scanner
![BTTS Market Scanner](bet-gen/src/main/resources/images/btts_analysis.png)
*Automated market scanner ranking upcoming European fixtures by blended Poisson + historical BTTS probability and projected match goals.*

### Deep Match Analytics & Value Edge
![Match Detail View](bet-gen/src/main/resources/images/match_details.png)
*Head-to-head statistical breakdown with fair-odd vs. market-odd edge calculation, expected total goals, recent 5-match form, and dual-tone comparison bars.*

### ValueLine AI Quantitative Analyst
![ValueLine AI Analyst](bet-gen/src/main/resources/images/chat_bot.png)
*Interactive Gemini-powered analyst with real-time slip context, quick audit prompts, and streaming markdown responses.*

---

## AI Agent Skill (`SKILL.md`)

ValueLine's quantitative engine is also packaged as a zero-dependency Python 3 skill in [`agensi-skill/valueline-football-analytics/`](agensi-skill/valueline-football-analytics/):

```text
agensi-skill/valueline-football-analytics/
├── SKILL.md                  # Agent discovery manifest & execution workflow
├── scripts/
│   └── valueline_engine.py   # Zero-dependency Python 3 Poisson/EV/Slip CLI
├── assets/
│   └── stats.csv             # 170+ European clubs baseline dataset
└── references/
    └── methodology.md        # Mathematical formulas & risk profiles
```

Run standalone from CLI or load directly into Claude Code / Cursor / Agensi.io:

```bash
python3 agensi-skill/valueline-football-analytics/scripts/valueline_engine.py \
  analyze --home "Liverpool" --away "Chelsea" --market-btts-odd 1.75
```

---

## Quick Start (Desktop Application)

### 1. Prerequisites
* **Java (JDK) 21** (or 17+) installed on your system.
* **Maven 3.9+** (if building from source).

### 2. API Configuration (External & Git-Safe)
Copy [`application.properties.example`](application.properties.example) to `application.properties` in the project directory (or `~/.valueline/application.properties` for `.app` bundle launches) and insert your own keys:

```properties
bet.api.key.v2=YOUR_THE_ODDS_API_KEY
football.api.key=YOUR_RAPIDAPI_FOOTBALL_KEY
gemini.api.key=YOUR_GOOGLE_GEMINI_KEY
```

*Never commit `application.properties` or embed API keys inside distributed `.jar` files. Environment variables (`BET_API_KEY_V2`, `FOOTBALL_API_KEY`, `GEMINI_API_KEY`) are also supported.*

### 3. API Key Providers
* **The Odds API** — https://the-odds-api.com
* **API-Football** — via RapidAPI
* **Google Gemini AI** — https://aistudio.google.com/apikey

### 4. Build & Run
```bash
mvn clean compile
./run.sh
```

---

## Core Quantitative Features

* **8 European Competitions**: Premier League, La Liga, Serie A, Bundesliga, Ligue 1, UEFA Champions League, UEFA Europa League, and UEFA Conference League.
* **Poisson + Historical BTTS Model**: Blends theoretical independent Poisson goal arrival probabilities (`70%`) with empirical club BTTS rates (`30%`).
* **Fair Odds & Market Edge (`EV%`)**: Computes implied fair decimal odds (`1 / P(BTTS)`) against market prices to surface positive expected-value opportunities.
* **Risk-Managed Slip Engine**: Choose between **Conservative** (`1.05`–`1.70`), **Balanced** (`1.05`–`2.20`), and **Aggressive** (`1.05`–`15.0`) profiles across `24H`, `3-Day`, or `7-Day` fixture windows.
* **Smart Local Caching**: Caches league market feeds locally for 24 hours to minimize API token usage.

---

*Disclaimer: ValueLine provides statistical probability modeling and market analytics for informational purposes only and does not guarantee outcomes.*
