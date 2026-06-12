package platform.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the user/trader in the platform.
 * Contains username, balance, portfolio, and transaction logs.
 */
public class User {
    private final String username;
    private double balance;
    private final Portfolio portfolio;
    private final List<Transaction> transactions;

    /**
     * Constructs a new User with a default starting balance.
     *
     * @param username       The trader's name.
     * @param initialBalance The starting cash balance.
     */
    public User(String username, double initialBalance) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.username = username.trim();
        this.balance = Math.round(initialBalance * 100.0) / 100.0;
        this.portfolio = new Portfolio();
        this.transactions = new ArrayList<>();
    }

    /**
     * Executes a buy operation for the user.
     * Checks if the user has sufficient cash balance before executing.
     *
     * @param stock    The stock to buy.
     * @param quantity The number of shares to purchase.
     * @throws IllegalArgumentException if quantity is invalid or funds are insufficient.
     */
    public void buyStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        double stockPrice = stock.getCurrentPrice();
        double totalCost = quantity * stockPrice;

        if (totalCost > balance) {
            throw new IllegalArgumentException(String.format(
                "Insufficient funds! Required: $%.2f | Available: $%.2f", totalCost, balance
            ));
        }

        // Deduct balance
        balance = Math.round((balance - totalCost) * 100.0) / 100.0;

        // Update portfolio holdings
        portfolio.buyStock(stock.getSymbol(), quantity, stockPrice);

        // Record transaction
        Transaction txn = new Transaction("BUY", stock.getSymbol(), quantity, stockPrice);
        transactions.add(txn);
    }

    /**
     * Executes a sell operation for the user.
     * Checks if the user owns enough shares before executing.
     *
     * @param stock    The stock to sell.
     * @param quantity The number of shares to sell.
     * @throws IllegalArgumentException if quantity is invalid or shares owned are insufficient.
     */
    public void sellStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        String symbol = stock.getSymbol();
        int ownedShares = portfolio.getQuantity(symbol);

        if (quantity > ownedShares) {
            throw new IllegalArgumentException(String.format(
                "Insufficient shares! You own %d shares of %s but attempted to sell %d.",
                ownedShares, symbol, quantity
            ));
        }

        double stockPrice = stock.getCurrentPrice();
        double totalRevenue = quantity * stockPrice;

        // Update portfolio holdings
        portfolio.sellStock(symbol, quantity);

        // Add proceeds to balance
        balance = Math.round((balance + totalRevenue) * 100.0) / 100.0;

        // Record transaction
        Transaction txn = new Transaction("SELL", symbol, quantity, stockPrice);
        transactions.add(txn);
    }

    /**
     * Deposits money into the user's account balance.
     *
     * @param amount The cash amount to deposit.
     */
    public void depositFunds(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        balance = Math.round((balance + amount) * 100.0) / 100.0;
    }

    // Getters and Setters (with proper encapsulation)

    public String getUsername() {
        return username;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.balance = Math.round(balance * 100.0) / 100.0;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    /**
     * Helper to add a loaded transaction to history.
     */
    public void addTransactionDirectly(Transaction txn) {
        transactions.add(txn);
    }
}
