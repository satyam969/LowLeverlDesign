// We Use This Type Of Pattern Wherever We Need A Lot Of Objects That Are Almost Similar To Each Other
// Prototype Pattern Is Used To Create A New Object By Cloning An Existing Object

abstract class ProductProtoType {
    public abstract ProductProtoType clone();
    public abstract void show();
}

class ProductA extends ProductProtoType {
    private String name;
    private String description;
    ProductA(String name, String description) {
        this.name = name;
        this.description = description;
    }
    @Override
    public ProductProtoType clone() {
        return new ProductA(this.name, this.description);
    }

    @Override
    public void show() {
        System.out.println("Name: " + name);
        System.out.println("Description: " + description);
    }
}

class ProductB extends ProductProtoType {
    private String name;
    private String description;
    ProductB(String name, String description) {
        this.name = name;
        this.description = description;
    }
    @Override
    public ProductProtoType clone() {
        return new ProductB(this.name, this.description);
    }

    @Override
    public void show() {
        System.out.println("Name: " + name);
        System.out.println("Description: " + description);
    }
}

public class Main {
    public static void main(String[] args) {
        ProductProtoType productA = new ProductA("Product A", "This is Product A");
        ProductProtoType productB = new ProductB("Product B", "This is Product B");

        ProductProtoType clonedProductA = productA.clone();
        ProductProtoType clonedProductB = productB.clone();

        System.out.println("Cloned Product A:");
        clonedProductA.show();

        System.out.println("\nCloned Product B:");
        clonedProductB.show();
    }
}