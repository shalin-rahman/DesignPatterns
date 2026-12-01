/**
 * Context class maintaining order state and delegating payment processing to a PayStrategy.
 * Unaware of concrete payment algorithms; collaborates strictly via the PayStrategy interface.
 */
public class Order {

    private int totalCost = 0;
    private boolean isClosed = false;
    private PayStrategy strategy;

    public Order() {
    }

    public Order(int totalCost) {
        this.totalCost = totalCost;
    }

    /**
     * Sets or updates the active payment strategy at runtime.
     *
     * @param strategy The payment algorithm implementation to apply.
     */
    public void setStrategy(PayStrategy strategy) {
        this.strategy = strategy;
    }

    public PayStrategy getStrategy() {
        return strategy;
    }

    /**
     * Executes order checkout using the configured strategy.
     *
     * @return true if payment succeeded and order is closed; false otherwise.
     */
    public boolean processOrder() {
        if (strategy == null) {
            System.out.println("[Order] Error: No payment strategy configured for this order.");
            return false;
        }

        System.out.println("[Order] Processing order for total amount: $" + totalCost);
        strategy.collectPaymentDetails();

        if (strategy.pay(totalCost)) {
            this.isClosed = true;
            System.out.println("[Order] Order marked as COMPLETED and CLOSED.");
            return true;
        } else {
            System.out.println("[Order] Order checkout FAILED. Order remains OPEN.");
            return false;
        }
    }

    /**
     * Convenience method to configure a strategy and process the order in one call.
     */
    public boolean processOrder(PayStrategy strategy) {
        setStrategy(strategy);
        return processOrder();
    }

    public int getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(int totalCost) {
        this.totalCost = totalCost;
    }

    public boolean isClosed() {
        return isClosed;
    }

    public void setClosed(boolean isClosed) {
        this.isClosed = isClosed;
    }
}
