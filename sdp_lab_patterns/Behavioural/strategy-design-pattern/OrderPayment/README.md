# Refactoring Guru: OrderPayment — Strategy Design Pattern

A clean, production-grade Java implementation of the **Strategy** behavioural design pattern based on Refactoring Guru's E-Commerce Order Payment architecture.

> **Source:** [Refactoring Guru — Strategy Pattern](https://refactoring.guru/design-patterns/strategy)  
> **Category:** Behavioural Design Pattern — Behavioural patterns deal with communication and delegation between objects. The **Strategy** pattern defines a family of interchangeable algorithms, encapsulates each one into a standalone class implementing a common interface, and makes their objects interchangeable inside a context object at runtime.

---

## 1. Component Definitions

| Component | Pattern Role | File | Responsibility |
| :--- | :--- | :--- | :--- |
| **`PayStrategy`** | **Strategy Interface** | [`PayStrategy.java`](PayStrategy.java) | Declares common methods (`collectPaymentDetails()`, `pay(int paymentAmount)`) implemented by all concrete payment algorithms. |
| **`PayByPayPal`** | **Concrete Strategy** | [`PayByPayPal.java`](PayByPayPal.java) | Implements PayPal authentication against a user account database, verifies session status, and debits account balance. |
| **`PayByCreditCard`** | **Concrete Strategy** | [`PayByCreditCard.java`](PayByCreditCard.java) | Implements Credit Card validation (card number format, CVV, expiry date) and charges credit limits. |
| **`CreditCard`** | **Domain Entity / Model** | [`CreditCard.java`](CreditCard.java) | Data container encapsulating credit card attributes (`number`, `date`, `cvv`, `amount` limit). |
| **`Order`** | **Context** | [`Order.java`](Order.java) | Maintains reference to the active `PayStrategy` object, tracks total cost and order state, and delegates payment execution to the strategy. |
| **`Main`** | **Client Driver** | [`Main.java`](Main.java) | Demonstrates PayPal checkout, Credit Card checkout, payment validation failure, and dynamic runtime strategy swapping. |

---

## 2. Core Concepts

### Problem Statement

> **Core Dilemma:** An e-commerce checkout system supports diverse payment options (PayPal, Credit Card). Each payment provider has completely distinct credential collection mechanisms, API protocols, and verification rules, but the checkout context only cares whether the order amount was successfully debited.  
>  
> **Key Symptoms & Failure Modes:**  
> - **Conditional Explosion in Checkout (`if-else` Anti-Pattern):** Accumulating provider-specific validation, tokens, and charge routines inside `Order` bloats the domain model and creates tight coupling to external payment SDKs.  
> - **Regression Risks on New Payment Methods:** Adding Apple Pay or Crypto forces edits to the core `Order` checkout logic, violating OCP and risking payment bugs in existing payment flows.  
> - **Inability to Dynamic Failover:** If a card charge fails due to insufficient credit limit, the checkout engine cannot cleanly switch to a fallback payment method without complex conditional state tracking.  
>  
> **Root Cause:** Tightly coupling the checkout context to concrete payment implementations rather than abstracting payment processing behind a unified strategy interface.

### Detailed Problem Context: Monolithic Conditionals in E-Commerce Checkout
An e-commerce application checkout process must support diverse payment methods (PayPal, Credit Card, Google Pay, Crypto). Without design patterns, developers typically accumulate monolithic conditional statements inside the checkout or order class:

```java
// Anti-Pattern: Tight Coupling & Conditional Explosion
if (paymentMethod.equals("PAYPAL")) {
    // 100 lines of PayPal API authentication and token negotiation...
} else if (paymentMethod.equals("CREDIT_CARD")) {
    // 120 lines of CVV validation, 3D Secure, card network gateways...
} else if (paymentMethod.equals("CRYPTO")) {
    // 80 lines of wallet signing and blockchain transaction broadcasting...
}
```

#### Why Naive Solutions Fail
- **Violates Open/Closed Principle (OCP)**: Adding a new payment method (e.g., Apple Pay) requires editing the existing `Order` class, risking regressions in already-tested payment workflows.
- **Code Bloat & High Coupling**: The `Order` domain class becomes bloated with payment gateway libraries, authentication protocols, and low-level HTTP client details.
- **Inability to Hot-Swap Algorithms**: If a transaction fails with one payment method, switching to a fallback provider requires complicated branching and state management.

```mermaid
classDiagram
    class Main["Client: Main"]
    class Order["Context: Order"]
    class PayStrategy {
        <<interface>>
    }
    class PayByPayPal
    class PayByCreditCard

    Main --> Order : configures & delegates
    Order o--> PayStrategy : owns via composition
    PayStrategy <|.. PayByPayPal : implements
    PayStrategy <|.. PayByCreditCard : implements
```

### Solution: Strategy Pattern
- **Encapsulate Algorithms**: Each payment algorithm is isolated within its own class (`PayByPayPal`, `PayByCreditCard`).
- **Interface Contract**: The `Order` context depends solely on the `PayStrategy` interface, never on concrete classes.
- **Dynamic Interchangeability**: The active strategy can be swapped at runtime with `order.setStrategy(newStrategy)`.

### Architectural Principles Applied
- **Favor Composition over Inheritance**: Instead of creating subclasses like `PayPalOrder` or `CreditCardOrder`, `Order` delegates behavior to an interchangeable strategy object.
- **Open/Closed Principle (OCP)**: New payment strategies can be introduced without modifying the `Order` class or other strategies.
- **Single Responsibility Principle (SRP)**: `Order` handles shopping cart calculations and fulfillment status; individual strategies handle provider-specific payment execution.
- **Dependency Inversion Principle (DIP)**: High-level `Order` depends on the abstraction `PayStrategy`, not low-level payment providers.

---

## 3. Implementation Details as per Pattern

### 1. Strategy Interface (`PayStrategy`)
A standard checkout contract saying every payment method only needs to do two things: collect the user's details (`collectPaymentDetails()`) and charge the money (`pay(amount)`).
Declares the contract shared by all payment providers:
```java
public interface PayStrategy {
    void collectPaymentDetails();
    boolean pay(int paymentAmount);
}
```

### 2. Concrete Strategies (`PayByPayPal`, `PayByCreditCard`)
Each payment provider handles its own login/validation rules in isolation—PayPal checks email/password, while Credit Card checks card number/CVV—without polluting the `Order` class.
- **`PayByPayPal`**:
  - Maintains static mock credentials database (`DATA_BASE`).
  - `collectPaymentDetails()` verifies email and password against registered records.
  - `pay(int amount)` debits user balance and logs transaction details.
- **`PayByCreditCard`**:
  - References `CreditCard` domain model.
  - `collectPaymentDetails()` verifies card number length and 3-digit CVV.
  - `pay(int amount)` checks credit limit, deducts balance, and confirms authorization.

### 3. Context Class (`Order`)
`Order` acts like a shopping cart at checkout. It tracks how much you owe (`totalCost`) and whether the order is paid (`isClosed`), and simply hands the chosen `PayStrategy` the bill to settle.
- Holds state (`totalCost`, `isClosed`) and strategy pointer (`PayStrategy strategy`).
- Executes checkout via delegation:
  ```java
  public boolean processOrder() {
      strategy.collectPaymentDetails();
      if (strategy.pay(totalCost)) {
          this.isClosed = true;
          return true;
      }
      return false;
  }
  ```
- Exposes `setStrategy(PayStrategy)` allowing client code to switch payment methods dynamically.

### 4. Client Driver (`Main`)
Simulates a shopper at checkout trying PayPal, trying Credit Card, hitting a card limit error, and smoothly switching to PayPal to finish the purchase without recreating the order.
- Demonstrates 4 real-world scenarios:
  1. **Scenario 1**: Standard PayPal checkout.
  2. **Scenario 2**: Standard Credit Card checkout.
  3. **Scenario 3**: Insufficient credit limit failure handling.
  4. **Scenario 4**: Dynamic strategy swap (card payment fails $\rightarrow$ switches to PayPal $\rightarrow$ order successfully completed).

---

## 4. UML Class Diagram

*Based on Refactoring Guru's Strategy architecture and synchronized with this repository's Java implementation.*

```mermaid
classDiagram
    direction TB

    class PayStrategy {
        <<interface>>
        +collectPaymentDetails()* void
        +pay(int paymentAmount)* boolean
    }

    class PayByPayPal {
        -Map~String, String~ DATA_BASE$
        -String email
        -String password
        -boolean signedIn
        -int balance
        +PayByPayPal()
        +PayByPayPal(String email, String password)
        +PayByPayPal(String email, String password, int balance)
        +collectPaymentDetails() void
        +pay(int paymentAmount) boolean
        -verify() boolean
        +isSignedIn() boolean
        +getBalance() int
        +setCredentials(String email, String password) void
    }

    class PayByCreditCard {
        -CreditCard card
        +PayByCreditCard()
        +PayByCreditCard(CreditCard card)
        +PayByCreditCard(String number, String date, String cvv)
        +PayByCreditCard(String number, String date, String cvv, int initialBalance)
        +collectPaymentDetails() void
        +pay(int paymentAmount) boolean
        -cardIsValid() boolean
        +getCard() CreditCard
        +setCard(CreditCard card) void
    }

    class CreditCard {
        -String number
        -String date
        -String cvv
        -int amount
        +CreditCard(String number, String date, String cvv)
        +CreditCard(String number, String date, String cvv, int amount)
        +getNumber() String
        +getDate() String
        +getCvv() String
        +getAmount() int
        +setAmount(int amount) void
    }

    class Order {
        -int totalCost
        -boolean isClosed
        -PayStrategy strategy
        +Order()
        +Order(int totalCost)
        +setStrategy(PayStrategy strategy) void
        +getStrategy() PayStrategy
        +processOrder() boolean
        +processOrder(PayStrategy strategy) boolean
        +getTotalCost() int
        +setTotalCost(int totalCost) void
        +isClosed() boolean
        +setClosed(boolean isClosed) void
    }

    class Main {
        +main(String[] args)$ void
        -printScenario(int number, String title, String expectation)$ void
    }

    PayStrategy <|.. PayByPayPal : implements
    PayStrategy <|.. PayByCreditCard : implements
    PayByCreditCard o--> CreditCard : manages
    Order o--> PayStrategy : delegates to strategy
    Main ..> Order : creates & configures
    Main ..> PayStrategy : injects strategy
```

---

## 5. UML Sequence Diagram

Illustrating order processing and runtime strategy swapping:

```mermaid
sequenceDiagram
    autonumber
    actor Client as Main
    participant Order as :Order (Context)
    participant CC as :PayByCreditCard (Strategy A)
    participant PP as :PayByPayPal (Strategy B)

    Note over Client, CC: Scenario 1 & 2: Direct Execution
    Client->>Order: processOrder(payByCreditCard)
    Order->>CC: collectPaymentDetails()
    CC-->>Order: card validated
    Order->>CC: pay(2400)
    CC-->>Order: true (limit charged)
    Note over Order: order.isClosed = true
    Order-->>Client: true (Order Closed)

    Note over Client, PP: Scenario 4: Dynamic Runtime Strategy Swapping
    Client->>Order: setStrategy(lowCardStrategy)
    Client->>Order: processOrder()
    Order->>CC: collectPaymentDetails()
    Order->>CC: pay(3500)
    Note over CC: Limit $500 < $3500 -> declined
    CC-->>Order: false
    Order-->>Client: false (Order remains OPEN)

    Note over Client, PP: Client detects failure & hot-swaps strategy
    Client->>Order: setStrategy(backupPayPal)
    Client->>Order: processOrder()
    Order->>PP: collectPaymentDetails()
    PP-->>Order: credentials verified
    Order->>PP: pay(3500)
    PP-->>Order: true (balance debited)
    Note over Order: order.isClosed = true
    Order-->>Client: true (Order Closed)
```

---

## 6. Step-by-Step Dry Run Walkthrough

### Scenario 1: `order1.processOrder(payPal)` ($1,500 via PayPal)
1. **Invocation**: `Order.processOrder(payPal)` sets strategy and triggers execution.
2. **Step 1 (`collectPaymentDetails`)**:
   - `PayByPayPal.collectPaymentDetails()` checks `email = "amanda1985@email.com"`.
   - `verify()` checks `DATA_BASE` $\rightarrow$ match found $\rightarrow$ `signedIn = true`.
3. **Step 2 (`pay`)**:
   - `balance = 5000 >= 1500` $\rightarrow$ balance becomes `$3500`.
   - Output: `[PayByPayPal] Paid $1500 using PayPal.`.
4. **Step 3 (Context update)**:
   - `isClosed` set to `true`.
   - Output: `[Order] Order marked as COMPLETED and CLOSED.`.

---

### Scenario 2: `order2.processOrder(creditCard)` ($2,400 via Credit Card)
1. **Invocation**: `Order.processOrder(creditCard)` sets strategy and triggers execution.
2. **Step 1 (`collectPaymentDetails`)**:
   - `PayByCreditCard.collectPaymentDetails()` checks `card.getNumber()` and `card.getCvv()`.
   - `cardIsValid()` returns `true`.
3. **Step 2 (`pay`)**:
   - `card.getAmount() = 50000 >= 2400` $\rightarrow$ balance becomes `$47600`.
   - Output: `[PayByCreditCard] Charged $2400 to credit card...`.
4. **Step 3 (Context update)**:
   - `isClosed` set to `true`.

---

### Scenario 3: `order3.processOrder(lowCardStrategy)` ($8,000 on $500 Card)
1. **Invocation**: `order3` has total cost `$8000`.
2. **Step 1 (`collectPaymentDetails`)**: Card format is valid.
3. **Step 2 (`pay`)**:
   - Evaluates: `card.getAmount() (500) < paymentAmount (8000)` $\rightarrow$ **`declined`**.
   - Output: `[PayByCreditCard] Transaction declined: Insufficient credit limit. Current limit: $500, Charge: $8000`.
4. **Step 3 (Context update)**:
   - `pay()` returns `false`.
   - Output: `[Order] Order checkout FAILED. Order remains OPEN.`.

---

### Scenario 4: Dynamic Runtime Strategy Swapping
1. **Initial Attempt**:
   - `order4` set to `lowCardStrategy` ($500 limit for a $3,500 order).
   - Checkout fails; `order4.isClosed()` remains `false`.
2. **Strategy Hot-Swap**:
   - Client detects open status and creates `backupPayPal` ($10,000 balance).
   - Client calls `order4.setStrategy(backupPayPal)`.
3. **Re-execution**:
   - `order4.processOrder()` runs with the new strategy.
   - PayPal authenticates, debits $3,500, leaves $6,500.
   - `order4.isClosed()` transitions to `true`.

---

## 7. Build & Execution

### Compile
```powershell
javac *.java
```

### Run
```powershell
java Main
```

### Verified Console Output
```text
=================================================================
      Strategy Pattern Demonstration: E-Commerce Order Payment   
=================================================================

-----------------------------------------------------------------
  Scenario 1: Order Checkout via PayPal (Valid Credentials)
  Expected  : Order delegates to PayByPayPal -> Authenticates -> Deducts balance -> Closes order.
-----------------------------------------------------------------
[Order] Processing order for total amount: $1500
[PayByPayPal] Authenticating PayPal user: amanda1985@email.com
[PayByPayPal] Data verification successful. Signed in as: amanda1985@email.com
[PayByPayPal] Paid $1500 using PayPal.
[PayByPayPal] Remaining PayPal balance: $3500
[Order] Order marked as COMPLETED and CLOSED.

-----------------------------------------------------------------
  Scenario 2: Order Checkout via Credit Card (Valid Card & Sufficient Limit)
  Expected  : Order delegates to PayByCreditCard -> Validates CVV/Number -> Debits card -> Closes order.
-----------------------------------------------------------------
[Order] Processing order for total amount: $2400
[PayByCreditCard] Validating card details for card number ending in: 4444
[PayByCreditCard] Card validation successful (Card verified by issuer).
[PayByCreditCard] Charged $2400 to credit card (4111222233334444).
[PayByCreditCard] Remaining credit balance: $47600
[Order] Order marked as COMPLETED and CLOSED.

-----------------------------------------------------------------
  Scenario 3: Payment Failure: Insufficient Credit Limit
  Expected  : PayByCreditCard detects charge exceeds limit -> Declines payment -> Order remains OPEN.
-----------------------------------------------------------------
[Order] Processing order for total amount: $8000
[PayByCreditCard] Validating card details for card number ending in: 3333
[PayByCreditCard] Card validation successful (Card verified by issuer).
[PayByCreditCard] Transaction declined: Insufficient credit limit. Current limit: $500, Charge: $8000
[Order] Order checkout FAILED. Order remains OPEN.

-----------------------------------------------------------------
  Scenario 4: Dynamic Runtime Strategy Swapping (Credit Card -> PayPal Fallback)
  Expected  : Order fails on depleted card -> Client hot-swaps strategy to PayPal -> Order completes.
-----------------------------------------------------------------
[Step 1] Attempting payment using primary method (Credit Card)...
[Order] Processing order for total amount: $3500
[PayByCreditCard] Validating card details for card number ending in: 3333
[PayByCreditCard] Card validation successful (Card verified by issuer).
[PayByCreditCard] Transaction declined: Insufficient credit limit. Current limit: $500, Charge: $3500
[Order] Order checkout FAILED. Order remains OPEN.
[Main] Primary payment result: DECLINED

[Step 2] Customer selects alternative payment method (PayPal)...
[Order] Processing order for total amount: $3500
[PayByPayPal] Authenticating PayPal user: john.dev@amazon.eu
[PayByPayPal] Data verification successful. Signed in as: john.dev@amazon.eu
[PayByPayPal] Paid $3500 using PayPal.
[PayByPayPal] Remaining PayPal balance: $6500
[Order] Order marked as COMPLETED and CLOSED.
[Main] Alternative payment result: SUCCESS

=================================================================
      Strategy Demonstration Complete                            
=================================================================
```

---

## 8. Cross-Pattern References & Deep Comparison

### Strategy vs. Template Method vs. State

| Feature | **Strategy** | **Template Method** | **State** |
| :--- | :--- | :--- | :--- |
| **Primary Intent** | Encapsulate interchangeable algorithms and swap them at runtime. | Define invariant skeleton of an algorithm in a base class, letting subclasses override steps. | Alter an object's behavior when its internal state changes (finite state machine). |
| **Coupling / Mechanism** | **Composition**: Context delegates to an interface. | **Inheritance**: Subclasses extend an abstract class. | **Composition**: Context delegates to a state interface, but states can trigger transitions. |
| **Awareness** | Strategies are completely independent of each other and of the Context. | Subclasses depend directly on the abstract superclass. | States frequently know about other states and trigger transitions on the Context. |
| **Granularity** | Encapsulates the entire algorithm. | Breaks algorithm into fine-grained primitive steps. | Encapsulates state-dependent behaviors across multiple operations. |

### Related Pattern Implementations in This Repository

| Pattern | Category | Repo Project | Core Distinction from Strategy |
| :--- | :--- | :--- | :--- |
| **Template Method** | Behavioural | [`template-method-design-pattern/SocialNetwork/`](../../template-method-design-pattern/SocialNetwork/README.md) | **Inheritance over Composition**: Extends an abstract class to vary steps, whereas Strategy swaps whole algorithms via interfaces. |
| **Chain of Responsibility** | Behavioural | [`chain-of-responsibility-design-pattern/ComponentWithContextualHelp/`](../../chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) | **Relay Delegation**: Requests travel through a chain of handlers until one resolves it; Strategy directly delegates to one chosen handler. |
| **Observer** | Behavioural | [`observer-design-pattern/EventManager/`](../../observer-design-pattern/EventManager/README.md) | **1-to-many subscription**: Notifies multiple observers of state changes; Strategy implements a 1-to-1 algorithm delegation. |
| **Proxy** | Structural | [`proxy-design-pattern/YouTubeManager/`](../../../Structural/proxy-design-pattern/YouTubeManager/README.md) | **Surrogate / Access control**: Proxy controls access to or caches the real subject, implementing the identical service interface. |
| **Master Comparison Guide** | Architectural | [`docs/5_Pattern_Comparison_Composite_Decorator_CoR_Observer_Proxy.md`](../../../../docs/5_Pattern_Comparison_Composite_Decorator_CoR_Observer_Proxy.md) | Comprehensive 5-pattern comparative study with trade-offs and decision matrices. |
| **Strategy Overview** | Pattern Index | [`strategy-design-pattern/README.md`](../README.md) | Pattern-level anatomy, trade-offs, Strategy vs State vs Template Method, and project index. |
| **Final Exam Guide** | Exam Prep | [`assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md`](../../../../assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md) | Exam-ready Structural & Behavioural summary, confusion pairs, and worked problems. |
| **Comprehensive Tutorial** | Educational | [`docs/GoF_Design_Patterns_Restaurant_Tutorial.md`](../../../../docs/GoF_Design_Patterns_Restaurant_Tutorial.md) | Full 23-pattern tutorial with real-world analogies and code examples. |

### When to Use, Trade-offs & Exam Traps
- **Client Awareness Trade-off:** `Order` stays completely decoupled from PayPal/Credit Card specifics, but the **Client** (`Main`) must know which `PayStrategy` to instantiate and pass in.
- **Combining with Adapter:** When integrating a third-party gateway with an incompatible API (e.g., `EuroPayService`), wrap it in an **Adapter** that implements `PayStrategy` so `Order` remains unchanged.
