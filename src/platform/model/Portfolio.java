package platform.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages the user's stock holdings and cost basis calculations.
 */
public class Portfolio {
    // Maps stock symbol -> quantity owned
    private final Map<String, Integer> holdings;
    // Maps stock symbol -> average purchase price (cost basis)
    private final Map<String, Double> averageCostBasis;

    public Portfolio() {
        this.holdings = new HashMap<>();
        this.averageCostBasis = new HashMap<>();
    }

    /**
     * Updates holdings when a stock is purchased.
     * Recalculates the weighted average cost basis.
     *
     * @param symbol   The stock symbol.
     * @param quantity The number of shares purchased.
     * @param price    The purchase price per share.
     */
    public void buyStock(String symbol, int quantity, double price) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (price <= 0.0) {
            throw new IllegalArgumentException("Price must be positive.");
        }

        symbol = symbol.toUpperCase();
        int currentQty = holdings.getOrDefault(symbol, 0);
        double currentBasis = averageCostBasis.getOrDefault(symbol, 0.0);

        int newQty = currentQty + quantity;
        double newBasis = ((currentQty * currentBasis) + (quantity * price)) / newQty;

        holdings.put(symbol, newQty);
        // Round cost basis to 4 decimal places for precision during calculations
        averageCostBasis.put(symbol, Math.round(newBasis * 10000.0) / 10000.0);
    }

    /**
     * Updates holdings when a stock is sold.
     * Note: Selling does not change the average purchase price (cost basis) for remaining shares.
     *
     * @param symbol   The stock symbol.
     * @param quantity The number of shares sold.
     */
    public void sellStock(String symbol, int quantity) {
        symbol = symbol.toUpperCase();
        if (!holdings.containsKey(symbol)) {
            throw new IllegalArgumentException("You do not own any shares of " + symbol);
        }

        int currentQty = holdings.get(symbol);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (quantity > currentQty) {
            throw new IllegalArgumentException("Insufficient shares. You only own " + currentQty + " shares of " + symbol);
        }

        int newQty = currentQty - quantity;
        if (newQty == 0) {
            holdings.remove(symbol);
            averageCostBasis.remove(symbol);
        } else {
            holdings.put(symbol, newQty);
        }
    }

    /**
     * Calculates the total value of the portfolio based on current stock market prices.
     *
     * @param marketStocks The map of currently available stocks in the market.
     * @return The total current valuation of the holdings.
     */
    public double getTotalValue(Map<String, Stock> marketStocks) {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            Stock stock = marketStocks.get(symbol);
            if (stock != null) {
                total += qty * stock.getCurrentPrice();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Calculates the total purchase cost (cost basis) of the currently held stocks.
     *
     * @return The total cost basis of the holdings.
     */
    public double getTotalCostBasis() {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            double basis = averageCostBasis.getOrDefault(symbol, 0.0);
            total += qty * basis;
        }
        return Math.round(total * 100.0) / 100.0;
    }

    // Getters

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public Map<String, Double> getAverageCostBasis() {
        return averageCostBasis;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol.toUpperCase(), 0);
    }

    public double getCostBasis(String symbol) {
        return averageCostBasis.getOrDefault(symbol.toUpperCase(), 0.0);
    }

    /**
     * Helper to manually load holdings (used in file storage load).
     */
    public void addHoldingDirectly(String symbol, int quantity, double costBasis) {
        holdings.put(symbol.toUpperCase(), quantity);
        averageCostBasis.put(symbol.toUpperCase(), costBasis);
    }
}
