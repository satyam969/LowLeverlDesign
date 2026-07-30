package logger;

class InfoLogger implements Logger{
    public LogType type=LogType.INFO;
    public void log(String message){
        System.out.println("Logged By Info Logger " + message);
    }
    public void getType(){
        System.out.println(type.toString());
    }
}

