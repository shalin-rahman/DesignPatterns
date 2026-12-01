/**
 * Value object representing unparsed raw content extracted from a document stream.
 */
public class RawData {

    private final String content;
    private final String sourceFormat;

    public RawData(String content, String sourceFormat) {
        this.content = content;
        this.sourceFormat = sourceFormat;
    }

    public String getContent() {
        return content;
    }

    public String getSourceFormat() {
        return sourceFormat;
    }
}
