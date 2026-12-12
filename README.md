<p align="center">
  <img src="./assets/tq.gif" alt="TradeQuest Demo" width="100%">
</p>

# TradeQuest

### A Java-Based Stock Market Paper Trading Simulator

TradeQuest is a desktop-based paper trading application developed using Java Swing. It provides an interactive environment to explore stock market trading using virtual capital, simulated transactions, and periodically refreshed market prices.

The application focuses on the Indian equity market, bringing together stock monitoring, portfolio management, trade execution, and trader performance comparisons in a single desktop interface.

## Features

**Market Dashboard**
- Explore a 50-stock Nifty-focused Indian equity watchlist.
- View stock prices, price movements, and percentage changes.
- Search stocks by symbol.
- Filter stocks across Financial, IT, Energy, Consumer, Auto, and Pharma sectors.

**Paper Trading**
- Start with a choice of virtual capital allocations.
- Execute simulated buy and sell orders.
- Validate available cash and existing share holdings.
- Track cash balance after every transaction.

**Portfolio Management**
- Monitor stock holdings and quantities.
- View average buying prices and current market prices.
- Calculate unrealised profit/loss and percentage returns.
- Track overall portfolio value.

**Trade History**
- Maintain a transaction log containing:
  - Transaction timestamp
  - Buy/sell classification
  - Stock symbol
  - Execution price
  - Quantity
  - Transaction value
  - Remaining cash balance

**Trader Leaderboard**
- Compare portfolio performance against simulated trader profiles.
- Rank traders based on total portfolio value.
- Monitor profit/loss and percentage returns.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Desktop Interface | Java Swing |
| Market Data | Yahoo Finance |
| Architecture | Object-Oriented Programming |
| Concurrency | Java Threads and Swing Event Dispatch Thread |

## Market Data

TradeQuest retrieves stock prices through the Yahoo Finance Chart API.

The application periodically refreshes market quotes and uses locally simulated price movements between market data refreshes. Fallback prices are available when external data retrieval fails.

## Getting Started

### Prerequisites

- Java Development Kit (JDK 8 or later)
- Internet connection for market data retrieval
- Java-compatible IDE or terminal

### Installation

Clone the repository:

```bash
git clone https://github.com/ryanconquers/TradeQuest.git
```

Navigate into the project directory:

```bash
cd TradeQuest
```

### Compile and Run

Compile the Java source files:

```bash
mkdir -p out
javac -d out *.java
```

Launch the application:

```bash
java -cp out MainApp
```

The application launches with a splash screen, followed by trader login and the main trading dashboard.

## Application Workflow

1. Launch TradeQuest.
2. Enter a trader name.
3. Select an initial virtual capital allocation.
4. Explore the stock market dashboard.
5. Search and filter available stocks.
6. Execute simulated buy and sell transactions.
7. Monitor portfolio performance.
8. Compare performance through the leaderboard.
9. Review individual transactions in the trade log.

## Project Architecture

The application uses Java object-oriented design, with separate classes responsible for the user interface, financial models, market data, and trading operations.

| Component | Responsibility |
|---|---|
| `MainApp.java` | Application entry point |
| `SplashScreen.java` | Initial application screen |
| `LoginScreen.java` | Trader onboarding and virtual capital selection |
| `MainFrame.java` | Main application window and navigation |
| `MarketPanel.java` | Stock discovery and trade execution interface |
| `PortfolioPanel.java` | Portfolio holdings and performance |
| `LeaderboardPanel.java` | Trader rankings |
| `TradeLogPanel.java` | Transaction history |
| `PriceService.java` | External market price retrieval |
| `TradeService.java` | Buy/sell transaction logic |
| `User.java` | Trader information and cash balance |
| `Stock.java` | Stock representation |
| `TradeLog.java` | Transaction records |
| `LeaderboardEntry.java` | Trader ranking and performance metrics |
| `TradeException.java` | Trading-related exception handling |

*Note: The repository currently stores Java source files and compiled `.class` files in its root directory, although the source code declares logical packages such as `ui`, `model`, `service`, and `exception`.*

## Future Scope

- Persistent user profiles and transaction history.
- Historical market data integration.
- Brokerage and transaction-cost simulation.
- Advanced portfolio performance and risk analytics.
- Historical strategy testing and backtesting.
- Improved project structure and automated testing.

## Disclaimer

TradeQuest is an educational paper-trading simulator. All transactions use virtual capital. The application does not execute real market orders, provide investment advice, or guarantee real-time market data accuracy.

---

**Built with Java | Exploring Financial Markets Through Simulation**
