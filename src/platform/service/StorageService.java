package platform.service;

import platform.model.Portfolio;
import platform.model.Stock;
import platform.model.Transaction;
import platform.model.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

/**
 * Handles persistence of user profile, portfolio, transactions, and stock prices.
 */
public class StorageService {
    private static final String DATA_DIR = "data";
    private static final String USER_FILE = DATA_DIR + File.separator + "user.txt";
    private static final String PORTFOLIO_FILE = DATA_DIR + File.separator + "portfolio.txt";
    private static final String TRANSACTIONS_FILE = DATA_DIR + File.separator + "transactions.txt";
    private static final String STOCKS_FILE = DATA_DIR + File.separator + "stocks.txt";

    public StorageService() {
        ensureDataDirectoryExists();
    }

    /**
     * Creates the data directory if it does not exist.
     */
    private void ensureDataDirectoryExists() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Warning: Could not create data directory: " + e.getMessage());
        }
    }

    /**
     * Saves the entire state of the platform to text files.
     *
     * @param user   The active user.
     * @param market The active market stocks.
     */
    public void saveState(User user, Map<String, Stock> market) {
        ensureDataDirectoryExists();
        saveUser(user);
        savePortfolio(user.getPortfolio());
        saveTransactions(user);
        saveStocks(market);
    }

    /**
     * Loads the state from files. If files are missing, default settings are preserved.
     *
     * @param user   The active user to load data into.
     * @param market The active market stocks to load data into.
     */
    public void loadState(User user, Map<String, Stock> market) {
        loadStocks(market);
        loadUser(user);
        loadPortfolio(user.getPortfolio());
        loadTransactions(user);
    }

    // --- Save Helpers ---

    private void saveUser(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USER_FILE))) {
            writer.write("username=" + user.getUsername());
            writer.newLine();
            writer.write("balance=" + user.getBalance());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error saving user profile: " + e.getMessage());
        }
    }

    private void savePortfolio(Portfolio portfolio) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PORTFOLIO_FILE))) {
            writer.write("symbol,quantity,averageCostBasis");
            writer.newLine();
            for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
                String symbol = entry.getKey();
                int quantity = entry.getValue();
                double costBasis = portfolio.getCostBasis(symbol);
                writer.write(String.format("%s,%d,%.4f", symbol, quantity, costBasis));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving portfolio holdings: " + e.getMessage());
        }
    }

    private void saveTransactions(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE))) {
            writer.write("id,timestamp,type,symbol,quantity,pricePerShare,totalAmount");
            writer.newLine();
            for (Transaction txn : user.getTransactions()) {
                writer.write(String.format("%s,%s,%s,%s,%d,%.2f,%.2f",
                        txn.getId(), txn.getTimestamp(), txn.getType(),
                        txn.getSymbol(), txn.getQuantity(), txn.getPricePerShare(), txn.getTotalAmount()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving transaction history: " + e.getMessage());
        }
    }

    private void saveStocks(Map<String, Stock> market) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STOCKS_FILE))) {
            writer.write("symbol,name,currentPrice");
            writer.newLine();
            for (Stock stock : market.values()) {
                writer.write(String.format("%s,%s,%.2f",
                        stock.getSymbol(), stock.getName(), stock.getCurrentPrice()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving stock prices: " + e.getMessage());
        }
    }

    // --- Load Helpers ---

    private void loadUser(User user) {
        File file = new File(USER_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    String key = parts[0].trim();
                    String val = parts[1].trim();
                    if (key.equalsIgnoreCase("balance")) {
                        user.setBalance(Double.parseDouble(val));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading user profile: " + e.getMessage() + ". Using defaults.");
        }
    }

    private void loadPortfolio(Portfolio portfolio) {
        File file = new File(PORTFOLIO_FILE);
        if (!file.exists()) return;

        // Clear default just in case
        portfolio.getHoldings().clear();
        portfolio.getAverageCostBasis().clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String symbol = parts[0].trim().toUpperCase();
                    int quantity = Integer.parseInt(parts[1].trim());
                    double costBasis = Double.parseDouble(parts[2].trim());
                    portfolio.addHoldingDirectly(symbol, quantity, costBasis);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading portfolio: " + e.getMessage() + ". Using defaults.");
        }
    }

    private void loadTransactions(User user) {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) return;

        user.getTransactions().clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    String id = parts[0].trim();
                    String timestamp = parts[1].trim();
                    String type = parts[2].trim();
                    String symbol = parts[3].trim().toUpperCase();
                    int quantity = Integer.parseInt(parts[4].trim());
                    double price = Double.parseDouble(parts[5].trim());
                    double total = Double.parseDouble(parts[6].trim());

                    Transaction txn = new Transaction(id, timestamp, type, symbol, quantity, price, total);
                    user.addTransactionDirectly(txn);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading transaction history: " + e.getMessage());
        }
    }

    private void loadStocks(Map<String, Stock> market) {
        File file = new File(STOCKS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // Skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String symbol = parts[0].trim().toUpperCase();
                    String name = parts[1].trim();
                    double price = Double.parseDouble(parts[2].trim());

                    Stock stock = market.get(symbol);
                    if (stock != null) {
                        stock.setCurrentPrice(price);
                    } else {
                        market.put(symbol, new Stock(symbol, name, price));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading stock prices: " + e.getMessage() + ". Using defaults.");
        }
    }
}
