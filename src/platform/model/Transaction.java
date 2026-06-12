package platform.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Represents a buy or sell transaction in the system.
 */
public class Transaction {
    private final String id;
    private final String timestamp;
    private final String type; // BUY or SELL
    private final String symbol;
    private final int quantity;
    private final double pricePerShare;
    private final double totalAmount;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Constructs a new transaction. Generates a unique ID and current timestamp.
     *
     * @param type          The transaction type ("BUY" or "SELL").
     * @param symbol        The stock symbol.
     * @param quantity      The number of shares traded.
     * @param pricePerShare The price per share.
     */
    public Transaction(String type, String symbol, int quantity, double pricePerShare) {
        this.id = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.timestamp = LocalDateTime.now().format(FORMATTER);
        this.type = type.toUpperCase().trim();
        this.symbol = symbol.toUpperCase().trim();
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = Math.round((quantity * pricePerShare) * 100.0) / 100.0;
    }

    /**
     * Reconstructs an existing transaction (useful for loading from storage).
     */
    public Transaction(String id, String timestamp, String type, String symbol, int quantity, double pricePerShare, double totalAmount) {
        this.id = id;
        this.timestamp = timestamp;
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = totalAmount;
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPricePerShare() {
        return pricePerShare;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    @Override
    public String toString() {
        return String.format("%-12s | %-19s | %-4s | %-6s | %4d | $%8.2f | $%10.2f",
                id, timestamp, type, symbol, quantity, pricePerShare, totalAmount);
    }
}
