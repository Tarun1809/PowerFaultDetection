import java.io.FileWriter;
import java.io.PrintWriter;

public class CSVLogger {
    private static final String FILE_NAME="Fault_History.csv";

    public static void log(String faultType, String voltage, String current, String impedance){
        try{
            PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME,true));
            pw.println(faultType+","+voltage+","+current+","+impedance+","+java.time.LocalDateTime.now());
            pw.close();
        } catch(Exception e){ System.out.println("CSV Error => "+e);}
    }
}
