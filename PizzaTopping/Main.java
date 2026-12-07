import java.util.*;

// --- 1. Enums & Base Interface ---
enum PizzaSize { REGULAR, MEDIUM, LARGE }

interface OrderItem {
    double getPrice();
    String getDescription();
}

// --- 2. Crust Strategy ---
abstract class Crust {
    String name;
    double extraPrice;
    public Crust(String name, double extraPrice) { this.name = name; this.extraPrice = extraPrice; }
}

class CheeseBurst extends Crust {
    public CheeseBurst() { super("Cheese Burst", 75.0); }
}

class HandTossed extends Crust {
    public HandTossed() { super("Hand Tossed", 0.0); }
}

// --- 3. The Base Item (Builder Pattern) ---
class Pizza implements OrderItem {
    private String name;
    private PizzaSize size;
    private Crust crust;
    private double basePrice;

    // Private constructor forces the use of the Builder
    private Pizza(PizzaBuilder builder) {
        this.name = builder.name;
        this.size = builder.size;
        this.crust = builder.crust;
        this.basePrice = builder.basePrice;
    }

    @Override
    public double getPrice() {
        return basePrice + crust.extraPrice;
    }

    @Override
    public String getDescription() {
        return name + " (" + size + ", " + crust.name + ")";
    }

    // Static Builder Class
    public static class PizzaBuilder {
        private String name;
        private PizzaSize size;
        private Crust crust;
        private double basePrice;

        public PizzaBuilder setName(String name) { this.name = name; return this; }
        public PizzaBuilder setSize(PizzaSize size) { this.size = size; return this; }
        public PizzaBuilder setCrust(Crust crust) { this.crust = crust; return this; }
        public PizzaBuilder setBasePrice(double basePrice) { this.basePrice = basePrice; return this; }

        public Pizza build() {
            // can use Validation Service Here if needed
            // Validation Logic happens right before creation!
            if (size == PizzaSize.REGULAR && crust instanceof CheeseBurst) {
                throw new IllegalArgumentException("Cheese Burst is not available on Regular size pizzas.");
            }
            if (name == null || size == null || crust == null) {
                throw new IllegalStateException("Pizza configuration incomplete.");
            }
            return new Pizza(this);
        }
    }
}

// --- 4. The Decorators (Composition) ---
abstract class ToppingDecorator implements OrderItem {
    protected OrderItem wrappedItem; // The core secret to the Decorator Pattern
    
    public ToppingDecorator(OrderItem wrappedItem) {
        this.wrappedItem = wrappedItem;
    }
}

class ExtraCheese extends ToppingDecorator {
    public ExtraCheese(OrderItem wrappedItem) { super(wrappedItem); }

    @Override
    public double getPrice() { return wrappedItem.getPrice() + 35.0; }

    @Override
    public String getDescription() { return wrappedItem.getDescription() + " + Extra Cheese"; }
}

class Mushroom extends ToppingDecorator {
    public Mushroom(OrderItem wrappedItem) { super(wrappedItem); }

    @Override
    public double getPrice() { return wrappedItem.getPrice() + 50.0; }

    @Override
    public String getDescription() { return wrappedItem.getDescription() + " + Mushroom"; }
}

// --- 5. Execution ---
public class Main {
    public static void main(String[] args) {
        try {
            // 1. Build the base pizza cleanly
            OrderItem myPizza = new Pizza.PizzaBuilder()
                    .setName("Farmhouse")
                    .setSize(PizzaSize.MEDIUM)
                    .setCrust(new CheeseBurst())
                    .setBasePrice(250.0) // Medium Farmhouse base price
                    .build();

            // 2. Wrap it in decorators
            myPizza = new ExtraCheese(myPizza);
            myPizza = new Mushroom(myPizza);

            // 3. Final Output
            System.out.println("Description: " + myPizza.getDescription());
            System.out.println("Total Price: ₹" + myPizza.getPrice());
            
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }
}