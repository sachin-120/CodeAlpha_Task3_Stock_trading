package platform.service;

import platform.model.Stock;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Handles market stock operations, listing, and price fluctuation simulations.
 */
public class MarketService {
    private final Map<String, Stock> stocks;
    private final Random random;

    public MarketService() {
        this.stocks = new LinkedHashMap<>(); // Use LinkedHashMap to preserve insertion order
        this.random = new Random();
        initializeDefaultMarket();
    }

    /**
     * Initializes default stocks in the market if no files are found.
     */
    private void initializeDefaultMarket() {
        addStock(new Stock("AAPL", "Apple Inc.", 175.50));
        addStock(new Stock("MSFT", "Microsoft Corp.", 325.20));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 135.80));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 128.40));
        addStock(new Stock("TSLA", "Tesla Inc.", 245.60));
        addStock(new Stock("NVDA", "NVIDIA Corp.", 410.80));
        addStock(new Stock("NFLX", "Netflix Inc.", 420.30));
        addStock(new Stock("META", "Meta Platforms Inc.", 295.10));
    }

    /**
     * Adds a stock to the market list.
     *
     * @param stock The stock to add.
     */
    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    /**
     * Simulates stock price fluctuations.
     * Generates a random percentage change between -5% and +5% for each stock.
     *
     * @return A map of stock symbols to their applied percentage changes.
     */
    public Map<String, Double> simulatePriceFluctuations() {
        Map<String, Double> changes = new HashMap<>();
        for (Stock stock : stocks.values()) {
            // Random change between -5.0% and +5.0%
            double percentChange = (random.nextDouble() * 10.0 - 5.0) / 100.0;
            stock.updatePrice(percentChange);
            changes.put(stock.getSymbol(), percentChange);
        }
        return changes;
    }

    // Getters

    public Map<String, Stock> getStocks() {
        return stocks;
    }

    public Stock getStock(String symbol) {
        if (symbol == null) return null;
        return stocks.get(symbol.toUpperCase().trim());
    }

    public boolean isStockAvailable(String symbol) {
        if (symbol == null) return false;
        return stocks.containsKey(symbol.toUpperCase().trim());
    }
}
