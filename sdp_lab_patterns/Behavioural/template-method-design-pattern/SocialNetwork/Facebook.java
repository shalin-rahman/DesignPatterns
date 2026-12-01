import java.nio.charset.StandardCharsets;

/**
 * Concrete implementation of the Network template method for Facebook.
 * Overrides the primitive authentication, sending, and logout steps.
 */
public class Facebook extends Network {

    public Facebook(String userName, String password) {
        super(userName, password);
    }

    @Override
    protected boolean logIn(String userName, String password) {
        System.out.println("\n[Facebook] Checking user credentials...");
        System.out.println("[Facebook] Username: " + this.userName);
        System.out.print("[Facebook] Password: ");
        if (this.password != null) {
            for (int i = 0; i < this.password.length(); i++) {
                System.out.print("*");
            }
        }
        System.out.println();

        // Validate credentials (demo authentication rule)
        if (this.password == null || this.password.length() < 4) {
            System.out.println("[Facebook] Login failed: Password too short or invalid.");
            return false;
        }

        simulateNetworkLatency();
        System.out.println("[Facebook] LogIn success on Facebook API gateway.");
        return true;
    }

    @Override
    protected boolean sendData(byte[] data) {
        String content = new String(data, StandardCharsets.UTF_8);
        System.out.println("[Facebook] Formatting graph API post payload...");
        System.out.println("[Facebook] Message: \"" + content + "\" was posted successfully on Facebook timeline.");
        return true;
    }

    @Override
    protected void logOut() {
        System.out.println("[Facebook] User: '" + userName + "' was logged out from Facebook session.");
    }

    /**
     * Simulates lightweight latency for realistic network activity.
     */
    private void simulateNetworkLatency() {
        System.out.print("[Facebook] Connecting to Graph API ");
        for (int i = 0; i < 4; i++) {
            System.out.print(".");
            try {
                Thread.sleep(60);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println(" Connected.");
    }
}
