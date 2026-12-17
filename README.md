# DanielVerse E-commerce Tools (JetBrains plugin)

Four offline e-commerce calculators in one IntelliJ Platform tool window,
for developers who also sell online:

- **TariffScope** - landed cost: product cost + shipping + duty % + fees vs
  sale price, with profit per unit and margin %.
- **ReturnScope** - returns impact: orders, return rate, average order value
  and return shipping cost become expected returns, refund impact, net
  revenue and cost per order.
- **ListingScope** - listing checklist score 0-100 (title, images, bullets,
  keywords, 25 points each) with concrete tips.
- **StockPilot** - reorder point, days of stock left and a suggested order
  quantity (30-day cover) from daily sales, lead time and a safety factor.

Fully English UI. No network calls, no telemetry, no account, no license
lock. The only link is the explicit "Open pilot pricing" button, which opens
https://danielverse-store.pages.dev/pricing in your browser when clicked.
Hosted pilot editions are optional and not required to use this plugin.

Honest limits: estimates for planning only - not tax, customs, accounting or
inventory advice. Real duty depends on HS code, origin and trade programs.

## Build

Requires JDK 21. On Windows, double-click `START-HERE.bat` and choose:
1 = tests, 2 = sandbox IDE, 3 = build plugin zip
(`build/distributions/danielverse-ecommerce-tools-1.0.0.zip`).

Or from a terminal:

```
./gradlew test
./gradlew runIde
./gradlew buildPlugin
```

Plugin id `com.danielverse.ecommerce-tools`, since-build 242, no until-build
cap. MIT licensed. Vendor: DanielVerse / Chenghan Yang.
