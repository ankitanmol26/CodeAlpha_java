import java.io.*;
import java.util.*;

// Represents a single Stock
class Stock {
    private String symbol;
    private String name;
    private double currentPrice;

    public Stock(String symbol, String name, double currentPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getCurrentPrice() { return currentPrice; }

    // Simulate price fluctuation
    public void updatePrice() {
        double changePercent = (Math.random() * 10 - 5) / 100; // -5% to +5%
        this.currentPrice += this.currentPrice * changePercent;
    }
}

// Represents a trade transaction
class Transaction {
    private String type; // BUY or SELL
    private String symbol;
    private int quantity;
    private double price;
    private long timestamp;

    public Transaction(String type, String symbol, int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %d shares of %s at $%.2f",
            new java.util.Date(timestamp), type, quantity, symbol, price);
    }
}

// Represents the User's Portfolio and Account
class User {
    private double balance;
    private Map<String, Integer> holdings;
    private List<Transaction> history;

    public User(double initialBalance) {
        this.balance = initialBalance;
        this.holdings = new HashMap<>();
        this.history = new ArrayList<>();
    }

    public double getBalance() { return balance; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public List<Transaction> getHistory() { return history; }

    public void buyStock(Stock stock, int quantity) {
        double totalCost = stock.getCurrentPrice() * quantity;
        if (balance >= totalCost) {
            balance -= totalCost;
            holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
            history.add(new Transaction("BUY", stock.getSymbol(), quantity, stock.getCurrentPrice()));
            System.out.println("Bought " + quantity + " shares of " + stock.getSymbol());
        } else {
            System.out.println("Insufficient funds!");
        }
    }

    public void sellStock(Stock stock, int quantity) {
        int owned = holdings.getOrDefault(stock.getSymbol(), 0);
        if (owned >= quantity) {
            double totalGain = stock.getCurrentPrice() * quantity;
            balance += totalGain;
            holdings.put(stock.getSymbol(), owned - quantity);
            history.add(new Transaction("SELL", stock.getSymbol(), quantity, stock.getCurrentPrice()));
            System.out.println("Sold " + quantity + " shares of " + stock.getSymbol());
        } else {
            System.out.println("Not enough shares to sell!");
        }
    }

    public double getPortfolioValue(Map<String, Stock> market) {
        double value = balance;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            value += entry.getValue() * market.get(entry.getKey()).getCurrentPrice();
        }
        return value;
    }
}

public class StockTradingPlatform {
    private static Map<String, Stock> market = new HashMap<>();
    private static User user;
    private static final String DATA_FILE = "trading_data.txt";

    public static void main(String[] args) {
        initializeMarket();
        loadData();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- STOCK TRADING PLATFORM ---");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio & History");
            System.out.println("5. Save & Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.hasNextInt() ? scanner.nextInt() : 0;
            scanner.nextLine(); // clear buffer

            switch (choice) {
                case 1:
                    System.out.println("\nMarket Data (Prices fluctuate on every view):");
                    for (Stock s : market.values()) {
                        s.updatePrice();
                        System.out.printf("%-5s %-15s: $%.2f%n", s.getSymbol(), s.getName(), s.getCurrentPrice());
                    }
                    break;
                case 2:
                    System.out.print("Enter Symbol: ");
                    String buySym = scanner.nextLine().toUpperCase();
                    if (market.containsKey(buySym)) {
                        System.out.print("Enter Quantity: ");
                        int qty = scanner.nextInt();
                        user.buyStock(market.get(buySym), qty);
                    } else {
                        System.out.println("Stock not found.");
                    }
                    break;
                case 3:
                    System.out.print("Enter Symbol: ");
                    String sellSym = scanner.nextLine().toUpperCase();
                    if (market.containsKey(sellSym)) {
                        System.out.print("Enter Quantity: ");
                        int qty = scanner.nextInt();
                        user.sellStock(market.get(sellSym), qty);
                    } else {
                        System.out.println("Stock not found.");
                    }
                    break;
                case 4:
                    System.out.println("\n--- PORTFOLIO SUMMARY ---");
                    System.out.printf("Cash Balance: $%.2f%n", user.getBalance());
                    System.out.println("Holdings:");
                    user.getHoldings().forEach((sym, qty) -> {
                        if (qty > 0) System.out.println(sym + ": " + qty + " shares");
                    });
                    System.out.printf("Total Portfolio Value: $%.2f%n", user.getPortfolioValue(market));
                    System.out.println("\nRecent Transactions:");
                    user.getHistory().forEach(System.out::println);
                    break;
                case 5:
                    saveData();
                    System.out.println("Data saved. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void initializeMarket() {
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.50));
        market.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 140.20));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 210.80));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 145.30));
        market.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 330.10));
    }

    private static void saveData() {
        try (PrintWriter out = new PrintWriter(new FileWriter(DATA_FILE))) {
            out.println(user.getBalance());
            for (Map.Entry<String, Integer> entry : user.getHoldings().entrySet()) {
                out.println(entry.getKey() + "," + entry.getValue());
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            user = new User(10000.0); // Default $10k
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            double balance = Double.parseDouble(reader.readLine());
            user = new User(balance);
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                user.getHoldings().put(parts[0], Integer.parseInt(parts[1]));
            }
        } catch (Exception e) {
            System.out.println("Error loading data. Starting fresh.");
            user = new User(10000.0);
        }
    }
}
