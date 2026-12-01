import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete miner subclass for Microsoft Word (.doc, .docx) binary/XML documents.
 */
public class DocDataMiner extends DataMiner {

    @Override
    protected RawData extractData(File file) {
        System.out.println("[DocDataMiner] Step 2: Unpacking DOC binary streams, fonts, and XML text runs...");
        String simulatedContent = "TITLE: Annual Q4 Financial Review\n" +
                "PARAGRAPH: Net quarterly revenue grew by 18.4% across European branches.\n" +
                "PARAGRAPH: Infrastructure operating costs decreased due to automated tooling.\n" +
                "TABLE_ROW: Q4_Revenue, 5.2M, Growth_YOY, 18.4%";
        return new RawData(simulatedContent, "DOC");
    }

    @Override
    protected Data parseData(RawData rawData) {
        System.out.println("[DocDataMiner] Step 3: Parsing Word paragraphs, headers, and embedded tables...");
        List<String> records = new ArrayList<>();
        Map<String, String> metadata = new HashMap<>();

        for (String line : rawData.getContent().split("\n")) {
            if (line.startsWith("TITLE: ")) {
                metadata.put("DocumentTitle", line.substring(7));
            } else if (line.startsWith("PARAGRAPH: ") || line.startsWith("TABLE_ROW: ")) {
                records.add(line);
            }
        }

        return new Data("Microsoft Word (DOC)", records, metadata);
    }
}
