import java.util.HashMap;
import java.util.Map;

/**
 * Concrete Strategy implementing payment via PayPal.
 * Encapsulates credentials verification against a customer database and balance deduction.
 */
public class PayByPayPal implements PayStrategy {

    private static final Map<String, String> DATA_BASE = new HashMap<>();

    static {
        DATA_BASE.put("amanda1985@email.com", "amanda1985");
        DATA_BASE.put("john.dev@amazon.eu", "qwerty123");
        DATA_BASE.put("customer@paypal.com", "secret456");
    }

    private String email;
    private String password;
    private boolean signedIn;
    private int balance;

    public PayByPayPal() {
        this.balance = 10_000;
    }

    public PayByPayPal(String email, String password) {
        this(email, password, 10_000);
    }

    public PayByPayPal(String email, String password, int balance) {
        this.email = email;
        this.password = password;
        this.balance = balance;
    }

    @Override
    public void collectPaymentDetails() {
        System.out.println("[PayByPayPal] Authenticating PayPal user: " + email);
        if (verify()) {
            this.signedIn = true;
            System.out.println("[PayByPayPal] Data verification successful. Signed in as: " + email);
        } else {
            this.signedIn = false;
            System.out.println("[PayByPayPal] Error: Authentication failed for email: " + email);
        }
    }

    private boolean verify() {
        if (email == null || password == null) {
            return false;
        }
        String storedPassword = DATA_BASE.get(email);
        return storedPassword != null && storedPassword.equals(password);
    }

    @Override
    public boolean pay(int paymentAmount) {
        if (!signedIn) {
            System.out.println("[PayByPayPal] Payment failed: User is not authenticated.");
            return false;
        }

        if (balance < paymentAmount) {
            System.out.println("[PayByPayPal] Payment failed: Insufficient funds. Balance: $" +
                    balance + ", Required: $" + paymentAmount);
            return false;
        }

        balance -= paymentAmount;
        System.out.println("[PayByPayPal] Paid $" + paymentAmount + " using PayPal.");
        System.out.println("[PayByPayPal] Remaining PayPal balance: $" + balance);
        return true;
    }

    public boolean isSignedIn() {
        return signedIn;
    }

    public int getBalance() {
        return balance;
    }

    public void setCredentials(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
