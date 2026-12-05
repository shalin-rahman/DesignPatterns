# MITE 435: Software Design Patterns — Final Exam Guide
# Structural & Behavioural Design Patterns (Exam-Ready Guide, Problems & Solutions)

Course Teacher: **Md Saeed Siddik**, Assistant Professor, IIT, University of Dhaka  
Primary Source: GoF (*Design Patterns: Elements of Reusable Object-Oriented Software*); Refactoring.Guru  
Scope: **Structural** (`Adapter`, `Composite`, `Decorator`, `Proxy`) & **Behavioural** (`Chain of Responsibility`, `Observer`, `Strategy`, `Template Method`)

> **Note:** Part 6 (*Behavioural Design Patterns*) previously in [4_Design_Patterns.md](4_Design_Patterns.md) has been moved and expanded into this Final Exam guide.

---

## 1. Final Exam Scope & Repo Map

| Category | Pattern | Intent (1-Line Exam Hook) | Repo Implementation |
| :--- | :--- | :--- | :--- |
| **Structural** | **Adapter** | Convert an incompatible interface into the interface the client expects. | [adapter-design-pattern](../../sdp_lab_patterns/Structural/adapter-design-pattern/README.md) |
| **Structural** | **Composite** | Compose objects into tree structures so clients treat leaves and containers uniformly. | [composite-design-pattern](../../sdp_lab_patterns/Structural/composite-design-pattern/README.md) |
| **Structural** | **Decorator** | Attach additional responsibilities to an object dynamically via recursive wrapping. | [decorator-design-pattern](../../sdp_lab_patterns/Structural/decorator-design-pattern/README.md) |
| **Structural** | **Proxy** | Provide a surrogate/placeholder to control access, cache, or lazy-load a real subject. | [proxy-design-pattern](../../sdp_lab_patterns/Structural/proxy-design-pattern/YouTubeManager/README.md) |
| **Behavioural** | **Chain of Responsibility** | Pass a request along a chain of handlers until one handles it or falls back. | [ComponentWithContextualHelp](../../sdp_lab_patterns/Behavioural/chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) |
| **Behavioural** | **Observer** | Define a one-to-many subscription so dependents are notified automatically on state change. | [EventManager](../../sdp_lab_patterns/Behavioural/observer-design-pattern/EventManager/README.md) · [StockMonitoring](../../sdp_lab_patterns/Behavioural/observer-design-pattern/StockMonitoring/README.md) |
| **Behavioural** | **Strategy** | Encapsulate interchangeable algorithms behind a common interface and swap at runtime. | [Navigator](../../sdp_lab_patterns/Behavioural/strategy-design-pattern/Navigator/README.md) · [OrderPayment](../../sdp_lab_patterns/Behavioural/strategy-design-pattern/OrderPayment/README.md) |
| **Behavioural** | **Template Method** | Define the `final` skeleton of an algorithm in a superclass; subclasses override specific steps. | [DataMiner](../../sdp_lab_patterns/Behavioural/template-method-design-pattern/DataMiner/README.md) · [SocialNetwork](../../sdp_lab_patterns/Behavioural/template-method-design-pattern/SocialNetwork/README.md) |

---

## 2. Structural Design Patterns

*Focus: How classes and objects are composed to form larger structures while keeping interfaces clean, flexible, and decoupled.*

### 2.1 Adapter (`adapter-design-pattern`)
* **Problem:** `Checkout` expects `PaymentProcessor.pay(double amount)`, but third-party providers (`LegacyBankGateway`, `QuickPaySDK`, `EuroPayService`) expose incompatible method signatures, parameter types, or currencies.
* **Solution:** Create an **Object Adapter** (`LegacyBankAdapter`, `QuickPayAdapter`, `EuroPayAdapter`) implementing `PaymentProcessor` and wrapping an instance of the Adaptee via composition.
* **Participants:**
  * **Target (`PaymentProcessor`):** Interface expected by the client (`Checkout`).
  * **Adaptee (`LegacyBankGateway`, `QuickPaySDK`, `EuroPayService`):** Existing incompatible class/SDK.
  * **Adapter (`LegacyBankAdapter`, `QuickPayAdapter`, `EuroPayAdapter`):** Implements Target, holds Adaptee, translates calls/units/data.
  * **Client (`Checkout`, `Main`):** Talks only to `PaymentProcessor`.

```mermaid
classDiagram
    class PaymentProcessor {
        <<interface>>
        +pay(amount: double)
    }
    class Checkout {
        -processor: PaymentProcessor
        +processOrder(amount: double)
    }
    class LegacyBankAdapter {
        -gateway: LegacyBankGateway
        +pay(amount: double)
    }
    class LegacyBankGateway {
        +makeTransaction(cents: int)
    }
    Checkout --> PaymentProcessor
    PaymentProcessor <|.. LegacyBankAdapter
    LegacyBankAdapter --> LegacyBankGateway : wraps
```

* **Exam Traps:**
  * **Adapter vs Decorator:** Adapter **changes** the interface to make incompatible things work together; Decorator **keeps** the same interface and adds behaviour.
  * **Object Adapter (Composition) vs Class Adapter (Multiple Inheritance):** Java uses Object Adapter because classes cannot extend multiple concrete classes.

---

### 2.2 Composite (`composite-design-pattern`)
* **Problem:** A file system contains both `File` (leaf) and `Folder` (container of files and nested folders). Writing `if (item instanceof Folder)` everywhere in client code violates OCP and breaks recursive traversal.
* **Solution:** Define a common `Component` interface (`IFileSystemItem`) implemented by both `File` (Leaf) and `Folder` (Composite). `Folder` delegates `getSize()` / `display()` recursively to its `List<IFileSystemItem>` children.
* **Participants:**
  * **Component (`IFileSystemItem`):** Common operations for both leaves and containers.
  * **Leaf (`File`):** Terminal node with no children; performs actual work.
  * **Composite (`Folder`):** Stores child `IFileSystemItem` references, implements `add`/`remove`, and aggregates child results recursively.

```mermaid
classDiagram
    class IFileSystemItem {
        <<interface>>
        +getSize() long
        +display(indent: String)
    }
    class File {
        -name: String
        -size: long
        +getSize() long
        +display(indent: String)
    }
    class Folder {
        -name: String
        -children: List~IFileSystemItem~
        +add(item: IFileSystemItem)
        +getSize() long
        +display(indent: String)
    }
    IFileSystemItem <|.. File
    IFileSystemItem <|.. Folder
    Folder o--> "*" IFileSystemItem : children
```

* **Exam Traps:**
  * **Safety vs Transparency:** Putting `add()/remove()` on `IFileSystemItem` is *transparent* (client treats everything identically, but `File` must throw `UnsupportedOperationException`); putting `add()/remove()` only on `Folder` is *type-safe*.

---

### 2.3 Decorator (`decorator-design-pattern`)
* **Problem:** A `FileDataSource` needs optional combinations of encryption and compression (`EncryptionDecorator`, `CompressionDecorator`). Using inheritance (`EncryptedCompressedFileDataSource`, `CompressedEncryptedFileDataSource`, ...) causes **class explosion**.
* **Solution:** Wrap `FileDataSource` inside layers of decorators that all implement the same `DataSource` interface and inherit from abstract `DataSourceDecorator` (`wrappee: DataSource`).
* **Execution Order (Stack Trace):** Calling `writeData()` on `CompressionDecorator(EncryptionDecorator(FileDataSource))` runs Compression -> Encryption -> File write; calling `readData()` unwinds in reverse: File read -> Decryption -> Decompression.

```mermaid
classDiagram
    class DataSource {
        <<interface>>
        +writeData(data: String)
        +readData() String
    }
    class FileDataSource {
        +writeData(data: String)
        +readData() String
    }
    class DataSourceDecorator {
        <<abstract>>
        #wrappee: DataSource
        +writeData(data: String)
        +readData() String
    }
    class EncryptionDecorator {
        +writeData(data: String)
        +readData() String
    }
    class CompressionDecorator {
        +writeData(data: String)
        +readData() String
    }
    DataSource <|.. FileDataSource
    DataSource <|.. DataSourceDecorator
    DataSourceDecorator o--> DataSource : wrappee
    DataSourceDecorator <|-- EncryptionDecorator
    DataSourceDecorator <|-- CompressionDecorator
```

---

### 2.4 Proxy (`proxy-design-pattern/YouTubeManager`)
* **Problem:** `ThirdPartyYouTubeClass` makes expensive network calls on `listVideos()` and `getVideoInfo(id)`. Calling it repeatedly slows down `YouTubeManager` and wastes bandwidth.
* **Solution:** Introduce `YouTubeCacheProxy` implementing the **same** `ThirdPartyYouTubeLib` interface. It caches `popularVideos` and `videoCache`, delegating to `ThirdPartyYouTubeClass` only on cache miss (plus optional lazy initialization / access control / logging).
* **Common Proxy Types (Exam Must-Know):**
  1. **Caching Proxy:** Caches expensive results (`YouTubeCacheProxy`).
  2. **Virtual Proxy:** Delays expensive object creation until first use (lazy loading).
  3. **Protection Proxy:** Checks caller permissions before forwarding (`StockFeedProxy` with `UserType`).
  4. **Remote Proxy:** Represents an object in another address space.
  5. **Logging / Smart Reference Proxy:** Logs calls or manages reference counts.

---

## 3. Behavioural Design Patterns

*Focus: Algorithms and the assignment of responsibilities/communication between objects.*

### 3.1 Chain of Responsibility (`ComponentWithContextualHelp`)
* **Problem Statement:** In a hierarchical GUI, pressing `F1` on any widget (`Button`, `Dialog`, `Panel`, `Window`) should show the most specific help available. Coupling leaf widgets to all parent containers or writing `instanceof` chains breaks reusability.
* **Solution:** Define a common `Handler` interface (`ComponentWithContextualHelp.showHelp()`) and a base `Component` holding a `container` successor link (`Container` extends `Component`). Each handler displays local help if present or forwards upward (`super.showHelp()`) until `Window` acts as the guaranteed fallback.
* **Exam Traps:**
  * **CoR vs Composite:** Both often share a tree structure (`Panel` inside `Dialog` inside `Window`), *but* **Composite** aggregates results across *all* children top-down (`Folder.getSize()`), whereas **CoR** passes a single request *upward/sequentially* until *one* handler handles it.

---

### 3.2 Observer (`EventManager` & `StockMonitoring`)
* **Problem:** An `Editor` performs actions (`open`, `save`) and multiple independent subsystems (`EmailNotificationListener`, `LogOpenListener`) need to react without `Editor` hardcoding them. Similarly, in `StockMonitoring`, `PriceTracker` notifies `Dashboard` and `PriceAlert` whenever `MarketData` updates.
* **Solution:** Subject (`EventManager` / `PriceTracker`) maintains a subscription list (`Map<String, List<EventListener>>` or `List<StockObserver>`) with `subscribe`/`unsubscribe`/`notify`. Concrete observers implement `EventListener.update(eventType, file)` or `StockObserver.update(MarketData)`.
* **Push vs Pull Model:**
  * **Push:** Subject sends detailed payload directly in `update(data)` (e.g., `MarketData` or `eventType + file`).
  * **Pull:** Subject sends only `this` reference; observer queries what it needs.

```mermaid
classDiagram
    class EventManager {
        -listeners: Map~String, List~EventListener~~
        +subscribe(eventType, listener)
        +unsubscribe(eventType, listener)
        +notify(eventType, file)
    }
    class EventListener {
        <<interface>>
        +update(eventType: String, file: File)
    }
    class EmailNotificationListener {
        +update(eventType: String, file: File)
    }
    class LogOpenListener {
        +update(eventType: String, file: File)
    }
    EventManager o--> "*" EventListener
    EventListener <|.. EmailNotificationListener
    EventListener <|.. LogOpenListener
```

---

### 3.3 Strategy (`Navigator` & `OrderPayment`)
* **Problem Statement:** A `Navigator` app supports driving, walking, public transit, and cycling routes (`RoadStrategy`, `WalkingStrategy`, `PublicTransportStrategy`, `CyclistStrategy`). Similarly, `Order` supports `PayByPayPal` and `PayByCreditCard`. Hardcoding all algorithms inside `Navigator` or `Order` via `if/else` creates a God Class, violates OCP, and prevents runtime mode switching.
* **Solution:** Extract each algorithm into a standalone class implementing `RouteStrategy` (`buildRoute(A, B)`) or `PayStrategy`. The Context (`Navigator` / `Order`) holds a strategy reference via **composition** and delegates work, allowing runtime swaps via `setRouteStrategy(...)`.

---

### 3.4 Template Method (`DataMiner` & `SocialNetwork`)
* **Problem Statement:** Processing `.doc`, `.csv`, and `.pdf` files shares an identical macro pipeline (`open -> extract -> parse -> analyze -> report -> close`), while low-level extraction and parsing differ per format. Likewise, `SocialNetwork` (`Facebook`, `Twitter`) shares `post(message)` (`logIn -> sendData -> logOut`). Copy-pasting the pipeline violates DRY and risks inconsistent steps or leaked file handles.
* **Solution:** Define a `final` template method (`public final Analysis mine(String path)` in `DataMiner`, `public boolean post(String message)` in `Network`) that fixes the step order and calls `abstract` primitive operations (`extractData`, `parseData` / `logIn`, `sendData`, `logOut`) and optional **hooks** (default no-op methods subclasses may override).
* **Hollywood Principle:** *"Don't call us, we'll call you."* — The superclass (`DataMiner` / `Network`) controls the execution flow and invokes subclass methods.

---

## 4. High-Yield Comparison Matrices (Exam Cheat Sheet)

### 4.1 Structural Patterns Comparison
| Feature | Adapter | Composite | Decorator | Proxy |
| :--- | :--- | :--- | :--- | :--- |
| **Interface Change?** | **Yes** (incompatible -> Target) | No (uniform tree interface) | No (same interface) | No (same interface) |
| **Intent** | Make incompatible interfaces work together | Treat single objects & trees uniformly | Add/stack dynamic behaviours at runtime | Control access, cache, or lazy-load |
| **Wrapping Cardinality** | 1-to-1 (Adapter wraps Adaptee) | 1-to-Many (Composite holds children) | 1-to-1 recursive chain (`w(w(obj))`) | 1-to-1 (Proxy manages RealSubject) |
| **Who creates the target?** | Usually passed by client | Client builds tree via `add()` | Client composes stack (`new A(new B(c))`) | Often created/managed by Proxy itself |

### 4.2 Behavioural Patterns Comparison
| Feature | Chain of Responsibility | Observer | Strategy | Template Method |
| :--- | :--- | :--- | :--- | :--- |
| **Mechanism** | Linked handler relay | 1-to-Many publish/subscribe | Composition (`has-a` interface) | Inheritance (`extends`) |
| **Control Flow** | Sequential until first match/fallback | Broadcast to all subscribed listeners | Direct delegation to 1 active algorithm | Fixed `final` skeleton in superclass |
| **Runtime Swap** | Rewire chain links | `subscribe()` / `unsubscribe()` dynamically | `setStrategy()` at runtime | Fixed at subclass instantiation |
| **Granularity** | Request handling pipeline | Event-driven state notifications | Entire interchangeable algorithm | Individual steps within a fixed algorithm |

### 4.3 Classic Exam Confusion Pairs
1. **Decorator vs Proxy:** Both implement the same interface and wrap another object. **Decorator** adds *layered user-facing responsibilities* (compress + encrypt) composed by the client; **Proxy** controls *access/lifecycle/caching* to the real subject (`YouTubeCacheProxy`, `StockFeedProxy`), often instantiating or shielding it.
2. **Strategy vs Template Method:** Both vary algorithms. **Strategy** uses **composition** to swap the *whole* algorithm at runtime (`Navigator.setRouteStrategy`); **Template Method** uses **inheritance** to vary *specific steps* while locking the overall skeleton (`final mine()`).
3. **CoR vs Observer:** **CoR** sends a request down a chain until **one** handler processes it (or it reaches fallback); **Observer** broadcasts an event to **all** subscribed listeners simultaneously.
4. **Adapter vs Proxy:** **Adapter** changes the interface of an existing class; **Proxy** preserves the exact same interface.

---

## 5. Final Exam Practice Problems & Worked Solutions

### Problem 1 — Pattern Selection & Justification (Scenario Analysis)
**Question:**
A university LMS needs to generate grade reports. Every report must follow the exact sequence:
`authenticateUser() -> fetchScores() -> formatBody() -> exportFile() -> logAudit()`.
- **Requirement A:** PDF and CSV exporters share `authenticateUser()`, `fetchScores()`, and `logAudit()`, but differ in `formatBody()` and `exportFile()`.
- **Requirement B:** Instructors can optionally add *watermarking*, *digital signing*, and *ZIP compression* in any combination before saving the exported file.
- **Requirement C:** Whenever a grade report is finalized, the *Student Portal*, *Email Notifier*, and *Analytics Dashboard* must all be updated automatically without modifying the report generator.

Identify the **three** design patterns (one per requirement), name the key participants in each, and explain why inheritance alone fails for Requirement B.

<details>
<summary><strong>Solution 1</strong></summary>

1. **Requirement A -> Template Method**
   * **Why:** The overall workflow order is invariant (`final generateReport()`), while specific steps (`formatBody()`, `exportFile()`) vary per output format.
   * **Participants:** `AbstractReportGenerator` (AbstractClass with `final generateReport()`), `PdfReportGenerator` & `CsvReportGenerator` (ConcreteClasses).
2. **Requirement B -> Decorator**
   * **Why:** Features (watermark, sign, zip) must be combined dynamically in arbitrary combinations and orders. Using inheritance alone would cause a **combinatorial class explosion** ($2^3 = 8$ subclasses, or more if order matters, e.g., `SignedZippedPdfReport`, `ZippedSignedPdfReport`).
   * **Participants:** `ReportExporter` (Component), `BaseFileExporter` (ConcreteComponent), `ExporterDecorator` (Base Decorator), `WatermarkDecorator`, `SignatureDecorator`, `ZipDecorator` (ConcreteDecorators).
3. **Requirement C -> Observer**
   * **Why:** One-to-many dependency where multiple independent listeners react to a single state change (`reportFinalized`) without coupling the publisher to concrete subscribers.
   * **Participants:** `ReportEventManager` (Subject), `ReportListener` (Observer interface), `StudentPortalListener`, `EmailNotifierListener`, `AnalyticsDashboardListener` (ConcreteObservers).

</details>

---

### Problem 2 — Decorator Stack Output Trace
**Question:**
Given the `decorator-design-pattern` setup in `sdp_lab_patterns/Structural/decorator-design-pattern/`:
```java
DataSource stack = new CompressionDecorator(
    new EncryptionDecorator(
        new FileDataSource("grades.dat")
    )
);
stack.writeData("A+");
String result = stack.readData();
```
1. Trace the exact order of execution during `stack.writeData("A+")`.
2. Trace the exact order of execution during `stack.readData()`.
3. What would break if `DataSourceDecorator` did **not** implement `DataSource`?

<details>
<summary><strong>Solution 2</strong></summary>

1. **`writeData("A+")` execution order (outer -> inner):**
   1. `CompressionDecorator.writeData("A+")` compresses `"A+"` -> calls `wrappee.writeData(compressed)`.
   2. `EncryptionDecorator.writeData(compressed)` encrypts `compressed` -> calls `wrappee.writeData(encrypted)`.
   3. `FileDataSource.writeData(encrypted)` writes raw `encrypted` bytes to `"grades.dat"`.
2. **`readData()` execution order (inner result unwinds outward):**
   1. `CompressionDecorator.readData()` calls `wrappee.readData()`.
   2. `EncryptionDecorator.readData()` calls `wrappee.readData()`.
   3. `FileDataSource.readData()` reads `encrypted` from `"grades.dat"` and returns it.
   4. `EncryptionDecorator.readData()` decrypts it and returns `compressed`.
   5. `CompressionDecorator.readData()` decompresses it and returns `"A+"`.
3. **If `DataSourceDecorator` did not implement `DataSource`:**
   Decorators could no longer wrap other decorators (only `FileDataSource`), destroying recursive composition and violating Liskov Substitution (clients expecting `DataSource` could not accept a decorated object).

</details>

---

### Problem 3 — Refactoring Problem: Removing `if/else` in Payment & Routing (Strategy + Adapter)
**Question:**
Inspect the anti-pattern below:
```java
public class CheckoutService {
    public void pay(String method, double amountUsd) {
        if (method.equals("PAYPAL")) {
            // PayPal logic
        } else if (method.equals("CARD")) {
            // Credit card logic
        } else if (method.equals("EURO_PAY")) {
            EuroPayService euro = new EuroPayService();
            euro.executeEuroPayment(amountUsd * 0.92); // incompatible API
        }
    }
}
```
1. Which SOLID principles does this violate?
2. Refactor this design using **Strategy** and **Adapter** together (list the interfaces and classes, and write the refactored `CheckoutService`).

<details>
<summary><strong>Solution 3</strong></summary>

1. **Violations:**
   * **Open/Closed Principle (OCP):** Adding a new payment gateway requires modifying `CheckoutService.pay()`.
   * **Single Responsibility Principle (SRP):** `CheckoutService` handles checkout orchestration, algorithm selection, and third-party currency/API translation.
   * **Dependency Inversion Principle (DIP):** High-level `CheckoutService` directly instantiates and depends on low-level `EuroPayService`.
2. **Refactored Design (Strategy + Adapter):**
   * `PayStrategy` / `PaymentProcessor` (Target + Strategy interface): `void pay(double amountUsd)`
   * `PayPalStrategy`, `CreditCardStrategy`: Concrete strategies.
   * `EuroPayAdapter implements PayStrategy`: Wraps `EuroPayService` (Adaptee) and converts `amountUsd` -> EUR before calling `euroPayService.executeEuroPayment(...)`.
   ```java
   public class CheckoutService {
       private PayStrategy strategy;

       public void setStrategy(PayStrategy strategy) {
           this.strategy = strategy;
       }

       public void pay(double amountUsd) {
           if (strategy == null) {
               throw new IllegalStateException("Payment strategy not set");
           }
           strategy.pay(amountUsd);
       }
   }
   ```

</details>

---

### Problem 4 — Composite + Chain of Responsibility (Tree Behavior Distinction)
**Question:**
In `sdp_lab_patterns/Structural/composite-design-pattern/` (`IFileSystemItem`, `File`, `Folder`) vs `sdp_lab_patterns/Behavioural/chain-of-responsibility-design-pattern/ComponentWithContextualHelp/` (`Component`, `Container`, `Panel`, `Dialog`, `Button`, `Window`):
1. Both designs form a tree of containers and leaves. Why is the File System a **Composite** while the Contextual Help UI is **Chain of Responsibility**?
2. Suppose `Button("Save")` has `tooltipText = null`, its parent `Panel` has `modalHelpText = null`, and its grandparent `Dialog` has `wikiPageURL = "https://help.app/save"`. Trace what happens when `saveButton.showHelp()` is called.

<details>
<summary><strong>Solution 4</strong></summary>

1. **Composite vs Chain of Responsibility:**
   * **Composite (`Folder.getSize()`):** Control flows **top-down** from parent to **all** children; every child participates and their results are **aggregated** (summed).
   * **Chain of Responsibility (`Button.showHelp()`):** Control flows **bottom-up** (child -> `container`) until the **first** handler that can satisfy the request handles it and **stops** propagation.
2. **Trace for `saveButton.showHelp()`:**
   1. `Button.showHelp()` checks `tooltipText` -> `null` -> delegates to `super.showHelp()` -> calls `container.showHelp()` (`Panel`).
   2. `Panel.showHelp()` checks `modalHelpText` -> `null` -> delegates to `super.showHelp()` -> calls `container.showHelp()` (`Dialog`).
   3. `Dialog.showHelp()` finds `wikiPageURL != null` -> opens `"https://help.app/save"` and **stops** (does not forward to `Window`).

</details>

---

### Problem 5 — Proxy + Observer Integration (`StockMonitoring`)
**Question:**
In `sdp_lab_patterns/Behavioural/observer-design-pattern/StockMonitoring/`, the system includes `StockFeed`, `RealStockFeed`, `StockFeedProxy`, `UserType`, `PriceTracker`, `StockObserver`, `Dashboard`, and `PriceAlert`.
1. Explain the role of **Proxy** alongside **Observer** in this architecture.
2. What type of Proxy is `StockFeedProxy` when it checks `UserType` before allowing access to `RealStockFeed`, and what happens if `RealStockFeed` is also lazy-loaded inside `StockFeedProxy`?

<details>
<summary><strong>Solution 5</strong></summary>

1. **Combined Role:**
   * **Observer (`PriceTracker` -> `Dashboard`, `PriceAlert`):** Decouples market price updates from UI/alert consumers so new alert channels can subscribe without changing `PriceTracker`.
   * **Proxy (`StockFeedProxy` implementing `StockFeed`):** Sits in front of `RealStockFeed` so clients interact with `StockFeed` uniformly while the proxy enforces access control or caching before hitting the real feed.
2. **Proxy Types:**
   * Checking `UserType` makes `StockFeedProxy` a **Protection Proxy** (access control).
   * Deferring `new RealStockFeed()` until the first authorized request also makes it a **Virtual Proxy** (lazy initialization).

</details>

---

### Problem 6 — Template Method & Hollywood Principle (`DataMiner` / `SocialNetwork`)
**Question:**
In `sdp_lab_patterns/Behavioural/template-method-design-pattern/DataMiner/`:
1. Why should `mine(String path)` in `DataMiner` be declared `final`?
2. Identify which methods in `DataMiner` are **fixed concrete steps**, **abstract primitive steps**, and **optional hooks**.
3. A developer suggests replacing `DataMiner` with **Strategy**. When is `DataMiner` better as **Template Method**, and when would **Strategy** be better?

<details>
<summary><strong>Solution 6</strong></summary>

1. **Why `final mine(String path)`:**
   Marking the template method `final` prevents subclasses (`DocDataMiner`, `CsvDataMiner`, `PdfDataMiner`) from overriding and breaking the invariant pipeline order (e.g., forgetting `closeFile()` and leaking file handles).
2. **Method Classification:**
   * **Fixed concrete steps:** `openFile()`, `analyzeData()`, `sendReport()`, `closeFile()` (shared across all formats).
   * **Abstract primitive steps:** `extractData()`, `parseData()` (must be implemented by every subclass).
   * **Hooks:** Optional concrete methods with empty/default implementations that subclasses *may* override to extend behaviour at specific points without altering the skeleton.
3. **Template Method vs Strategy:**
   * Keep **Template Method** when all formats share the exact same multi-step lifecycle and only 1–2 inner steps vary.
   * Switch to **Strategy** when you need to swap the entire mining/parsing algorithm dynamically at runtime on the same object, or combine parsing and analysis strategies independently without subclassing.

</details>
