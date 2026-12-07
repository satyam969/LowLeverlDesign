import java.util.*;

// ==========================================
// 1. Custom Exceptions & Enums
// ==========================================
class CrossRestaurantException extends RuntimeException {
    public CrossRestaurantException(String message) {
        super(message);
    }
}

enum ItemCategory { FOOD, BEVERAGE, COMBO }

// ==========================================
// 2. The Composite Pattern (Catalog Items)
// ==========================================
interface CartComponent {
    double getPrice();
    String getRestaurantId();
    ItemCategory getCategory();
    String getName();
}

class SingleItem implements CartComponent {
    private String name;
    private String restaurantId;
    private double price;
    private ItemCategory category;

    public SingleItem(String name, String restaurantId, double price, ItemCategory category) {
        this.name = name;
        this.restaurantId = restaurantId;
        this.price = price;
        this.category = category;
    }

    @Override public double getPrice() { return price; }
    @Override public String getRestaurantId() { return restaurantId; }
    @Override public ItemCategory getCategory() { return category; }
    @Override public String getName() { return name; }
}

class ComboMeal implements CartComponent {
    private String name;
    private String restaurantId;
    private List<CartComponent> items = new ArrayList<>();
    private double comboDiscount;

    public ComboMeal(String name, String restaurantId, double comboDiscount) {
        this.name = name;
        this.restaurantId = restaurantId;
        this.comboDiscount = comboDiscount;
    }

    public void addItem(CartComponent item) { items.add(item); }

    @Override 
    public double getPrice() {
        double total = 0;
        for (CartComponent item : items) {
            total += item.getPrice();
        }
        return total - comboDiscount;
    }

    @Override public String getRestaurantId() { return restaurantId; }
    @Override public ItemCategory getCategory() { return ItemCategory.COMBO; }
    @Override public String getName() { return name; }
}

// ==========================================
// 3. The Factory Pattern (Tax Calculations)
// ==========================================
interface TaxCalculator {
    double calculateTax(double amount);
}

class FoodTaxCalculator implements TaxCalculator {
    @Override public double calculateTax(double amount) { return amount * 0.05; } // 5% tax
}

class BeverageTaxCalculator implements TaxCalculator {
    @Override public double calculateTax(double amount) { return amount * 0.18; } // 18% tax
}

class ComboTaxCalculator implements TaxCalculator {
    @Override public double calculateTax(double amount) { return amount * 0.12; } // 12% blended tax
}

class TaxFactory {
    public static TaxCalculator getTaxCalculator(ItemCategory category) {
        switch (category) {
            case FOOD: return new FoodTaxCalculator();
            case BEVERAGE: return new BeverageTaxCalculator();
            case COMBO: return new ComboTaxCalculator();
            default: return new FoodTaxCalculator(); 
        }
    }
}

// ==========================================
// 4. Cart & Validation Logic
// ==========================================
class OrderItem {
    private CartComponent item;
    private int quantity;

    public OrderItem(CartComponent item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public CartComponent getItem() { return item; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

class Cart {
    private String userId;
    private List<OrderItem> items = new ArrayList<>();

    public Cart(String userId) {
        this.userId = userId;
    }

    public void addItem(OrderItem newItem) {
        // Validation: Prevent Cross-Restaurant Adds
        if (!items.isEmpty()) {
            String currentRestaurant = items.get(0).getItem().getRestaurantId();
            if (!currentRestaurant.equals(newItem.getItem().getRestaurantId())) {
                throw new CrossRestaurantException(
                    "Your cart contains items from " + currentRestaurant + 
                    ". Cannot add items from " + newItem.getItem().getRestaurantId()
                );
            }
        }
        
        // Update quantity if item already exists
        for (OrderItem existingItem : items) {
            if (existingItem.getItem().getName().equals(newItem.getItem().getName())) {
                existingItem.setQuantity(existingItem.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        
        items.add(newItem);
    }
    
    public void removeItem(OrderItem itemToRemove) { items.remove(itemToRemove); }
    public List<OrderItem> getItems() { return items; }
}

// ==========================================
// 5. Checkout Service (Final Bill)
// ==========================================
class CheckoutBill {
    double itemTotal;
    double taxTotal;
    double deliveryFee;
    double finalAmount;

    public void printBill() {
        System.out.println("Item Total: ₹" + itemTotal);
        System.out.println("Taxes: ₹" + taxTotal);
        System.out.println("Delivery Fee: ₹" + deliveryFee);
        System.out.println("--------------------");
        System.out.println("Final Amount: ₹" + finalAmount);
    }
}

class CheckoutService {
    public CheckoutBill generateBill(Cart cart, double deliveryDistanceKm) {
        CheckoutBill bill = new CheckoutBill();
        
        for (OrderItem orderItem : cart.getItems()) {
            CartComponent component = orderItem.getItem();
            double lineItemTotal = component.getPrice() * orderItem.getQuantity();
            
            bill.itemTotal += lineItemTotal;
            
            // Dynamic tax routing via Factory
            TaxCalculator taxCalc = TaxFactory.getTaxCalculator(component.getCategory());
            bill.taxTotal += taxCalc.calculateTax(lineItemTotal);
        }
        
        // Mock Delivery Fee: ₹10 per km
        bill.deliveryFee = deliveryDistanceKm * 10.0;
        
        bill.finalAmount = bill.itemTotal + bill.taxTotal + bill.deliveryFee;
        return bill;
    }
}

// ==========================================
// 6. Execution (Dry Run)
// ==========================================
public class Main {
    public static void main(String[] args) {
        try {
            // Setup Catalog
            CartComponent burger = new SingleItem("Burger", "REST-1", 100.0, ItemCategory.FOOD);
            CartComponent coke = new SingleItem("Coke", "REST-1", 50.0, ItemCategory.BEVERAGE);
            
            ComboMeal combo = new ComboMeal("Burger Combo", "REST-1", 20.0);
            combo.addItem(burger);
            combo.addItem(coke);

            CartComponent pizza = new SingleItem("Pizza", "REST-2", 300.0, ItemCategory.FOOD);

            // Run Cart Logic
            Cart cart = new Cart("USER-123");
            cart.addItem(new OrderItem(burger, 2));
            cart.addItem(new OrderItem(combo, 1));
            
            System.out.println("--- Bill for REST-1 ---");
            CheckoutService checkout = new CheckoutService();
            CheckoutBill bill = checkout.generateBill(cart, 5.0);
            bill.printBill();

            // This will trigger the Custom Exception
            System.out.println("\n--- Testing Validation ---");
            cart.addItem(new OrderItem(pizza, 1));

        } catch (CrossRestaurantException e) {
            System.err.println("Validation Error Caught: " + e.getMessage());
        }
    }
}
