import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

// 1. Core Entities

class User {
    private String id;
    private String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    // CRITICAL for using User as a key in HashMaps
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

class Split {
    private User user;
    private double amount;

    public Split(User user, double amount) {
        this.user = user;
        this.amount = amount;
    }

    public User getUser() { return user; }
    public double getAmount() { return amount; }
}

class Expense {
    private String description;
    private double amount;
    private User paidBy;
    private List<Split> splits;

    public Expense(String description, double amount, User paidBy, List<Split> splits) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.splits = splits;
    }
    
    public double getAmount() { return amount; }
    public List<Split> getSplits() { return splits; }
}

// 2. Data Access & State Management

class BalanceSheet {
    // Thread-safe map for balances
    private final ConcurrentHashMap<User, Double> balances = new ConcurrentHashMap<>();
    
    // Synchronized to prevent race conditions on primitive wrapper updates
    private double totalPaid = 0.0;
    private double totalExpense = 0.0;

    public synchronized void addTotalPaid(double amount) {
        totalPaid += amount;
    }

    public synchronized void addTotalExpense(double amount) {
        totalExpense += amount;
    }

    public void addBalance(User other, double amount) {
        // .merge() is ATOMIC and thread-safe. 
        // It takes the old value and adds the new amount.
        balances.merge(other, amount, Double::sum);
        
        // Handle floating point precision issues
        if (Math.abs(balances.get(other)) < 1e-6) {
            balances.remove(other);
        }
    }

    public void clearBalance() {
        balances.clear();
    }

    public Map<User, Double> getBalances() {
        return balances;
    }
}

class Group {
    private String name;
    private String gid;
    
    // Thread-safe collections to handle concurrent reads/writes
    private final List<User> participants = new CopyOnWriteArrayList<>();
    private final List<Expense> expenses = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<User, BalanceSheet> balanceSheets = new ConcurrentHashMap<>();

    public Group(String name, String gid) {
        this.name = name;
        this.gid = gid;
    }

    // No longer needs to be synchronized because CopyOnWriteArrayList handles it
    public void addUser(User u) {
        participants.add(u);
        balanceSheets.putIfAbsent(u, new BalanceSheet());
    }

    public void addExpense(Expense e) {
        expenses.add(e);
    }

    public List<User> getParticipants() { return participants; }
    public List<Expense> getExpenses() { return expenses; }
    public BalanceSheet getBalanceSheet(User user) { return balanceSheets.get(user); }
    public Map<User, BalanceSheet> getBalanceSheets() { return balanceSheets; }
}

// 3. Strategy Pattern Implementation

interface SplitStrategy {
    List<Split> getSplits(User paidBy, double amount, List<User> participants, Map<User, Double> metadata);
}

class EqualSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> getSplits(User paidBy, double amount, List<User> participants, Map<User, Double> metadata) {
        double totalParticipants = participants.size();
        double perHead = amount / totalParticipants;
        List<Split> res = new ArrayList<>();
        
        for (User user : participants) {
            res.add(new Split(user, perHead));
        }
        return res;
    }
}

class PercentageSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> getSplits(User paidBy, double amount, List<User> participants, Map<User, Double> metadata) {
        List<Split> res = new ArrayList<>();
        
        for (User user : metadata.keySet()) {
            // Assuming metadata holds percentages like 0.20 for 20%
            double exactAmount = metadata.getOrDefault(user, 0.0) * amount;
            res.add(new Split(user, exactAmount));
        }
        return res;
    }
}

// 4. Services

class BalanceSheetService {
    // No 'synchronized' needed on the method level because underlying data structures 
    // (ConcurrentHashMap) and BalanceSheet methods are handling thread-safety locally.
    public void updateSheet(User paidBy, Group group, double amount, List<Split> splits) {
        BalanceSheet paidBySheet = group.getBalanceSheet(paidBy);
        paidBySheet.addTotalPaid(amount);

        for (Split s : splits) {
            User oweBy = s.getUser();
            double oweAmount = s.getAmount();

            BalanceSheet oweBySheet = group.getBalanceSheet(oweBy);
            oweBySheet.addTotalExpense(oweAmount);

            // If the person who owes is not the person who paid
            if (!oweBy.equals(paidBy)) {
                paidBySheet.addBalance(oweBy, oweAmount);       // They owe me money (+)
                oweBySheet.addBalance(paidBy, -oweAmount);      // I owe them money (-)
            }
        }
    }
}

class ExpenseService {
    private final BalanceSheetService balanceSheetService = new BalanceSheetService();

    public void addExpense(User paidBy, String description, double amount, Group group, 
                           List<User> participants, SplitStrategy strategy, Map<User, Double> metadata) {
        
        // Strategy generates the exact splits
        List<Split> splits = strategy.getSplits(paidBy, amount, participants, metadata);
        
        // Create and save expense
        Expense expense = new Expense(description, amount, paidBy, splits);
        group.addExpense(expense);
        
        // Update the ledgers
        balanceSheetService.updateSheet(paidBy, group, amount, splits);
    }
}

class DebtSimplificationService {
    public void simplifyDebts(Group group) {
        List<User> users = group.getParticipants();
        Map<User, BalanceSheet> sheets = group.getBalanceSheets();

        // Step 1: Calculate net balances for each user
        Map<User, Double> netBalances = new HashMap<>();
        for (User user : users) {
            double net = 0.0;
            Map<User, Double> balances = sheets.get(user).getBalances();
            for (double amount : balances.values()) {
                net += amount;
            }
            netBalances.put(user, net);
            sheets.get(user).clearBalance(); 
        }

        // Step 2: Separate creditors (Max-Heap) and debtors (Min-Heap)
        PriorityQueue<User> creditors = new PriorityQueue<>((a, b) -> Double.compare(netBalances.get(b), netBalances.get(a)));
        PriorityQueue<User> debtors = new PriorityQueue<>((a, b) -> Double.compare(netBalances.get(a), netBalances.get(b)));

        for (User user : users) {
            double net = netBalances.get(user);
            if (net > 0) {
                creditors.offer(user);
            } else if (net < 0) {
                debtors.offer(user);
            }
        }

        // Step 3: Greedily match debtors and creditors
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            User creditor = creditors.poll();
            User debtor = debtors.poll();

            double creditAmount = netBalances.get(creditor);
            double debitAmount = netBalances.get(debtor); // This is a negative number

            // Find the minimum transaction to settle one of them
            double settledAmount = Math.min(creditAmount, Math.abs(debitAmount));

            // Rebuild the simplified balance sheet
            sheets.get(creditor).addBalance(debtor, settledAmount);
            sheets.get(debtor).addBalance(creditor, -settledAmount);

            // Update net balances after settlement
            netBalances.put(creditor, creditAmount - settledAmount);
            netBalances.put(debtor, debitAmount + settledAmount); // Adding because debit is negative

            // If still unsettled, push back to heaps. Use 0.01 to avoid float math bugs
            if (netBalances.get(creditor) > 0.01) {
                creditors.offer(creditor);
            }
            if (netBalances.get(debtor) < -0.01) {
                debtors.offer(debtor);
            }
        }
    }
}

// 5. Driver Class
public class ConcurrentDemo {
    public static void main(String[] args) {
        System.out.println("Initializing Splitwise System...");

        User u1 = new User("1", "Alice");
        User u2 = new User("2", "Bob");
        User u3 = new User("3", "Charlie");

        Group group = new Group("Trip", "G1");
        group.addUser(u1);
        group.addUser(u2);
        group.addUser(u3);

        ExpenseService expenseService = new ExpenseService();
        DebtSimplificationService simplificationService = new DebtSimplificationService();

        // Alice pays $300 for all three equally
        expenseService.addExpense(u1, "Dinner", 300.0, group, group.getParticipants(), new EqualSplitStrategy(), null);

        System.out.println("Bob's Balance Sheet (Bob owes Alice 100): " + group.getBalanceSheet(u2).getBalances());
        
        System.out.println("\nSimplifying Debts...");
        simplificationService.simplifyDebts(group);
        System.out.println("System Execution Successful.");
    }
}
