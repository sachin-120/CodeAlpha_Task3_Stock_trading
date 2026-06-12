package platform.model;

/**
 * Represents a Stock in the trading platform.
 * Encapsulates stock properties such as symbol, name, and current price.
 */
public class Stock {
    private final String symbol;
    private final String name;
    private double currentPrice;

    /**
     * Constructs a new Stock.
     *
     * @param symbol       The stock ticker symbol (e.g., AAPL).
     * @param name         The full name of the company (e.g., Apple Inc.).
     * @param initialPrice The starting market price of the stock.
     */
    public Stock(String symbol, String name, double initialPrice) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("Symbol cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Company name cannot be empty.");
        }
        if (initialPrice < 0.01) {
            throw new IllegalArgumentException("Initial price must be at least 0.01.");
        }
        this.symbol = symbol.toUpperCase().trim();
        this.name = name.trim();
        this.currentPrice = initialPrice;
    }

    // Getters and Setters

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    /**
     * Updates the stock price based on a percentage change.
     *
     * @param percentageChange The percentage change (e.g., 0.05 for +5%, -0.03 for -3%).
     */
    public void updatePrice(double percentageChange) {
        double newPrice = this.currentPrice * (1.0 + percentageChange);
        // Ensure stock price never drops below $0.01
        if (newPrice < 0.01) {
            newPrice = 0.01;
        }
        // Round to 2 decimal places for financial accuracy
        this.currentPrice = Math.round(newPrice * 100.0) / 100.0;
    }

    /**
     * Direct setter for price (useful when loading state from persistence).
     *
     * @param price The new price of the stock.
     */
    public void setCurrentPrice(double price) {
        if (price < 0.01) {
            this.currentPrice = 0.01;
        } else {
            this.currentPrice = Math.round(price * 100.0) / 100.0;
        }
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-20s | $%7.2f", symbol, name, currentPrice);
    }
}
