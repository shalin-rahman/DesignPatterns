# Refactoring Guru: SocialNetwork — Template Method Design Pattern

A clean, production-grade Java implementation of the **Template Method** behavioural design pattern based on Refactoring Guru's Social Network posting architecture.

> **Source:** [Refactoring Guru — Template Method](https://refactoring.guru/design-patterns/template-method)  
> **Category:** Behavioural Design Pattern — Behavioural patterns govern algorithms, control flows, and assignment of responsibilities between objects. The **Template Method** defines the skeleton of an algorithm in an abstract base class, fixing the overarching execution pipeline while allowing concrete subclasses to override specific primitive steps without changing the invariant algorithm structure.

---

## 1. Component Definitions

| Component | Pattern Role | File | Responsibility |
| :--- | :--- | :--- | :--- |
| **`Network`** | **Abstract Class (Algorithm Skeleton)** | [`Network.java`](Network.java) | Declares the invariant template method (`post(String message)`) marked `final` and specifies the abstract primitive steps (`logIn`, `sendData`, `logOut`). |
| **`Facebook`** | **Concrete Class** | [`Facebook.java`](Facebook.java) | Overrides primitive operations to authenticate against Facebook graph credentials, format payload, and terminate the Facebook session. |
| **`Twitter`** | **Concrete Class** | [`Twitter.java`](Twitter.java) | Overrides primitive operations to authenticate via OAuth tokens, enforce Twitter's 280-character post constraint, publish tweets, and revoke sessions. |
| **`Main`** | **Client Driver** | [`Main.java`](Main.java) | Orchestrates realistic execution scenarios (valid posting, authentication failures, and platform-specific constraints) to demonstrate invariant algorithm flow. |

---

## 2. Core Concepts & Short Understanding Notes

### Problem Statement (Short & Well-Explained)

> **Core Dilemma:** An application publishes updates across diverse social media networks (Facebook, Twitter/X). The high-level publishing protocol is invariant (`authenticate -> send payload -> terminate session`), but the concrete authentication handshakes, payload formatting, and session revocation mechanics differ per network.  
>  
> **Key Symptoms & Failure Modes:**  
> - **Duplicated Pipeline Logic (DRY Violation):** Manually repeating the login-post-logout sequence in every network class leads to copy-paste bloat and maintenance headaches whenever global audit logging or retry policies are introduced.  
> - **Security & Session Leaks:** If subclasses or caller code control step ordering, a failed login might still trigger data transmission, or a developer might omit logging out, leaving user sessions exposed.  
> - **Scattered Validation Rules:** Platform-specific constraints (e.g., Twitter's 280-character boundary) get mixed into the main publishing pipeline rather than isolated within modular primitive steps.  
>  
> **Root Cause:** Lack of an enforced, invariant algorithm skeleton that guarantees authentication and session cleanup while abstracting network-specific protocol implementations.

### Detailed Problem Context: Duplicate Workflow Skeletons Across Heterogeneous Providers
When an application publishes messages across diverse social platforms (Facebook, Twitter, LinkedIn, Slack), the macro-level publishing workflow is fundamentally identical across all networks:
1. **Authenticate**: Verify credentials, negotiate API tokens, or perform OAuth handshakes.
2. **Send Data**: Serialize message payload, enforce length/format constraints, and transmit to network endpoints.
3. **Clean Up / Log Out**: Terminate sessions, revoke tokens, and close sockets.

#### Why Naive Solutions Fail
- **Duplicated Workflows (Violates DRY)**: Copy-pasting the `logIn -> send -> logOut` sequence into every client or provider class creates redundant code. Updating the algorithm flow (e.g., adding telemetry or security audit logging) requires updating every provider.
- **Inconsistent Control Flow**: If subclasses or clients manage the order of execution manually, developers might forget to clean up sessions (`logOut()`), omit authentication validation, or transmit data without prior login.
- **Rigid Superclasses**: Defining concrete monolithic methods in base classes makes it impossible to adapt to network-specific authentication mechanics without polluting base logic with leaky `switch` or `instanceof` statements.

```
Macro Invariant Workflow (Template Method in Superclass):

             [post(message)]
                    │
            ┌───────▼───────┐
            │ logIn(u, p)   │  ◄── Overridden by Facebook / Twitter
            └───────┬───────┘
                    │
           [Is Authenticated?]
              ├── No ───▶ [Abort posting & return false]
              │
             Yes
              │
            ┌─▼─────────────┐
            │ sendData(msg) │  ◄── Overridden by Facebook / Twitter
            └─┬─────────────┘
              │
            ┌─▼─────────────┐
            │ logOut()      │  ◄── Overridden by Facebook / Twitter
            └───────────────┘
```

### Solution: Template Method Pattern
- **Invariant Skeleton**: The superclass defines `public final boolean post(String message)`. Because it is `final`, no subclass can break the execution ordering.
- **Pluggable Primitive Steps**: Primitive operations (`logIn`, `sendData`, `logOut`) are declared `abstract protected`. Each subclass provides its own custom implementation.
- **The Hollywood Principle**: *"Don't call us, we'll call you."* The base class controls when and how steps execute; subclasses simply supply the implementation for specific slots.

### Architectural Principles Applied
- **Hollywood Principle (Inversion of Control)**: The high-level module (`Network`) calls low-level modules (`Facebook`, `Twitter`), eliminating caller-callee inversion confusion.
- **Open/Closed Principle (OCP)**: Introducing a new network (e.g., `LinkedIn`, `Slack`, `Mastodon`) requires writing a new subclass without altering the base `Network` or existing provider code.
- **Single Responsibility Principle (SRP)**: The base class governs the execution protocol, while subclasses focus strictly on network-specific protocol handling.
- **Liskov Substitution Principle (LSP)**: Any `Network` subclass can be supplied wherever `Network` is expected and will execute cleanly without breaking client expectations.

---

## 3. Implementation Details as per Pattern

```
           ┌──────────────────────────────────────┐
           │          <<abstract>>                │
           │             Network                  │
           ├──────────────────────────────────────┤
           │ #userName: String                    │
           │ #password: String                    │
           ├──────────────────────────────────────┤
           │ +post(message: String): boolean [F]  │ ── Template Method
           │ #logIn(u: String, p: String): bool*  │ ── Primitive Step 1
           │ #sendData(data: byte[]): bool*       │ ── Primitive Step 2
           │ #logOut(): void*                     │ ── Primitive Step 3
           └──────────────────▲───────────────────┘
                              │
               ┌──────────────┴──────────────┐
               │                             │
    ┌──────────────────────┐      ┌──────────────────────┐
    │       Facebook       │      │       Twitter        │
    ├──────────────────────┤      ├──────────────────────┤
    │ +Facebook(...)       │      │ +Twitter(...)        │
    │ #logIn(...): bool    │      │ #logIn(...): bool    │
    │ #sendData(...): bool │      │ #sendData(...): bool │
    │ #logOut(): void      │      │ #logOut(): void      │
    └──────────────────────┘      └──────────────────────┘
```

### 1. Abstract Base Class (`Network`)
- **Template Method**:
  ```java
  public final boolean post(String message) {
      if (logIn(this.userName, this.password)) {
          byte[] data = (message != null) ? message.getBytes(StandardCharsets.UTF_8) : new byte[0];
          boolean result = sendData(data);
          logOut();
          return result;
      }
      System.out.println("[" + getClass().getSimpleName() + "] Authentication failed! Posting aborted.");
      return false;
  }
  ```
- **Guaranteed Cleanup**: Ensures that `sendData` only runs if `logIn` yields `true`, and `logOut()` is invoked cleanly upon transmission.

### 2. Concrete Classes (`Facebook`, `Twitter`)
- **`Facebook`**:
  - `logIn()` validates credential length, masks passwords, and connects to the Facebook Graph API gateway.
  - `sendData()` packages the payload according to Graph API timeline conventions.
  - `logOut()` releases session state.
- **`Twitter`**:
  - `logIn()` validates OAuth credentials and negotiates a TLS handshake.
  - `sendData()` checks Twitter's 280-character boundary; if exceeded, rejects publication cleanly.
  - `logOut()` revokes API session tokens.

### 3. Client Driver (`Main`)
- Dispatches requests polymorphically via `Network` references:
  1. **Facebook Posting**: Valid credentials $\rightarrow$ complete workflow.
  2. **Twitter Posting**: Valid credentials $\rightarrow$ complete workflow.
  3. **Failed Authentication**: Invalid credentials $\rightarrow$ early abort in template method.
  4. **Constraint Rejection**: Tweet $>280$ characters $\rightarrow$ `logIn` succeeds, `sendData` rejects, `logOut` still runs cleanly.

---

## 4. UML Class Diagram

*Based on Refactoring Guru's Template Method architecture and synchronized with this repository's Java implementation.*

```mermaid
classDiagram
    direction TB

    class Network {
        <<abstract>>
        #String userName
        #String password
        +Network()
        +Network(String userName, String password)
        +post(String message) boolean
        #logIn(String userName, String password)* boolean
        #sendData(byte[] data)* boolean
        #logOut()* void
        +getUserName() String
        +getPassword() String
        +setUserName(String userName) void
        +setPassword(String password) void
    }

    class Facebook {
        +Facebook(String userName, String password)
        #logIn(String userName, String password) boolean
        #sendData(byte[] data) boolean
        #logOut() void
        -simulateNetworkLatency() void
    }

    class Twitter {
        +Twitter(String userName, String password)
        #logIn(String userName, String password) boolean
        #sendData(byte[] data) boolean
        #logOut() void
        -simulateNetworkLatency() void
    }

    class Main {
        +main(String[] args)$ void
        -printScenario(int number, String title, String expectation)$ void
    }

    Network <|-- Facebook : extends
    Network <|-- Twitter : extends
    Main ..> Network : executes post()
```

---

## 5. UML Sequence Diagram

Illustrating the template method invocation sequence across successful, failed-auth, and constraint scenarios:

```mermaid
sequenceDiagram
    autonumber
    actor Client as Main
    participant Super as :Network (Template Method)
    participant FB as :Facebook
    participant TW as :Twitter

    Note over Client, FB: Scenario 1: Valid Facebook Post
    Client->>Super: post("Hello Facebook!")
    Super->>FB: logIn(userName, password)
    FB-->>Super: true (credentials valid)
    Super->>FB: sendData(byte[] data)
    FB-->>Super: true (posted to timeline)
    Super->>FB: logOut()
    Super-->>Client: true

    Note over Client, FB: Scenario 2: Failed Auth on Facebook
    Client->>Super: post("Unpublished message")
    Super->>FB: logIn("intruder_x", "12")
    FB-->>Super: false (password too short)
    Note over Super: Short-circuit: sendData & logOut are skipped
    Super-->>Client: false

    Note over Client, TW: Scenario 3: Twitter 280-char Overflow
    Client->>Super: post(290-char tweet)
    Super->>TW: logIn("verbose_writer", key)
    TW-->>Super: true (auth success)
    Super->>TW: sendData(290-char bytes)
    Note over TW: Validates length > 280 -> fails
    TW-->>Super: false
    Super->>TW: logOut()
    Super-->>Client: false
```

---

## 6. Step-by-Step Dry Run Walkthrough

### Scenario 1: `facebook.post("Hello Facebook!...")` (Valid Workflow)
1. **Invocation**: `Main` calls `facebook.post(message)`.
2. **Template Step 1 (`logIn`)**:
   - `Facebook.logIn("john_doe", "p@ssword123")` runs.
   - Evaluates: `password.length() >= 4` $\rightarrow$ **`true`**.
   - Output: `[Facebook] LogIn success on Facebook API gateway.`.
3. **Template Step 2 (`sendData`)**:
   - `Facebook.sendData(data)` runs.
   - Output: `[Facebook] Message: "Hello Facebook!..." was posted successfully on Facebook timeline.`.
   - Returns: `true`.
4. **Template Step 3 (`logOut`)**:
   - `Facebook.logOut()` runs.
   - Output: `[Facebook] User: 'john_doe' was logged out from Facebook session.`.
5. **Result**: `post()` returns `true`.

---

### Scenario 2: `invalidFacebook.post(...)` (Failed Auth Abort)
1. **Invocation**: `Main` calls `invalidFacebook.post(...)` with password `"12"`.
2. **Template Step 1 (`logIn`)**:
   - `Facebook.logIn("intruder_x", "12")` runs.
   - Evaluates: `password.length() < 4` $\rightarrow$ **`false`**.
   - Output: `[Facebook] Login failed: Password too short or invalid.`.
3. **Early Abort**:
   - Template method detects `logIn == false`.
   - Output: `[Facebook] Authentication failed! Posting aborted.`.
   - `sendData()` and `logOut()` are **never** executed.
4. **Result**: `post()` returns `false`.

---

### Scenario 3: `longTweetUser.post(...)` (Primitive Step Constraint Failure)
1. **Invocation**: `Main` calls `twitter.post(...)` with 290 character string.
2. **Template Step 1 (`logIn`)**:
   - `Twitter.logIn(...)` runs $\rightarrow$ returns `true`.
3. **Template Step 2 (`sendData`)**:
   - `Twitter.sendData(...)` evaluates `content.length() > 280` $\rightarrow$ **`true`**.
   - Output: `[Twitter] Error: Tweet exceeds 280 characters (290 chars).`.
   - Returns: `false`.
4. **Template Step 3 (`logOut`)**:
   - Invariant workflow continues to ensure cleanup $\rightarrow$ `Twitter.logOut()` runs.
5. **Result**: `post()` returns `false`.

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
   Template Method Pattern Demonstration: Social Network Posting
=================================================================

-----------------------------------------------------------------
  Scenario 1: Post to Facebook (Valid Credentials)
  Expected  : Template executes: Facebook.logIn -> Facebook.sendData -> Facebook.logOut
-----------------------------------------------------------------

[Facebook] Checking user credentials...
[Facebook] Username: john_doe
[Facebook] Password: ***********
[Facebook] Connecting to Graph API .... Connected.
[Facebook] LogIn success on Facebook API gateway.
[Facebook] Formatting graph API post payload...
[Facebook] Message: "Hello Facebook! Learning Design Patterns from Refactoring Guru." was posted successfully on Facebook timeline.
[Facebook] User: 'john_doe' was logged out from Facebook session.

-----------------------------------------------------------------
  Scenario 2: Post to Twitter (Valid Credentials)
  Expected  : Template executes: Twitter.logIn -> Twitter.sendData -> Twitter.logOut
-----------------------------------------------------------------

[Twitter] Authenticating via OAuth 2.0 / API key...
[Twitter] Handle: @john_dev
[Twitter] Token/Secret: ****************
[Twitter] Negotiating TLS handshake .... Handshake established.
[Twitter] LogIn success: OAuth token verified for Twitter endpoints.
[Twitter] Sending tweet payload to Twitter v2 REST API...
[Twitter] Tweet: "Mastering Template Method pattern in Java! Skeleton defined in superclass, steps in subclasses." was published successfully to @ john_dev's feed.
[Twitter] User: '@john_dev' session revoked and disconnected.

-----------------------------------------------------------------
  Scenario 3: Failed Login Attempt on Facebook
  Expected  : Authentication fails -> Template method aborts immediately without sending data or logging out.
-----------------------------------------------------------------

[Facebook] Checking user credentials...
[Facebook] Username: intruder_x
[Facebook] Password: **
[Facebook] Login failed: Password too short or invalid.
[Facebook] Authentication failed! Posting aborted.
[Main] Post operation result: FAILED AS EXPECTED

-----------------------------------------------------------------
  Scenario 4: Twitter Post Exceeding Character Limit
  Expected  : logIn succeeds -> sendData() catches 280-char overflow -> logOut runs reliably.
-----------------------------------------------------------------

[Twitter] Authenticating via OAuth 2.0 / API key...
[Twitter] Handle: @verbose_writer
[Twitter] Token/Secret: ***************
[Twitter] Negotiating TLS handshake .... Handshake established.
[Twitter] LogIn success: OAuth token verified for Twitter endpoints.
[Twitter] Error: Tweet exceeds 280 characters (290 chars).
[Twitter] User: '@verbose_writer' session revoked and disconnected.

=================================================================
   Template Method Demonstration Complete
=================================================================
```

---

## 8. Cross-Pattern References & Deep Comparison

### Template Method vs. Strategy vs. Chain of Responsibility

| Feature | **Template Method** | **Strategy** | **Chain of Responsibility** |
| :--- | :--- | :--- | :--- |
| **Mechanism** | **Inheritance (Class level)**: Extends abstract class and overrides primitive methods. | **Composition (Object level)**: Context delegates an entire task to an interchangeable strategy object. | **Relay Delegation (Chain level)**: Request is passed sequentially down a linked chain until a handler accepts it. |
| **Algorithm Scope** | Defines skeleton of an algorithm; subclasses only tweak individual steps. | Encapsulates the entire algorithm inside separate interchangeable strategy objects. | Handlers can either process the request or forward it along the chain. |
| **Coupling** | Static compile-time binding via subclassing. | Dynamic runtime binding via interface composition. | Dynamic loose runtime binding along parent/child successor references. |
| **Runtime Swapping** | Cannot swap individual steps at runtime once instantiated. | Easily swapped at runtime by setting a new strategy instance on the context (`setStrategy()`). | Handlers and links can be reorganized dynamically. |

### Related Pattern Implementations in This Repository

| Pattern | Category | Repo Project | Core Distinction from Template Method |
| :--- | :--- | :--- | :--- |
| **Strategy** | Behavioural | [`strategy-design-pattern/OrderPayment/`](../../strategy-design-pattern/OrderPayment/README.md) | **Composition over Inheritance**: Swaps complete algorithms at runtime via interfaces, whereas Template Method relies on superclass inheritance. |
| **Chain of Responsibility** | Behavioural | [`chain-of-responsibility-design-pattern/ComponentWithContextualHelp/`](../../chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) | **Sequential propagation**: Requests pass through a handler chain until handled; Template Method executes a fixed step pipeline. |
| **Observer** | Behavioural | [`observer-design-pattern/EventManager/`](../../observer-design-pattern/EventManager/README.md) | **1-to-many event notification**: Dispatches updates to registered listeners without orchestrating algorithmic workflow steps. |
| **Proxy** | Structural | [`proxy-design-pattern/YouTubeManager/`](../../../Structural/proxy-design-pattern/YouTubeManager/README.md) | **Access control / Caching**: Surrogate wraps the real service to intercept calls rather than providing algorithm steps. |
| **Template Method Overview** | Pattern Index | [`template-method-design-pattern/README.md`](../README.md) | Pattern-level anatomy, hooks, trade-offs, and index of all Template Method implementations. |
| **Final Exam Guide** | Exam Prep | [`assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md`](../../../../assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md) | Exam-ready Structural & Behavioural summary, confusion pairs, and worked problems. |
| **Comprehensive Tutorial** | Educational | [`docs/GoF_Design_Patterns_Restaurant_Tutorial.md`](../../../../docs/GoF_Design_Patterns_Restaurant_Tutorial.md) | Full 23-pattern tutorial with real-world analogies and code examples. |

### When to Use, Trade-offs & Exam Traps
- **Session Lifecycle Guarantee:** `Network.post()` guarantees `logOut()` executes after `sendData()` even if posting fails validation (e.g., Twitter's 280-character limit), preventing dangling authenticated sessions.
- **Trade-offs:** Centralizes the publish workflow cleanly, but couples `Facebook` and `Twitter` to `Network` via inheritance; if authentication or transport strategies ever need independent runtime mixing, refactor those steps into **Strategy** objects.
