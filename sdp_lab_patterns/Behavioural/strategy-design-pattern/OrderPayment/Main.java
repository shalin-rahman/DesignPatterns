/**
 * Client driver demonstrating the Strategy behavioural design pattern.
 * Executes multiple checkout scenarios and runtime strategy swapping.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("      Strategy Pattern Demonstration: E-Commerce Order Payment   ");
        System.out.println("=================================================================");

        // Scenario 1: Checkout using PayPal strategy
        printScenario(1, "Order Checkout via PayPal (Valid Credentials)",
                "Order delegates to PayByPayPal -> Authenticates -> Deducts balance -> Closes order.");
        Order order1 = new Order(1500);
        PayStrategy payPal = new PayByPayPal("amanda1985@email.com", "amanda1985", 5000);
        order1.processOrder(payPal);

        // Scenario 2: Checkout using Credit Card strategy
        printScenario(2, "Order Checkout via Credit Card (Valid Card & Sufficient Limit)",
                "Order delegates to PayByCreditCard -> Validates CVV/Number -> Debits card -> Closes order.");
        Order order2 = new Order(2400);
        CreditCard visaCard = new CreditCard("4111222233334444", "12/28", "789", 50000);
        PayStrategy creditCard = new PayByCreditCard(visaCard);
        order2.processOrder(creditCard);

        // Scenario 3: Checkout failure due to insufficient credit limit
        printScenario(3, "Payment Failure: Insufficient Credit Limit",
                "PayByCreditCard detects charge exceeds limit -> Declines payment -> Order remains OPEN.");
        Order order3 = new Order(8000);
        CreditCard lowLimitCard = new CreditCard("5500111122223333", "08/26", "321", 500); // only $500 available
        PayStrategy lowCardStrategy = new PayByCreditCard(lowLimitCard);
        order3.processOrder(lowCardStrategy);

        // Scenario 4: Dynamic Strategy Swapping at Runtime
        printScenario(4, "Dynamic Runtime Strategy Swapping (Credit Card -> PayPal Fallback)",
                "Order fails on depleted card -> Client hot-swaps strategy to PayPal -> Order completes.");
        Order order4 = new Order(3500);
        System.out.println("[Step 1] Attempting payment using primary method (Credit Card)...");
        order4.setStrategy(lowCardStrategy); // Has only $500 limit
        boolean step1Result = order4.processOrder();
        System.out.println("[Main] Primary payment result: " + (step1Result ? "SUCCESS" : "DECLINED"));

        if (!order4.isClosed()) {
            System.out.println("\n[Step 2] Customer selects alternative payment method (PayPal)...");
            PayStrategy backupPayPal = new PayByPayPal("john.dev@amazon.eu", "qwerty123", 10000);
            order4.setStrategy(backupPayPal); // Dynamic runtime strategy swap
            boolean step2Result = order4.processOrder();
            System.out.println("[Main] Alternative payment result: " + (step2Result ? "SUCCESS" : "FAILED"));
        }

        System.out.println();
        System.out.println("=================================================================");
        System.out.println("      Strategy Demonstration Complete                            ");
        System.out.println("=================================================================");
    }

    private static void printScenario(int number, String title, String expectation) {
        System.out.println();
        System.out.println("-----------------------------------------------------------------");
        System.out.println("  Scenario " + number + ": " + title);
        System.out.println("  Expected  : " + expectation);
        System.out.println("-----------------------------------------------------------------");
    }
}
