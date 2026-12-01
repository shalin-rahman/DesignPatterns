/**
 * Domain entity representing an opened document file with metadata and lifecycle state.
 */
public class File {

    private final String path;
    private final String extension;
    private final long sizeBytes;
    private boolean open;

    public File(String path, long sizeBytes) {
        this.path = path;
        this.sizeBytes = sizeBytes;
        int dotIndex = path.lastIndexOf('.');
        this.extension = (dotIndex > 0) ? path.substring(dotIndex + 1).toLowerCase() : "";
        this.open = true;
    }

    public String getPath() {
        return path;
    }

    public String getExtension() {
        return extension;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public boolean isOpen() {
        return open;
    }

    public void close() {
        this.open = false;
    }
}
