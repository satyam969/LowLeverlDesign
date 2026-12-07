import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

// 1. Enums
enum BookStatus { AVAILABLE, LOANED, LOST, RESERVED }
enum AccountStatus { ACTIVE, CLOSED, CANCELED, BLACKLISTED }

// 2. Account & RBAC
abstract class Account {
    protected String accountId;
    protected String name;
    protected AccountStatus status;

    public Account(String accountId, String name) {
        this.accountId = accountId;
        this.name = name;
        this.status = AccountStatus.ACTIVE;
    }
    public String getAccountId() { return accountId; }
    public AccountStatus getStatus() { return status; }
}

class Librarian extends Account {
    public Librarian(String id, String name) { super(id, name); }
    // Librarian specific methods like blockMember() would go here
}

class Member extends Account {
    private int totalBooksCheckedOut;

    public Member(String id, String name) {
        super(id, name);
        this.totalBooksCheckedOut = 0;
    }
    public int getTotalBooksCheckedOut() { return totalBooksCheckedOut; }
    public void incrementCheckoutCount() { totalBooksCheckedOut++; }
    public void decrementCheckoutCount() { totalBooksCheckedOut--; }
}

// 3. Catalog Entities
class Book {
    private String isbn;
    private String title;
    private String author;

    public Book(String isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }
    public String getTitle() { return title; }
}

// any book can have multiple copies, each with a unique barcode
class BookItem {
    private String barcode;
    private Book book;
    private BookStatus status;

    public BookItem(String barcode, Book book) {
        this.barcode = barcode;
        this.book = book;
        this.status = BookStatus.AVAILABLE;
    }
    public String getBarcode() { return barcode; }
    public BookStatus getStatus() { return status; }
    public void setStatus(BookStatus status) { this.status = status; }
    public Book getBook() { return book; }
}

// 4. Borrowing Transaction
class Borrowing {
    private String transactionId;
    private String memberId;
    private String barcode;
    private LocalDate creationDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public Borrowing(String transactionId, String memberId, String barcode, int loanDays) {
        this.transactionId = transactionId;
        this.memberId = memberId;
        this.barcode = barcode;
        this.creationDate = LocalDate.now();
        this.dueDate = this.creationDate.plusDays(loanDays);
    }

    public void markAsReturned() { this.returnDate = LocalDate.now(); }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String getBarcode() { return barcode; }
}

// 5. Service Managers
class MemberManager {
    private final Map<String, Member> members = new ConcurrentHashMap<>();

    public void addMember(Member m) { members.put(m.getAccountId(), m); }
    public Member getMember(String id) { return members.get(id); }
}

class BookManager {
    private final Map<String, BookItem> bookItems = new ConcurrentHashMap<>();

    public void addBookItem(BookItem item) { bookItems.put(item.getBarcode(), item); }
    public BookItem getBookItem(String barcode) { return bookItems.get(barcode); }
}

class BorrowingManager {
    private static final int MAX_BORROW_LIMIT = 5;
    private static final int MAX_LOAN_DAYS = 14;
    private static final double FINE_PER_DAY = 2.0;

    private final Map<String, Borrowing> activeBorrowings = new ConcurrentHashMap<>();
    private final Map<String, List<Borrowing>> history = new ConcurrentHashMap<>();
    
    // Fine-grained lock to prevent race conditions on checkout limits
    private final ReentrantLock lock = new ReentrantLock();
    // ideally lock should be at bookItem level here if borrowing book one by one
    // if it was List of book item then whole manager should be locked to avoid race conditions
    public boolean borrowBook(Member member, BookItem bookItem) {
        lock.lock();
        try {
            if (member.getTotalBooksCheckedOut() >= MAX_BORROW_LIMIT) {
                System.out.println("Checkout failed: Borrow limit reached.");
                return false;
            }
            if (bookItem.getStatus() != BookStatus.AVAILABLE) {
                System.out.println("Checkout failed: Book is not available.");
                return false;
            }

            // Execute transaction
            bookItem.setStatus(BookStatus.LOANED);
            member.incrementCheckoutCount();
            
            String txId = UUID.randomUUID().toString();
            Borrowing borrowing = new Borrowing(txId, member.getAccountId(), bookItem.getBarcode(), MAX_LOAN_DAYS);
            activeBorrowings.put(bookItem.getBarcode(), borrowing);
            
            System.out.println("Success! " + member.name + " borrowed " + bookItem.getBook().getTitle());
            return true;
        } finally {
            lock.unlock();
        }
    }

    public void returnBook(Member member, BookItem bookItem) {
        lock.lock();
        try {
            Borrowing borrowing = activeBorrowings.remove(bookItem.getBarcode());
            if (borrowing != null) {
                borrowing.markAsReturned();
                bookItem.setStatus(BookStatus.AVAILABLE);
                member.decrementCheckoutCount();

                // Calculate fine
                double fine = calculateFine(borrowing);
                if (fine > 0) {
                    System.out.println("Book returned late. Fine applied: $" + fine);
                } else {
                    System.out.println("Book returned on time.");
                }

                // Move to history
                history.putIfAbsent(member.getAccountId(), new CopyOnWriteArrayList<>());
                history.get(member.getAccountId()).add(borrowing);
            }
        } finally {
            lock.unlock();
        }
    }

    private double calculateFine(Borrowing b) {
        if (b.getReturnDate().isAfter(b.getDueDate())) {
            long daysLate = ChronoUnit.DAYS.between(b.getDueDate(), b.getReturnDate());
            return daysLate * FINE_PER_DAY;
        }
        return 0.0;
    }
}

// 6. System Facade (Orchestrator)
class LibrarySystem {
    private final BookManager bookManager;
    private final MemberManager memberManager;
    private final BorrowingManager borrowingManager;

    public LibrarySystem() {
        // Composition: The system creates and owns the managers
        this.bookManager = new BookManager();
        this.memberManager = new MemberManager();
        this.borrowingManager = new BorrowingManager();
    }

    // Setup helpers for testing
    public void registerMember(Member m) { memberManager.addMember(m); }
    public void addInventory(BookItem b) { bookManager.addBookItem(b); }

    public void borrowBook(String memberId, String barcode) {
        Member m = memberManager.getMember(memberId);
        BookItem b = bookManager.getBookItem(barcode);
        
        if (m != null && b != null) {
            borrowingManager.borrowBook(m, b);
        } else {
            System.out.println("Invalid Member ID or Barcode.");
        }
    }

    public void returnBook(String memberId, String barcode) {
        Member m = memberManager.getMember(memberId);
        BookItem b = bookManager.getBookItem(barcode);
        
        if (m != null && b != null) {
            borrowingManager.returnBook(m, b);
        }
    }
}

// 7. Driver Class
public class Main {
    public static void main(String[] args) {
        LibrarySystem library = new LibrarySystem();

        // 1. Setup Data
        Member m1 = new Member("M001", "Alice");
        library.registerMember(m1);

        Book b1 = new Book("978-0132350884", "Clean Code", "Robert C. Martin");
        BookItem item1 = new BookItem("BC-1001", b1);
        library.addInventory(item1);

        // 2. Execute Operations
        System.out.println("--- Attempting Checkout ---");
        library.borrowBook("M001", "BC-1001");

        System.out.println("\n--- Attempting Return ---");
        library.returnBook("M001", "BC-1001");
    }
}
