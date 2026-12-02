#!/usr/bin/env python3
"""
ValueLine Quantitative Football Analytics Engine (Zero-Dependency CLI)

Deterministic port of ValueLine's Poisson + Historical BTTS model, Expected Goals
projection, Fair Odds / EV% market edge calculator, and Risk-Profiled Accumulator Builder.
Uses Python 3 standard library only.
"""

import argparse
import csv
import json
import math
import os
import sys
import urllib.request
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple


DEFAULT_STATS = (2.5, 0.50, 0.35)  # avg_total_goals, btts_rate, win_rate

PREFIXES_TO_STRIP = (
    "hnk ", "tc ", "sc ", "krc ", "fc ", "cf ", "ac ", "as ",
    "real ", "sporting ", "inter "
)


def clean_name(name: str) -> str:
    if not name:
        return ""
    s = name.lower().strip()
    for token in PREFIXES_TO_STRIP:
        s = s.replace(token, "")
    s = s.replace(" fc", "").strip()
    return s


class StatsEngine:
    def __init__(self, csv_path: Optional[Path] = None):
        if csv_path is None:
            csv_path = Path(__file__).resolve().parent.parent / "assets" / "stats.csv"
        self.csv_path = csv_path
        self.stats_map: Dict[str, Tuple[float, float, float]] = {}
        self.display_names: Dict[str, str] = {}
        self._load()

    def _load(self) -> None:
        if not self.csv_path.exists():
            return
        with self.csv_path.open("r", encoding="utf-8") as f:
            reader = csv.reader(f)
            next(reader, None)  # skip header
            for row in reader:
                if not row or row[0].strip().startswith("#") or len(row) < 4:
                    continue
                try:
                    raw_name = row[0].strip()
                    key = clean_name(raw_name)
                    avg_goals = float(row[1].strip())
                    btts_rate = float(row[2].strip())
                    win_rate = float(row[3].strip())
                    self.stats_map[key] = (avg_goals, btts_rate, win_rate)
                    self.display_names[key] = raw_name
                except ValueError:
                    continue

    def get_team_stats(self, team_name: str) -> Tuple[Tuple[float, float, float], bool]:
        key = clean_name(team_name)
        if key in self.stats_map:
            return self.stats_map[key], False
        # Partial match fallback
        for k, val in self.stats_map.items():
            if key and (key in k or k in key):
                return val, False
        return DEFAULT_STATS, True

    def predict_match_total(self, home: str, away: str) -> float:
        (h_goals, _, _), _ = self.get_team_stats(home)
        (a_goals, _, _), _ = self.get_team_stats(away)
        return (h_goals + a_goals) / 2.0

    def predict_btts_prob(self, home: str, away: str) -> float:
        (h_goals, h_btts, _), _ = self.get_team_stats(home)
        (a_goals, a_btts, _), _ = self.get_team_stats(away)

        home_lambda = h_goals / 2.0
        away_lambda = a_goals / 2.0

        p_home_scores = 1.0 - math.exp(-home_lambda)
        p_away_scores = 1.0 - math.exp(-away_lambda)

        poisson = p_home_scores * p_away_scores
        historical = (h_btts + a_btts) / 2.0
        return 0.7 * poisson + 0.3 * historical


def is_odd_in_risk_range(price: float, risk: str) -> bool:
    risk = risk.lower()
    if risk == "safe":
        return 1.05 <= price <= 1.70
    if risk == "medium":
        return 1.05 <= price <= 2.20
    if risk == "risky":
        return 1.05 <= price <= 15.0
    raise ValueError(f"Unsupported risk profile: {risk}. Use safe, medium, or risky.")


def check_name_match(bet_name: str, team_name: str) -> bool:
    b = bet_name.lower().strip()
    t = team_name.lower().strip()
    return b == t or (b in t) or (t in b)


def calculate_safety_score(
    engine: StatsEngine,
    home: str,
    away: str,
    opt_name: str,
    odds: float,
    point: Optional[float],
    risk: str,
) -> float:
    (_, _, win_home), _ = engine.get_team_stats(home)
    (_, _, win_away), _ = engine.get_team_stats(away)
    predicted_goals = engine.predict_match_total(home, away)
    btts_prob = engine.predict_btts_prob(home, away)

    bet_lower = opt_name.lower().strip()
    base_score = 0.0

    # 1. Head-to-Head Match Winner
    if check_name_match(bet_lower, home) or check_name_match(bet_lower, away):
        is_home = check_name_match(bet_lower, home)
        win_rate = win_home if is_home else win_away
        expected_value = win_rate * odds

        if win_rate > 0.70:
            base_score = expected_value * 1.5
        elif odds > 3.0:
            base_score = expected_value * 0.5
        else:
            base_score = expected_value * 1.1

        if is_home and win_rate > 0.60:
            base_score *= 1.1

    # 2. Over Goals Markets
    elif bet_lower.startswith("over") and point is not None:
        if 2.0 <= point <= 2.75:
            goal_factor = (predicted_goals / 2.5) * 0.6 + (btts_prob * 0.4)
            base_score = goal_factor * odds
            if risk == "safe":
                base_score *= 0.9
        elif point < 2.0:
            base_score = (predicted_goals / 1.5) * odds * 0.4
        elif point >= 3.0 and predicted_goals > 3.5:
            base_score = (predicted_goals / point) * odds * 0.7

    # 3. BTTS Yes Market
    elif "btts" in bet_lower and "no" not in bet_lower:
        base_score = btts_prob * odds * 1.15

    # Safety boost for low-variance legs
    if base_score > 0:
        if odds <= 1.35:
            base_score *= 1.7
        if odds <= 1.60:
            base_score *= 1.3

    return base_score


def cmd_analyze(engine: StatsEngine, args: argparse.Namespace) -> None:
    (h_goals, h_btts, h_win), h_fallback = engine.get_team_stats(args.home)
    (a_goals, a_btts, a_win), a_fallback = engine.get_team_stats(args.away)

    btts_prob = engine.predict_btts_prob(args.home, args.away)
    exp_goals = engine.predict_match_total(args.home, args.away)
    fair_btts_odd = 1.0 / max(btts_prob, 0.01)

    status = "HIGH" if btts_prob > 0.60 else ("LOW" if btts_prob < 0.45 else "MEDIUM")

    result: Dict[str, Any] = {
        "fixture": f"{args.home} vs {args.away}",
        "projected_total_goals": round(exp_goals, 2),
        "totals_lean": "Over 2.5" if exp_goals >= 2.5 else "Under 2.5",
        "btts_probability_pct": round(btts_prob * 100.0, 1),
        "btts_tier": status,
        "fair_btts_odd": round(fair_btts_odd, 2),
        "home_stats": {
            "team": args.home,
            "avg_total_goals": h_goals,
            "btts_rate_pct": round(h_btts * 100, 1),
            "win_rate_pct": round(h_win * 100, 1),
            "using_fallback_prior": h_fallback,
        },
        "away_stats": {
            "team": args.away,
            "avg_total_goals": a_goals,
            "btts_rate_pct": round(a_btts * 100, 1),
            "win_rate_pct": round(a_win * 100, 1),
            "using_fallback_prior": a_fallback,
        },
    }

    if args.market_btts_odd is not None and args.market_btts_odd > 1.0:
        edge_pct = (args.market_btts_odd / fair_btts_odd - 1.0) * 100.0
        result["market_btts_odd"] = round(args.market_btts_odd, 2)
        result["btts_edge_pct"] = round(edge_pct, 2)
        result["value_signal"] = "POSITIVE_EV" if edge_pct > 0 else "NEGATIVE_EV"

    print(json.dumps(result, indent=2))


def cmd_scan(engine: StatsEngine, args: argparse.Namespace) -> None:
    fixtures = json.loads(Path(args.fixtures).read_text(encoding="utf-8"))
    ranked = []
    for fx in fixtures:
        home = fx["home"]
        away = fx["away"]
        date = fx.get("date", "TBD")
        btts_prob = engine.predict_btts_prob(home, away)
        exp_goals = engine.predict_match_total(home, away)
        fair_odd = 1.0 / max(btts_prob, 0.01)
        tier = "HIGH" if btts_prob > 0.60 else ("LOW" if btts_prob < 0.45 else "MEDIUM")
        ranked.append({
            "date": date,
            "fixture": f"{home} vs {away}",
            "btts_probability_pct": round(btts_prob * 100.0, 1),
            "projected_total_goals": round(exp_goals, 2),
            "fair_btts_odd": round(fair_odd, 2),
            "btts_tier": tier,
        })

    ranked.sort(key=lambda x: x["btts_probability_pct"], reverse=True)
    print(json.dumps({"count": len(ranked), "rankings": ranked}, indent=2))


def cmd_build_slip(engine: StatsEngine, args: argparse.Namespace) -> None:
    fixtures = json.loads(Path(args.fixtures).read_text(encoding="utf-8"))
    risk = args.risk.lower()
    target_odds = float(args.target_odds)

    candidates = []
    for fx in fixtures:
        home = fx["home"]
        away = fx["away"]
        date = fx.get("date", "TBD")
        for opt in fx.get("odds", []):
            price = float(opt["price"])
            if not is_odd_in_risk_range(price, risk):
                continue
            name = str(opt["name"])
            point = float(opt["point"]) if opt.get("point") is not None else None
            score = calculate_safety_score(engine, home, away, name, price, point, risk)
            if score > 0.65:
                candidates.append({
                    "date": date,
                    "home": home,
                    "away": away,
                    "selection": f"{name} {point}" if point is not None else name,
                    "price": price,
                    "score": round(score, 3),
                    "btts_pct": round(engine.predict_btts_prob(home, away) * 100.0, 1),
                    "projected_goals": round(engine.predict_match_total(home, away), 2),
                })

    candidates.sort(key=lambda c: c["score"], reverse=True)

    slip = []
    used_matches = set()
    total_odd = 1.0

    for cand in candidates:
        if total_odd * cand["price"] > target_odds * 1.25:
            continue
        match_key = f"{cand['home']} vs {cand['away']}"
        if match_key in used_matches:
            continue

        tags = []
        if cand["price"] < 1.40:
            tags.append("HIGH_WIN_RATE")
        elif "over 2.5" in cand["selection"].lower() and cand["score"] > 3.0:
            tags.append("HIGH_GOALS")

        slip.append({
            "date": cand["date"],
            "fixture": match_key,
            "selection": cand["selection"],
            "decimal_odd": cand["price"],
            "model_score": cand["score"],
            "btts_probability_pct": cand["btts_pct"],
            "projected_total_goals": cand["projected_goals"],
            "tags": tags,
        })
        used_matches.add(match_key)
        total_odd *= cand["price"]

        if total_odd >= target_odds * 0.95:
            break

    implied_prob = (1.0 / total_odd) * 100.0 if slip else 0.0
    output = {
        "risk_profile": risk,
        "target_odds": target_odds,
        "actual_total_odds": round(total_odd, 2) if slip else 0.0,
        "implied_joint_probability_pct": round(implied_prob, 2),
        "selections_count": len(slip),
        "selections": slip,
    }
    print(json.dumps(output, indent=2))


def cmd_teams(engine: StatsEngine, args: argparse.Namespace) -> None:
    query = (args.search or "").lower().strip()
    matches = []
    for key, display in sorted(engine.display_names.items(), key=lambda kv: kv[1]):
        if not query or query in display.lower() or query in key:
            avg_g, btts, wr = engine.stats_map[key]
            matches.append({
                "team": display,
                "avg_total_goals": avg_g,
                "btts_rate_pct": round(btts * 100, 1),
                "win_rate_pct": round(wr * 100, 1),
            })
    print(json.dumps({"count": len(matches), "teams": matches}, indent=2))


def cmd_fetch(args: argparse.Namespace) -> None:
    api_key = os.environ.get("THE_ODDS_API_KEY", "").strip()
    if not api_key:
        print(json.dumps({
            "error": "THE_ODDS_API_KEY environment variable not set. Use web search tools to populate fixtures JSON instead."
        }, indent=2))
        sys.exit(1)

    url = (
        f"https://api.the-odds-api.com/v4/sports/{args.league}/odds/"
        f"?regions=eu&markets=h2h,totals&bookmakers=betclic_fr,pinnacle&apiKey={api_key}"
    )
    req = urllib.request.Request(url, headers={"User-Agent": "ValueLine-Skill/1.0"})
    with urllib.request.urlopen(req, timeout=15) as resp:
        raw = json.loads(resp.read().decode("utf-8"))

    normalized = []
    for item in raw:
        odds_list = []
        for bk in item.get("bookmakers", [])[:1]:
            for market in bk.get("markets", []):
                for outcome in market.get("outcomes", []):
                    entry: Dict[str, Any] = {
                        "name": outcome.get("name"),
                        "price": outcome.get("price"),
                    }
                    if "point" in outcome:
                        entry["point"] = outcome["point"]
                    odds_list.append(entry)
        normalized.append({
            "date": str(item.get("commence_time", ""))[:10],
            "home": item.get("home_team", ""),
            "away": item.get("away_team", ""),
            "odds": odds_list,
        })

    if args.out:
        Path(args.out).write_text(json.dumps(normalized, indent=2), encoding="utf-8")
    print(json.dumps({"league": args.league, "fixtures_loaded": len(normalized)}, indent=2))


def main() -> None:
    parser = argparse.ArgumentParser(description="ValueLine Football Quantitative Analytics Engine")
    sub = parser.add_subparsers(dest="command", required=True)

    p_analyze = sub.add_parser("analyze", help="Deep statistical & value analysis for a single match")
    p_analyze.add_argument("--home", required=True, help="Home team name")
    p_analyze.add_argument("--away", required=True, help="Away team name")
    p_analyze.add_argument("--market-btts-odd", type=float, default=None, help="Optional market decimal odd for BTTS Yes")

    p_scan = sub.add_parser("scan", help="Rank a JSON list of fixtures by BTTS probability and xG")
    p_scan.add_argument("--fixtures", required=True, help="Path to fixtures JSON file")

    p_slip = sub.add_parser("build-slip", help="Build a risk-profiled accumulator slip")
    p_slip.add_argument("--fixtures", required=True, help="Path to fixtures JSON file")
    p_slip.add_argument("--target-odds", type=float, default=5.0, help="Target combined decimal odds")
    p_slip.add_argument("--risk", choices=["safe", "medium", "risky"], default="safe", help="Risk profile")

    p_teams = sub.add_parser("teams", help="List/search clubs in the bundled stats dataset")
    p_teams.add_argument("--search", default="", help="Optional team substring filter")

    p_fetch = sub.add_parser("fetch", help="Optional: fetch live odds using THE_ODDS_API_KEY env var")
    p_fetch.add_argument("--league", default="soccer_epl", help="The Odds API league key")
    p_fetch.add_argument("--out", default="", help="Output path for normalized fixtures JSON")

    args = parser.parse_args()
    engine = StatsEngine()

    if args.command == "analyze":
        cmd_analyze(engine, args)
    elif args.command == "scan":
        cmd_scan(engine, args)
    elif args.command == "build-slip":
        cmd_build_slip(engine, args)
    elif args.command == "teams":
        cmd_teams(engine, args)
    elif args.command == "fetch":
        cmd_fetch(args)


if __name__ == "__main__":
    main()
