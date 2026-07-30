package logger;

class DebugLogger implements Logger{
    public LogType type=LogType.DEBUG;
    public void log(String message){
        System.out.println("Logged By Debug Logger " + message);
    }
    public void getType(){
        System.out.println(type.toString());
    }
}
