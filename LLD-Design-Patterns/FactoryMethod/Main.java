interface Logger{
    void log(String message);
}

class DebugLogger implements Logger{
    public void log(String message){
        System.out.println("Debug Logger " + message);
    }
}

class InfoLogger implements Logger{
    public void log(String message){
        System.out.println("Info Logger "+message);
    }
}

// Simple Factory Method Voilated The open/closed Principle since if new Type of Logger is There so we have to
// edit the Code for the factory with another if or else if 

interface LoggerFactory{
    Logger createLogger();
}

class InfoLoggerFactory implements LoggerFactory{
    public Logger createLogger(){
        return new InfoLogger();
    }
}

class DebugLoggerFactory implements LoggerFactory{
    public  Logger createLogger(){
        return new DebugLogger();
    }
}

public class Main{

public static void main(String [] args){
    LoggerFactory DebugFactory=new DebugLoggerFactory();
    LoggerFactory InfoFactory=new InfoLoggerFactory();

    Logger dbg= DebugFactory.createLogger();

    Logger info=InfoFactory.createLogger();

    String message="Checking The Loggers";

    dbg.log(message);

    info.log(message);
}

}