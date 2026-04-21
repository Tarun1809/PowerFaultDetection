import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.util.List;

public class ChartGenerator {
    public static JPanel generateWaveform(List<Double> values){
        XYSeries series = new XYSeries("Current Waveform");
        for(int i=0;i<values.size();i++) series.add(i,values.get(i));

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        JFreeChart chart = ChartFactory.createXYLineChart(
                "Power System Waveform",
                "Time",
                "Amplitude",
                dataset
        );

        return new ChartPanel(chart);
    }
}
