/**
 * Common Strategy interface declaring operations common to all supported payment algorithms.
 * The Context uses this interface to call the algorithm defined by Concrete Strategies.
 */
public interface PayStrategy {

    /**
     * Collects and verifies payment credentials for the concrete provider.
     */
    void collectPaymentDetails();

    /**
     * Executes the payment transaction for the given amount.
     *
     * @param paymentAmount Total sum to be debited.
     * @return true if the transaction is approved and completed; false otherwise.
     */
    boolean pay(int paymentAmount);
}
