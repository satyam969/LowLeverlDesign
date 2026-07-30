// We Use SingleTon Design Pattern To Create Only One Object Of The Class
// We Basically make sure that no more instance of the class is created 
// We Do It If Making Multiple Instances May Introduce Inconsistency In The Program

// There are Multiple Ways Of Doing So The 1st And Basic one is Creating A Static Object Of The Class
//  And Making The Constructor Private So That No One Can Create An Object Of The Class


// class SingleTon{
//     private static SingleTon instance =new SingleTon(); // Static Object Of The Class

//     private SingleTon(){ // Private Constructor
//         // We Can Do Some Initialization Here If We Want To
//         System.out.println("SingleTon Object Created");
//     }

//     public static SingleTon getInstance(){ 
//         return instance; // Return The Instance
//     }
// }

// class Main{
//     public static void main(String[] args) {
//         SingleTon obj1 = SingleTon.getInstance(); // Get The Instance
//         SingleTon obj2 = SingleTon.getInstance(); // Get The Instance Again

//         // Both obj1 and obj2 will point to the same instance
//         System.out.println(obj1 == obj2); // This will print true
//     }
// }

// But This Above Method Has A Drawback That The Instance Is Created Even If It Is Not Used In The Program
// To Overcome This We Can Use Lazy Initialization Which Creates The Instance Only When It Is Needed
// We Can Use wither Synchronised Function For The Same Or Synchronised Block with Double Checked Locking
// which is efficient since there might be some code before that block that can be executed multithreaded

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class SingleTon{
    static SingleTon instance=null;

    private static Lock mutex=new ReentrantLock();

    private SingleTon(){
        System.out.println("SingleTon OBject Created");
    }

    // public synchronized Singleton getInstance(){

    //     if(instance==null){
    //         instance=new Singleton();
    //     }

    //     return instance;
    // }

    public static SingleTon getInstance(){
        if(instance==null){
            mutex.lock();
            try{
                if(instance==null)
                    instance=new SingleTon();
            }
            finally{
                mutex.unlock();
            }
        }
        return instance;
    }

}

class Main{
    public static void main(String[] args) {
        SingleTon obj1 = SingleTon.getInstance(); // Get The Instance
        SingleTon obj2 = SingleTon.getInstance(); // Get The Instance Again

        // Both obj1 and obj2 will point to the same instance
        System.out.println(obj1 == obj2); // This will print true
    }
}