import java.util.ArrayList;
import java.util.List;

public class FaultCalculator {
    public static List<Double> getWaveform(String faultType){
        List<Double> list = new ArrayList<>();
        for(int i=0;i<60;i++){
            double normal = Math.sin(i*0.2);
            switch(faultType){
                case "LG Fault": list.add(i<25?normal:normal*3); break;
                case "LL Fault": list.add(i<25?normal:normal*4); break;
                case "LLG Fault": list.add(i<25?normal:normal*5); break;
                case "LLL Fault": list.add(i<25?normal:normal*8); break;
                default: list.add(normal);
            }
        }
        return list;
    }
}
