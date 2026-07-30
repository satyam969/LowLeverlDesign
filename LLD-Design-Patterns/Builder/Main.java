// Builder design Pattern is used in places where There are a lot of configurations that are to be set before 
// creating a prodcut which has the same mechanisms of production unlike factory which is implemented when the 
// creation process is different here the configuration is different creation process is complex but same 
// factory :- which object to be created 
// builder :- How object to be created 
// also used when u are in a situation where u need all combinations/lots of constructor 

class Desktop{
    private String MotherBorad;
    private String CPU;
    private String GPU;
    private String RAM;
    private String Storage;
    public void Display(){
        System.out.println("Desktop Configuration:");
        System.out.println("Motherboard: " + MotherBorad);
        System.out.println("CPU: " + CPU);
        System.out.println("GPU: " + GPU);
        System.out.println("RAM: " + RAM);
        System.out.println("Storage: " + Storage);
    }

    public String getMotherBorad() {
        return MotherBorad;
    }

    public void setMotherBorad(String motherBorad) {
        MotherBorad = motherBorad;
    }
    
    public String getCPU() {
        return CPU;
    }

    public void setCPU(String cPU) {
        CPU = cPU;
    }

    public String getGPU() {
        return GPU;
    }

    public void setGPU(String gPU) {
        GPU = gPU;
    }

    public String getRAM() {
        return RAM;
    }

    public void setRAM(String rAM) {
        RAM = rAM;
    }

    public String getStorage() {
        return Storage;
    }

    public void setStorage(String storage) {
        Storage = storage;
    }

}

abstract class DesktopBuilder{
    private Desktop desktop;
    public DesktopBuilder(){
        desktop = new Desktop();
    }
    public abstract void buildMotherboard();
    public abstract void buildCPU();
    public abstract void buildGPU();
    public abstract void buildRAM();
    public abstract void buildStorage();
    public Desktop getDesktop(){
        return desktop;
    }
}

class HPDesktopBuilder extends DesktopBuilder{

    @Override
    public void buildMotherboard() {
        getDesktop().setMotherBorad("HP Motherboard");
    }

    @Override
    public void buildCPU() {
        getDesktop().setCPU("HP CPU");
    }

    @Override
    public void buildGPU() {
        getDesktop().setGPU("HP GPU");
    }

    @Override
    public void buildRAM() {
        getDesktop().setRAM("HP RAM");
    }

    @Override
    public void buildStorage() {
        getDesktop().setStorage("HP Storage");
    }
    
}

class DellDesktopBuilder extends DesktopBuilder{

    @Override
    public void buildMotherboard() {
        getDesktop().setMotherBorad("Dell Motherboard");
    }

    @Override
    public void buildCPU() {
        getDesktop().setCPU("Dell CPU");
    }

    @Override
    public void buildGPU() {
        getDesktop().setGPU("Dell GPU");
    }

    @Override
    public void buildRAM() {
        getDesktop().setRAM("Dell RAM");
    }

    @Override
    public void buildStorage() {
        getDesktop().setStorage("Dell Storage");
    }
    
}

class DesktopDirector{
    private DesktopBuilder builder;
    public DesktopDirector(DesktopBuilder builder){
        this.builder = builder;
    }
    public Desktop buildDesktop(){
        builder.buildMotherboard();
        builder.buildCPU();
        builder.buildGPU();
        builder.buildRAM();
        builder.buildStorage();
        return builder.getDesktop();
    }
}

public class Main {
    public static void main(String[] args) {
        DesktopBuilder hpBuilder = new HPDesktopBuilder();
        DesktopDirector director = new DesktopDirector(hpBuilder);
        Desktop hpDesktop = director.buildDesktop();
        hpDesktop.Display();

        DesktopBuilder dellBuilder = new DellDesktopBuilder();
        director = new DesktopDirector(dellBuilder);
        Desktop dellDesktop = director.buildDesktop();
        dellDesktop.Display();
    }
}