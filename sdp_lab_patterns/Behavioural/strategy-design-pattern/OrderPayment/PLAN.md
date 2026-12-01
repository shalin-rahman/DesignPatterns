# Implementation Plan: Refactoring Guru OrderPayment Strategy Design Pattern

## Objective
Implement the **Strategy** behavioural design pattern in Java based on Refactoring Guru's E-Commerce Order Payment architecture (`PayStrategy`, `PayByPayPal`, `PayByCreditCard`, `CreditCard`, `Order`). The project provides clean, production-grade code, comprehensive documentation with UML class and sequence diagrams, step-by-step dry runs, and cross-pattern references matching the repository's standard.

## Architecture & Components
1. **Strategy Interface (`PayStrategy`)**:
   - Defines the contract for payment algorithms:
     - `boolean pay(int paymentAmount)`
     - `void collectPaymentDetails()`
2. **Concrete Strategies**:
   - **`PayByPayPal`**: Encapsulates PayPal credentials verification against a user database and processes transaction deduction.
   - **`PayByCreditCard`**: Encapsulates card verification (card number, CVV, expiry date) and charges the card balance.
3. **Domain Entity (`CreditCard`)**:
   - Represents a credit card entity with `number`, `date`, `cvv`, and available `amount` (balance).
4. **Context (`Order`)**:
   - Maintains total cost, order items/state, and a reference to the active `PayStrategy`.
   - Delegates payment execution to the strategy object via `processOrder(PayStrategy strategy)` or `setStrategy(PayStrategy strategy)`.
5. **Client Driver (`Main`)**:
   - Configures deterministic automated execution scenarios showcasing:
     - Scenario 1: Order checkout using PayPal strategy.
     - Scenario 2: Order checkout using Credit Card strategy.
     - Scenario 3: Payment failure due to insufficient funds / invalid credentials.
     - Scenario 4: Dynamic runtime strategy swapping (switching from a failing payment method to an alternative).

## Execution Milestones
1. **Source Code Implementation**:
   - `PayStrategy.java`
   - `CreditCard.java`
   - `PayByPayPal.java`
   - `PayByCreditCard.java`
   - `Order.java`
   - `Main.java`
2. **Compilation & Verification**:
   - Compile using `javac *.java`.
   - Execute `java Main` and verify exact console outputs.
3. **Comprehensive Documentation**:
   - Produce `README.md` following the exact sections of `ComponentWithContextualHelp/README.md`.
