import java.nio.charset.StandardCharsets;

/**
 * Base abstract class defining the algorithm skeleton via a template method.
 * Subclasses implement specific primitive operations without modifying the overall execution sequence.
 */
public abstract class Network {

    protected String userName;
    protected String password;

    public Network() {
    }

    public Network(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }

    /**
     * The Template Method defining the invariant algorithm workflow:
     * 1. Authenticate user credentials.
     * 2. Send payload data across the network if authenticated.
     * 3. Terminate session and log out.
     *
     * Marked 'final' to prevent subclasses from altering the algorithm skeleton.
     *
     * @param message Message content to publish.
     * @return true if the post succeeded; false otherwise.
     */
    public final boolean post(String message) {
        // Step 1: Authenticate before posting
        if (logIn(this.userName, this.password)) {
            // Step 2: Send message data
            byte[] data = (message != null) ? message.getBytes(StandardCharsets.UTF_8) : new byte[0];
            boolean result = sendData(data);

            // Step 3: Clean up and log out
            logOut();
            return result;
        }

        System.out.println("[" + getClass().getSimpleName() + "] Authentication failed! Posting aborted.");
        return false;
    }

    /**
     * Primitive operation: Authenticate against the concrete network.
     */
    protected abstract boolean logIn(String userName, String password);

    /**
     * Primitive operation: Publish payload bytes to the concrete network.
     */
    protected abstract boolean sendData(byte[] data);

    /**
     * Primitive operation: Terminate the active session and clean up.
     */
    protected abstract void logOut();

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
