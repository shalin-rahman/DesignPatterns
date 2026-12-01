import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Structured document data model containing normalized records and metadata.
 */
public class Data {

    private final String documentType;
    private final List<String> records;
    private final Map<String, String> metadata;

    public Data(String documentType, List<String> records, Map<String, String> metadata) {
        this.documentType = documentType;
        this.records = records != null ? records : Collections.emptyList();
        this.metadata = metadata != null ? metadata : Collections.emptyMap();
    }

    public String getDocumentType() {
        return documentType;
    }

    public List<String> getRecords() {
        return records;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public int size() {
        return records.size();
    }
}
