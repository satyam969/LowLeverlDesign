package logger;

public class LoggerFactory {
    public static Logger createInstance(LogType type) throws Exception {
        if(type==LogType.DEBUG)
            return new DebugLogger();
        else if(type==LogType.INFO)
            return new InfoLogger();
        else
            throw new Exception("Wrong Type Of Logger Requested");
    }
}
