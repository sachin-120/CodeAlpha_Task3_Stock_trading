# Stock Trading Platform (Console-based Java Application)

A complete console-based Stock Trading Platform simulating a basic stock market environment. Built entirely in Java using clean Object-Oriented Programming (OOP) principles. It handles price fluctuations, persistent storage via File I/O, user balance validations, portfolio allocations, and transaction history tracking.

---

## Developer Contact Information
* **Developer**: Sachin Santosh Sharma
* **LinkedIn**: [Sachin Santosh Sharma on LinkedIn](https://www.linkedin.com/in/sachin-santosh-sharma-b93345404/)
* **GitHub Repository**: [Configure your GitHub Remote repository here]

---

## Directory Structure
```text
CodeAlpha_Task3_Stock_trading/
├── data/
│   ├── user.txt            # Stores user's balance and username
│   ├── portfolio.txt       # Stores owned stocks, quantities, and cost bases
│   ├── transactions.txt    # Stores logs of all buy/sell transactions
│   └── stocks.txt          # Stores the active stock market prices
├── src/
│   └── platform/
│       ├── model/
│       │   ├── Stock.java         # Stock model (Symbol, Name, Price updates)
│       │   ├── Portfolio.java     # Manages holdings and average cost basis
│       │   ├── Transaction.java   # Records individual transaction records
│       │   └── User.java          # Aggregates portfolio, cash balance, and logic
│       ├── service/
│       │   ├── MarketService.java  # Simulates stock fluctuations & market lists
│       │   └── StorageService.java # Custom File I/O persistence engine
│       └── TradingPlatform.java   # Console UI menu loop and main entry point
├── README.md               # Documentation and execution instructions
└── run.bat                 # Helper script to compile and run the application
```

---

## Core OOP Concepts Applied
1. **Encapsulation**: Fields are kept private (`private`) and exposed strictly via getters, setters, and behavior methods. Inputs are validated before updating any internal fields.
2. **Modular Design**: Separated concerns into **model classes** (data representations) and **service classes** (business logic, file persistence, and market simulations).
3. **Collections Framework**:
   * `HashMap` and `LinkedHashMap` used for managing stock listings and portfolio holdings with O(1) retrieval times.
   * `ArrayList` used for transaction history list operations.
4. **Exception Handling**: Standard and runtime exceptions (e.g. `IllegalArgumentException`) are thrown during bad actions (e.g. buying with insufficient funds) and safely caught in the console UI layer to print readable errors instead of crashing.
5. **Data Persistence**: State is saved after every buy/sell transaction, and auto-loaded on startup, maintaining balance, portfolio shares, and transaction history.

---

## How to Compile and Run

### Option 1: Using the Command Line (Manual)
1. Open terminal / command prompt.
2. Navigate to the project directory:
   ```cmd
   cd C:\Users\sachi\OneDrive\Desktop\CodeAlpha_Task3_Stock_trading
   ```
3. Compile all Java source files:
   ```cmd
   javac -d bin src/platform/model/*.java src/platform/service/*.java src/platform/TradingPlatform.java
   ```
4. Run the program:
   ```cmd
   java -cp bin platform.TradingPlatform
   ```

---

## Sample Program Run Output

### 1. View Market Data
```text
============================================================
                       MARKET DATA                          
============================================================
Symbol | Company Name         | Price     | Change %
------------------------------------------------------------
AAPL   | Apple Inc.           | $   178.23 | ▲ +1.56%
MSFT   | Microsoft Corp.      | $   321.40 | ▼ -1.17%
GOOGL  | Alphabet Inc.        | $   134.10 | ▲ +0.45%
...
```

### 2. View Portfolio Asset Allocation Performance
```text
============================================================
                    PORTFOLIO PERFORMANCE                   
============================================================
Initial Deposited Assets Value: $10,000.00
Current Portfolio Valuation:   $10,245.50
Net Platform Performance:      ▲ +$245.50 (▲ 2.46%)
------------------------------------------------------------
Asset Allocation Breakdown:
Cash Cash: ████████████████████░░░░░░░░░░ 65.4% ($6700.00)
AAPL    : ██████░░░░░░░░░░░░░░░░░░░░░░░░ 20.2% ($2069.80)
GOOGL   : ████░░░░░░░░░░░░░░░░░░░░░░░░░░ 14.4% ($1475.70)
============================================================
```
