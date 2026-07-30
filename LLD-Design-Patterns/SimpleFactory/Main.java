import java.util.Scanner;

import logger.*;

public class Main{
    public static void main(String args[]){
        String message="Info Logger";
        try {

            Logger dbg = LoggerFactory.createInstance(LogType.INFO);
            
            dbg.log(message);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}