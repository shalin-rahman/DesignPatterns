import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete miner subclass for Comma-Separated Values (.csv) tabular data.
 */
public class CsvDataMiner extends DataMiner {

    @Override
    protected RawData extractData(File file) {
        System.out.println("[CsvDataMiner] Step 2: Reading raw comma-separated records line-by-line...");
        String simulatedContent = "id,product_name,category,units_sold,unit_price\n" +
                "101,UltraBook Pro,Electronics,450,1200.00\n" +
                "102,Wireless Mouse,Accessories,1200,25.50\n" +
                "103,4K Monitor,Displays,320,380.00\n" +
                "104,Mechanical Keyboard,Accessories,850,95.00";
        return new RawData(simulatedContent, "CSV");
    }

    @Override
    protected Data parseData(RawData rawData) {
        System.out.println("[CsvDataMiner] Step 3: Splitting CSV headers and delimiting row tokens...");
        List<String> records = new ArrayList<>();
        Map<String, String> metadata = new HashMap<>();

        String[] lines = rawData.getContent().split("\n");
        if (lines.length > 0) {
            metadata.put("HeaderColumns", lines[0]);
        }

        for (int i = 1; i < lines.length; i++) {
            if (!lines[i].trim().isEmpty()) {
                records.add("Row #" + i + " -> [" + lines[i] + "]");
            }
        }

        return new Data("Comma-Separated Values (CSV)", records, metadata);
    }
}
