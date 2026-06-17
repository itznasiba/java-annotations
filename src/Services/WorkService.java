package Services;

import annotations.LogExecutionTime;

public class WorkService {

    @LogExecutionTime
    public void runHeavyTask(){
        System.out.println("starting task");
        try{
            Thread.sleep(1500);
            System.out.println("Entered try block");
        }catch(Exception e){
            System.out.println("Sleep was interrupted");
        }
    }
}
