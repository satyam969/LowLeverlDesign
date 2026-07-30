// Simple Factory :- One Factory Multiple Products
// Factory Method :- Multiple Factory Multiple Products
// Abstract Factory :- Multiple Factory Multiple Products (Factory of Factory) (Belonging to same family)
// simple factory :- button we have windows button and mac button
// factory method if we may add further linux button or so 
// abstract factory if we have both CheckBox , button and so on for both windows and mac then 
// they both will be for Windows and Mac and we can create them using abstract factory (same family of products)

// factory mthd is very similar to abstract mthd code wise just we do it for multiple products of same families

interface Button {
    void render();
}

interface CheckBox {
    void render();
}

class WindowButton implements Button{
    public void render(){
        System.out.println(" Window Button Rendered ");
    }
}

class WindowCheckBox implements CheckBox{
    public void render(){
        System.out.println(" Window CheckBoc Rendered ");
    }
}

class MACButton implements Button{
    public void render(){
        System.out.println(" MAC Button Rendered ");
    }
}

class MACCheckBox implements CheckBox{
    public void render(){
        System.out.println(" MAC CheckBoc Rendered ");
    }
}

interface GUIFactory {
    Button createButton();
    CheckBox createCheckBox();
}

class WindowFactory implements GUIFactory{
    public Button createButton(){
        return new WindowButton(); 
    }
    public CheckBox createCheckBox(){
        return new WindowCheckBox();
    }
}

class MACFactory implements GUIFactory{
    public Button createButton(){
        return new MACButton(); 
    }
    public CheckBox createCheckBox(){
        return new MACCheckBox();
    }
}

public class Main{
    public static void main(String [] args){
        GUIFactory windowFactory=new WindowFactory();
        GUIFactory MACFactory = new MACFactory();
        Button windowButton= windowFactory.createButton();
        windowButton.render();
        CheckBox MacCheckBox= MACFactory.createCheckBox();
        MacCheckBox.render();
    }
}
