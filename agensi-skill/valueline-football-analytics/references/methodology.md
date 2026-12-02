# ValueLine Quantitative Methodology

## 1. Expected Match Goals (`xG` Proxy)
For home club $H$ and away club $A$:

$$\text{ProjectedTotal} = \frac{\text{AvgTotalGoals}_H + \text{AvgTotalGoals}_A}{2}$$

## 2. Blended Poisson + Historical BTTS Model
Team scoring intensities are approximated via symmetric split lambdas:

$$\lambda_H = \frac{\text{AvgTotalGoals}_H}{2}, \quad \lambda_A = \frac{\text{AvgTotalGoals}_A}{2}$$

Under independent Poisson goal arrivals, the probability that each team scores at least once is:

$$P_{\text{Poisson}}(\text{BTTS}) = \left(1 - e^{-\lambda_H}\right)\left(1 - e^{-\lambda_A}\right)$$

This theoretical probability is blended 70/30 with empirical BTTS frequency:

$$P(\text{BTTS}) = 0.70 \cdot P_{\text{Poisson}}(\text{BTTS}) + 0.30 \cdot \frac{\text{BTTS}_H + \text{BTTS}_A}{2}$$

## 3. Fair Odds & Market Edge (`EV%`)
$$\text{FairOdd} = \frac{1}{\max(P(\text{BTTS}), 0.01)}$$

$$\text{Edge\%} = \left(\frac{\text{MarketOdd}}{\text{FairOdd}} - 1\right) \times 100$$

A positive edge (`Edge% > 0`) indicates the market price implies a lower probability than the model estimate.

## 4. Risk Profiles for Accumulator Assembly
| Profile | Decimal Odds Filter | Strategy Focus |
| :--- | :--- | :--- |
| `safe` (Conservative) | `1.05` – `1.70` | High win-rate home favorites, conservative Over lines, safety boosts for `<= 1.60` |
| `medium` (Balanced) | `1.05` – `2.20` | Balanced EV + goal expectancy (`Over 2.5`, BTTS, strong home sides) |
| `risky` (Aggressive) | `1.05` – `15.0` | Higher-multiplier upside selections while enforcing minimum score floor (`> 0.65`) |
