package platform;

import platform.model.Stock;
import platform.model.Transaction;
import platform.model.User;
import platform.service.MarketService;
import platform.service.StorageService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main application class that runs the command-line interface for the Stock Trading Platform.
 */
public class TradingPlatform {
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BOLD = "\u001B[1m";

    private final MarketService marketService;
    private final StorageService storageService;
    private final User user;
    private final Scanner scanner;
    private Map<String, Double> lastPriceChanges;

    public TradingPlatform() {
        this.marketService = new MarketService();
        this.storageService = new StorageService();
        this.scanner = new Scanner(System.in);
        // Default user; will be updated if loaded from disk
        this.user = new User("Sachin Santosh Sharma", 10000.0);
        
        // Load existing saved state
        this.storageService.loadState(user, marketService.getStocks());
        // Initial price simulation so the market starts active
        this.lastPriceChanges = marketService.simulatePriceFluctuations();
    }

    public static void main(String[] args) {
        TradingPlatform platform = new TradingPlatform();
        platform.run();
    }

    /**
     * Starts the main menu loop.
     */
    public void run() {
        boolean exit = false;
        System.out.println(BOLD + CYAN + "==================================================" + RESET);
        System.out.println(BOLD + CYAN + "       WELCOME TO THE STOCK TRADING PLATFORM      " + RESET);
        System.out.println(BOLD + CYAN + "==================================================" + RESET);
        System.out.println("Developer: " + BOLD + "Sachin Santosh Sharma" + RESET);
        System.out.println("LinkedIn:  " + CYAN + "https://www.linkedin.com/in/sachin-santosh-sharma-b93345404/" + RESET);
        System.out.println("--------------------------------------------------");

        while (!exit) {
            printMainMenu();
            int choice = readIntegerInput("Choose an option (1-7): ", 1, 7);
            
            // Periodically fluctuate prices slightly as time passes between actions
            if (choice >= 1 && choice <= 6) {
                lastPriceChanges = marketService.simulatePriceFluctuations();
            }

            switch (choice) {
                case 1:
                    viewMarketData();
                    break;
                case 2:
                    buyStock();
                    break;
                case 3:
                    sellStock();
                    break;
                case 4:
                    viewPortfolio();
                    break;
                case 5:
                    viewTransactionHistory();
                    break;
                case 6:
                    viewPortfolioPerformance();
                    break;
                case 7:
                    exit = true;
                    exitAndSave();
                    break;
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println(BOLD + "--- MAIN MENU ---" + RESET);
        System.out.println("1. View Market Data");
        System.out.println("2. Buy Stock");
        System.out.println("3. Sell Stock");
        System.out.println("4. View Portfolio");
        System.out.println("5. View Transaction History");
        System.out.println("6. View Portfolio Performance");
        System.out.println("7. Exit");
        System.out.println("-----------------");
    }

    /**
     * 1. View Market Data
     */
    private void viewMarketData() {
        System.out.println();
        System.out.println(BOLD + CYAN + "============================================================" + RESET);
        System.out.println(BOLD + CYAN + "                       MARKET DATA                          " + RESET);
        System.out.println(BOLD + CYAN + "============================================================" + RESET);
        System.out.printf(BOLD + "%-6s | %-20s | %-10s | %-10s%n" + RESET, "Symbol", "Company Name", "Price", "Change %");
        System.out.println("------------------------------------------------------------");

        for (Stock stock : marketService.getStocks().values()) {
            double changePercent = lastPriceChanges.getOrDefault(stock.getSymbol(), 0.0) * 100.0;
            String changeSign = changePercent >= 0 ? "+" : "";
            String arrowSymbol = changePercent >= 0 ? "▲" : "▼";
            String color = changePercent >= 0 ? GREEN : RED;

            System.out.printf("%-6s | %-20s | $%9.2f | %s%s%s%s (%.2f%%)%s%n",
                    stock.getSymbol(),
                    stock.getName(),
                    stock.getCurrentPrice(),
                    color, BOLD, arrowSymbol, changeSign, changePercent, RESET);
        }
        System.out.println(BOLD + CYAN + "============================================================" + RESET);
    }

    /**
     * 2. Buy Stock
     */
    private void buyStock() {
        System.out.println();
        System.out.println(BOLD + GREEN + "--- BUY STOCK ORDER ---" + RESET);
        System.out.printf("Available Balance: " + BOLD + "$%.2f%n" + RESET, user.getBalance());
        System.out.print("Enter Stock Symbol: ");
        String symbol = scanner.nextLine().toUpperCase().trim();

        if (!marketService.isStockAvailable(symbol)) {
            System.out.println(RED + "Error: Stock symbol '" + symbol + "' not found in the market." + RESET);
            return;
        }

        Stock stock = marketService.getStock(symbol);
        System.out.printf("Current Price for %s (%s): $%.2f%n", stock.getName(), stock.getSymbol(), stock.getCurrentPrice());
        
        int quantity = readIntegerInput("Enter Quantity to Buy: ", 1, Integer.MAX_VALUE);
        double totalCost = quantity * stock.getCurrentPrice();

        System.out.printf("Estimated Total Cost: $%.2f%n", totalCost);
        System.out.print("Confirm purchase? (Y/N): ");
        String confirm = scanner.nextLine().toUpperCase().trim();

        if (confirm.equals("Y") || confirm.equals("YES")) {
            try {
                user.buyStock(stock, quantity);
                storageService.saveState(user, marketService.getStocks());
                System.out.println(GREEN + BOLD + "SUCCESS: Purchased " + quantity + " shares of " + symbol + "!" + RESET);
                System.out.printf("New Balance: $%.2f%n", user.getBalance());
            } catch (IllegalArgumentException e) {
                System.out.println(RED + "TRANSACTION FAILED: " + e.getMessage() + RESET);
            }
        } else {
            System.out.println(YELLOW + "Transaction canceled." + RESET);
        }
    }

    /**
     * 3. Sell Stock
     */
    private void sellStock() {
        System.out.println();
        System.out.println(BOLD + RED + "--- SELL STOCK ORDER ---" + RESET);
        System.out.print("Enter Stock Symbol: ");
        String symbol = scanner.nextLine().toUpperCase().trim();

        int ownedShares = user.getPortfolio().getQuantity(symbol);
        if (ownedShares <= 0) {
            System.out.println(RED + "Error: You do not own any shares of " + symbol + "." + RESET);
            return;
        }

        Stock stock = marketService.getStock(symbol);
        if (stock == null) {
            System.out.println(RED + "Error: Stock no longer available in the market." + RESET);
            return;
        }

        System.out.printf("You own %d shares of %s.%n", ownedShares, symbol);
        System.out.printf("Current Price: $%.2f per share.%n", stock.getCurrentPrice());

        int quantity = readIntegerInput("Enter Quantity to Sell: ", 1, ownedShares);
        double totalProceeds = quantity * stock.getCurrentPrice();

        System.out.printf("Estimated Total Proceeds: $%.2f%n", totalProceeds);
        System.out.print("Confirm sale? (Y/N): ");
        String confirm = scanner.nextLine().toUpperCase().trim();

        if (confirm.equals("Y") || confirm.equals("YES")) {
            try {
                user.sellStock(stock, quantity);
                storageService.saveState(user, marketService.getStocks());
                System.out.println(GREEN + BOLD + "SUCCESS: Sold " + quantity + " shares of " + symbol + "!" + RESET);
                System.out.printf("New Balance: $%.2f%n", user.getBalance());
            } catch (IllegalArgumentException e) {
                System.out.println(RED + "TRANSACTION FAILED: " + e.getMessage() + RESET);
            }
        } else {
            System.out.println(YELLOW + "Transaction canceled." + RESET);
        }
    }

    /**
     * 4. View Portfolio
     */
    private void viewPortfolio() {
        System.out.println();
        System.out.println(BOLD + CYAN + "==========================================================================================" + RESET);
        System.out.println(BOLD + CYAN + "                                     YOUR PORTFOLIO                                       " + RESET);
        System.out.println(BOLD + CYAN + "==========================================================================================" + RESET);
        System.out.printf("Trader: " + BOLD + "%s" + RESET + "  |  Cash Balance: " + BOLD + "$%.2f%n" + RESET, user.getUsername(), user.getBalance());
        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf(BOLD + "%-6s | %5s | %-11s | %-13s | %-11s | %-13s | %-15s%n" + RESET,
                "Symbol", "Shares", "Avg Cost", "Current Price", "Total Cost", "Current Value", "Profit/Loss");
        System.out.println("------------------------------------------------------------------------------------------");

        Map<String, Integer> holdings = user.getPortfolio().getHoldings();
        double totalStockValue = 0.0;
        double totalStockCost = 0.0;

        if (holdings.isEmpty()) {
            System.out.println("                    --- No stocks owned currently ---                     ");
        } else {
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                String symbol = entry.getKey();
                int shares = entry.getValue();
                double avgCost = user.getPortfolio().getCostBasis(symbol);
                Stock stock = marketService.getStock(symbol);
                double currentPrice = stock != null ? stock.getCurrentPrice() : 0.0;

                double cost = shares * avgCost;
                double value = shares * currentPrice;
                double profitLoss = value - cost;
                double profitLossPercent = cost > 0 ? (profitLoss / cost) * 100.0 : 0.0;

                totalStockCost += cost;
                totalStockValue += value;

                String plSign = profitLoss >= 0 ? "+" : "";
                String plColor = profitLoss >= 0 ? GREEN : RED;
                String plArrow = profitLoss >= 0 ? "▲" : "▼";

                System.out.printf("%-6s | %6d | $%9.2f | $%12.2f | $%9.2f | $%12.2f | %s%s$%s%.2f (%s %.2f%%)%s%n",
                        symbol, shares, avgCost, currentPrice, cost, value,
                        plColor, BOLD, plSign, profitLoss, plArrow, profitLossPercent, RESET);
            }
        }

        double totalPortfolioValue = user.getBalance() + totalStockValue;
        double totalProfitLoss = totalStockValue - totalStockCost;
        double totalPlPercent = totalStockCost > 0 ? (totalProfitLoss / totalStockCost) * 100.0 : 0.0;

        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("Total Asset Valuation: " + BOLD + "$%.2f" + RESET + "  (Cash: $%.2f | Stocks: $%.2f)%n",
                totalPortfolioValue, user.getBalance(), totalStockValue);

        if (totalStockCost > 0) {
            String plSign = totalProfitLoss >= 0 ? "+" : "";
            String plColor = totalProfitLoss >= 0 ? GREEN : RED;
            String plArrow = totalProfitLoss >= 0 ? "▲" : "▼";
            System.out.printf("Unrealized Stock Profit/Loss: %s%s$%s%.2f (%s %.2f%%)%n" + RESET,
                    plColor, BOLD, plSign, totalProfitLoss, plArrow, totalPlPercent);
        } else {
            System.out.println("Unrealized Stock Profit/Loss: $0.00 (0.00%)");
        }
        System.out.println(BOLD + CYAN + "==========================================================================================" + RESET);
    }

    /**
     * 5. View Transaction History
     */
    private void viewTransactionHistory() {
        System.out.println();
        System.out.println(BOLD + CYAN + "=====================================================================================" + RESET);
        System.out.println(BOLD + CYAN + "                                 TRANSACTION HISTORY                                 " + RESET);
        System.out.println(BOLD + CYAN + "=====================================================================================" + RESET);
        System.out.printf(BOLD + "%-12s | %-19s | %-4s | %-6s | %-6s | %-9s | %-10s%n" + RESET,
                "Txn ID", "Timestamp", "Type", "Symbol", "Qty", "Price", "Total Value");
        System.out.println("-------------------------------------------------------------------------------------");

        List<Transaction> transactions = user.getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("                     --- No transactions recorded yet ---                            ");
        } else {
            for (Transaction txn : transactions) {
                String typeColor = txn.getType().equals("BUY") ? GREEN : RED;
                System.out.printf("%-12s | %-19s | %s%s%-4s%s | %-6s | %6d | $%8.2f | $%10.2f%n",
                        txn.getId(), txn.getTimestamp(), typeColor, BOLD, txn.getType(), RESET,
                        txn.getSymbol(), txn.getQuantity(), txn.getPricePerShare(), txn.getTotalAmount());
            }
        }
        System.out.println(BOLD + CYAN + "=====================================================================================" + RESET);
    }

    /**
     * 6. View Portfolio Performance
     */
    private void viewPortfolioPerformance() {
        System.out.println();
        System.out.println(BOLD + CYAN + "============================================================" + RESET);
        System.out.println(BOLD + CYAN + "                    PORTFOLIO PERFORMANCE                   " + RESET);
        System.out.println(BOLD + CYAN + "============================================================" + RESET);

        double cash = user.getBalance();
        double stockValue = 0.0;
        double stockCost = 0.0;

        for (Map.Entry<String, Integer> entry : user.getPortfolio().getHoldings().entrySet()) {
            String symbol = entry.getKey();
            int shares = entry.getValue();
            double costBasis = user.getPortfolio().getCostBasis(symbol);
            Stock stock = marketService.getStock(symbol);
            double currentPrice = stock != null ? stock.getCurrentPrice() : 0.0;
            stockValue += shares * currentPrice;
            stockCost += shares * costBasis;
        }

        double totalValue = cash + stockValue;
        double profitLoss = stockValue - stockCost;
        double roi = stockCost > 0 ? (profitLoss / stockCost) * 100.0 : 0.0;

        System.out.printf("Initial Deposited Assets Value: $10,000.00%n");
        System.out.printf("Current Portfolio Valuation:   $%.2f%n", totalValue);
        
        double netGainLoss = totalValue - 10000.0;
        double netRoi = (netGainLoss / 10000.0) * 100.0;
        String netColor = netGainLoss >= 0 ? GREEN : RED;
        String netSign = netGainLoss >= 0 ? "+" : "";
        String netArrow = netGainLoss >= 0 ? "▲" : "▼";

        System.out.printf("Net Platform Performance:      %s%s$%s%.2f (%s %.2f%%)%s%n",
                netColor, BOLD, netSign, netGainLoss, netArrow, netRoi, RESET);
        
        System.out.println("------------------------------------------------------------");
        System.out.println(BOLD + "Asset Allocation Breakdown:" + RESET);
        
        // Render simple progress-bar style chart
        if (totalValue > 0) {
            printAllocationBar("Cash Cash", cash, totalValue, YELLOW);
            for (Map.Entry<String, Integer> entry : user.getPortfolio().getHoldings().entrySet()) {
                String symbol = entry.getKey();
                int shares = entry.getValue();
                Stock stock = marketService.getStock(symbol);
                double currentPrice = stock != null ? stock.getCurrentPrice() : 0.0;
                double val = shares * currentPrice;
                printAllocationBar(symbol, val, totalValue, CYAN);
            }
        }
        System.out.println(BOLD + CYAN + "============================================================" + RESET);
    }

    private void printAllocationBar(String label, double value, double total, String color) {
        double percentage = (value / total) * 100.0;
        int barWidth = 30;
        int filledWidth = (int) Math.round((percentage / 100.0) * barWidth);

        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < barWidth; i++) {
            if (i < filledWidth) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        System.out.printf("%-8s: %s[%s]%s %6.1f%% ($%.2f)%n",
                label, color, bar.toString(), RESET, percentage, value);
    }

    /**
     * 7. Exit and Save
     */
    private void exitAndSave() {
        System.out.println();
        System.out.println("Saving portfolio and transaction data...");
        storageService.saveState(user, marketService.getStocks());
        System.out.println(GREEN + BOLD + "Data saved successfully. Exiting Stock Trading Platform. Goodbye!" + RESET);
        System.out.println(BOLD + CYAN + "==================================================" + RESET);
    }

    /**
     * Helper to read valid integers between min and max boundaries.
     */
    private int readIntegerInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.printf(RED + "Invalid range! Please enter an integer between %d and %d.%n" + RESET, min, max);
            } catch (NumberFormatException e) {
                System.out.println(RED + "Invalid input! Please enter a valid integer." + RESET);
            }
        }
    }
}
