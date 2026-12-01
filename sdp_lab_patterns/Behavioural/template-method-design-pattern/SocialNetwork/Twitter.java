import java.nio.charset.StandardCharsets;

/**
 * Concrete implementation of the Network template method for Twitter (X).
 * Overrides the primitive authentication, sending, and logout steps.
 */
public class Twitter extends Network {

    public Twitter(String userName, String password) {
        super(userName, password);
    }

    @Override
    protected boolean logIn(String userName, String password) {
        System.out.println("\n[Twitter] Authenticating via OAuth 2.0 / API key...");
        System.out.println("[Twitter] Handle: @" + this.userName);
        System.out.print("[Twitter] Token/Secret: ");
        if (this.password != null) {
            for (int i = 0; i < this.password.length(); i++) {
                System.out.print("*");
            }
        }
        System.out.println();

        // Validate credentials (demo authentication rule)
        if (this.password == null || this.password.length() < 4) {
            System.out.println("[Twitter] Login failed: Invalid API secret token.");
            return false;
        }

        simulateNetworkLatency();
        System.out.println("[Twitter] LogIn success: OAuth token verified for Twitter endpoints.");
        return true;
    }

    @Override
    protected boolean sendData(byte[] data) {
        String content = new String(data, StandardCharsets.UTF_8);

        // Twitter-specific constraint check (e.g. 280-char limit)
        if (content.length() > 280) {
            System.out.println("[Twitter] Error: Tweet exceeds 280 characters (" + content.length() + " chars).");
            return false;
        }

        System.out.println("[Twitter] Sending tweet payload to Twitter v2 REST API...");
        System.out.println("[Twitter] Tweet: \"" + content + "\" was published successfully to @ " + userName + "'s feed.");
        return true;
    }

    @Override
    protected void logOut() {
        System.out.println("[Twitter] User: '@" + userName + "' session revoked and disconnected.");
    }

    /**
     * Simulates lightweight latency for realistic network activity.
     */
    private void simulateNetworkLatency() {
        System.out.print("[Twitter] Negotiating TLS handshake ");
        for (int i = 0; i < 4; i++) {
            System.out.print(".");
            try {
                Thread.sleep(60);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println(" Handshake established.");
    }
}
