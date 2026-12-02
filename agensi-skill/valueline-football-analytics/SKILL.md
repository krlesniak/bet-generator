---
name: valueline-football-analytics
description: Quantitative European football analytics, Poisson BTTS probability modeling, expected goals (xG) projection, fair-odds market edge calculation, and risk-profiled accumulator slip construction. Use whenever a user asks to analyze upcoming football/soccer fixtures, rank BTTS opportunities, evaluate decimal odds for positive expected value (+EV), or assemble a risk-managed multi-leg football slip across EPL, La Liga, Serie A, Bundesliga, Ligue 1, and UEFA competitions.
license: MIT
compatibility: Requires python3 (standard library only, zero external packages). Works with any web search tool or optional THE_ODDS_API_KEY.
allowed-tools: Bash(python3:*) Read Write
metadata:
  author: Krzysztof
  version: "1.0.0"
  category: sports-analytics
  brand: ValueLine
---

# ValueLine — Quantitative Football Analytics & Market Value Engine

You are operating the **ValueLine** quantitative football modeling engine. Your job is to transform live or user-supplied European football fixtures and decimal market odds into deterministic, mathematically grounded probability reports, BTTS rankings, fair-odds value edges, and risk-profiled accumulator slips.

Never fabricate historical club stats or calculate Poisson/EV numbers by hand when the deterministic engine in `scripts/valueline_engine.py` is available.

---

## Bundled Assets

- `scripts/valueline_engine.py` — Zero-dependency Python 3 quantitative engine (Poisson + Historical BTTS blend, Expected Goals projection, Fair Odd & EV% edge calculator, Safety-Scored Accumulator Builder).
- `assets/stats.csv` — Curated baseline dataset covering 170+ European football clubs (Premier League, La Liga, Serie A, Bundesliga, Ligue 1, UEFA Champions/Europa/Conference League) with average total goals, historical BTTS rate, and win rate.
- `references/methodology.md` — Full mathematical formulas and risk-profile thresholds.

---

## Workflow

### Step 1: Identify the User's Request Mode

Determine which of the three analytical workflows the user needs:

1. **Single Match Deep Dive** — User asks about a specific matchup (e.g. *"Analyze Arsenal vs Chelsea, is BTTS @ 1.80 good value?"*).
2. **BTTS & xG Market Scanner** — User asks to scan/rank a slate of upcoming fixtures for highest BTTS probability and goal expectancy.
3. **Smart Accumulator Builder** — User specifies a **target multiplier** (e.g. `5.0`) and **risk profile** (`safe`, `medium`, or `risky`) and wants an optimized multi-leg slip with full risk audit.

---

### Step 2: Gather Fixtures & Live Market Odds (Zero-Config Friendly)

Use whichever data source is available in your environment (in priority order):

1. **User-provided fixtures/odds**: If the user pasted matchups and decimal odds directly, structure them into a temporary JSON file (schema below).
2. **Agensi / Agent Web Search Tools (Recommended — No user API key required)**:
   - Use your available search tools (e.g., Google search / live web results) to retrieve upcoming European league fixtures for the requested window (default: next 7 days) along with current decimal odds for **Match Winner (1X2 / H2H)**, **Over/Under Goals (1.5 / 2.5 / 3.5)**, and **BTTS (Yes)**.
   - Cross-check recent team news/injuries if requested.
3. **Optional Direct Odds API**: If the environment exposes `THE_ODDS_API_KEY`, `scripts/valueline_engine.py fetch` can pull live EU bookmaker odds directly for supported league keys (`soccer_epl`, `soccer_spain_la_liga`, `soccer_italy_serie_a`, `soccer_germany_bundesliga`, `soccer_france_ligue_one`, `soccer_uefa_champs_league`, `soccer_uefa_europa_league`, `soccer_uefa_europa_conference_league`).

#### Fixture JSON Schema (for `scan` and `build-slip`)
```json
[
  {
    "date": "2026-12-05",
    "home": "Arsenal",
    "away": "Chelsea",
    "odds": [
      {"name": "Arsenal", "price": 1.68},
      {"name": "Chelsea", "price": 4.90},
      {"name": "Over", "point": 2.5, "price": 1.72},
      {"name": "BTTS Yes", "price": 1.78}
    ]
  }
]
```

---

### Step 3: Run the Deterministic Quantitative Engine

Always invoke `scripts/valueline_engine.py` rather than estimating math manually:

- **Single Match Analysis**:
  ```bash
  python3 scripts/valueline_engine.py analyze --home "Arsenal" --away "Chelsea" --market-btts-odd 1.78
  ```

- **BTTS & Expected Goals Market Scan**:
  ```bash
  python3 scripts/valueline_engine.py scan --fixtures /tmp/fixtures.json
  ```

- **Smart Risk-Profiled Slip Construction**:
  ```bash
  python3 scripts/valueline_engine.py build-slip --fixtures /tmp/fixtures.json --target-odds 5.0 --risk safe
  ```
  Supported `--risk` profiles:
  - `safe` (Conservative — decimal odds `1.05`–`1.70`, prioritizes high win-rate home favorites & strong goal floors)
  - `medium` (Balanced — decimal odds `1.05`–`2.20`, balances expected value and goal expectancy)
  - `risky` (Aggressive — decimal odds `1.05`–`15.0`, hunts high-yield upside)

- **Inspect Known Teams in Dataset**:
  ```bash
  python3 scripts/valueline_engine.py teams --search "Madrid"
  ```

---

### Step 4: Present the Analytical Report

Format your response cleanly for fast executive scanning:

1. **Summary Table** — Include Fixture, Date, Selection, Decimal Odd, Model Probability / BTTS %, Projected Total Goals (`xG`), and Value Edge (`+EV%` or `-EV%`).
2. **Key Quantitative Highlights** — Call out the strongest positive-edge opportunity (`Fair Odd < Market Odd`) and any high-variance leg that increases slip fragility.
3. **Risk Audit (for Accumulators)** — State combined decimal odds, implied joint win probability (`1 / total_odds`), number of legs, and whether any correlated risk exists (e.g., multiple heavy away favorites or high-variance 2.5+ lines).
4. **Responsible Analytics Note** — Always end with a brief one-line reminder that outputs are statistical probability models for informational analysis, not guaranteed outcomes.

---

## Guardrails & Best Practices

- Never promise guaranteed returns or "sure wins". Frame all outputs strictly as probability modeling, implied odds comparison, and expected value (`EV`) analytics.
- If a team is not present in `assets/stats.csv`, the engine automatically falls back to European league averages (`2.50` avg total goals, `50%` BTTS rate, `35%` win rate) and flags `using_fallback: true` — explicitly mention this in your report so the user knows the estimate used baseline priors.
- Never log, print, or exfiltrate user API keys.
