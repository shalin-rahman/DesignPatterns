# MITE 435: Software Design Patterns — Final Exam Guide
# Structural & Behavioural Design Patterns (Exam-Ready Guide, Problems & Solutions)

Course Teacher: **Md Saeed Siddik**, Assistant Professor, IIT, University of Dhaka  
Primary Source: GoF (*Design Patterns: Elements of Reusable Object-Oriented Software*); Refactoring.Guru  
Scope: **Structural** (`Adapter`, `Composite`, `Decorator`, `Proxy`) & **Behavioural** (`Chain of Responsibility`, `Observer`, `Strategy`, `Template Method`)

> **Note:** Part 6 (*Behavioural Design Patterns*) previously in [4_Design_Patterns.md](4_Design_Patterns.md) has been moved and expanded into this Final Exam guide.  
> **Interactive Zoomable Diagrams:** Open [diagram_viewer.html](diagram_viewer.html) in a browser to pan, zoom (`+`/`-`/scroll), and fit all Structural & Behavioural UML diagrams.  
> **Full Practice Companion:** See [7_Final_Exam_Cheatsheet.md](7_Final_Exam_Cheatsheet.md) for the compact 1-page quick-revision cheatsheet.  
> **Confusion Pairs & Class Diagrams:** See [8_Pattern_Confusion_and_Class_Diagram_Guide.md](8_Pattern_Confusion_and_Class_Diagram_Guide.md) for 14 "why not X" pairs, diagram cards and side-by-side UML tables.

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

```mermaid
classDiagram
    class ThirdPartyYouTubeLib {
        <<interface>>
        +popularVideos() HashMap
        +getVideo(videoId: String) Video
    }
    class ThirdPartyYouTubeClass {
        +popularVideos() HashMap
        +getVideo(videoId: String) Video
    }
    class YouTubeCacheProxy {
        -youtubeService: ThirdPartyYouTubeLib
        -cachePopular: HashMap
        -cacheAll: HashMap
        +popularVideos() HashMap
        +getVideo(videoId: String) Video
    }
    class YouTubeManager {
        -api: ThirdPartyYouTubeLib
        +renderVideoPage(id: String)
        +renderPopularVideos()
    }
    ThirdPartyYouTubeLib <|.. ThirdPartyYouTubeClass
    ThirdPartyYouTubeLib <|.. YouTubeCacheProxy
    YouTubeCacheProxy --> ThirdPartyYouTubeLib : delegates
    YouTubeManager --> ThirdPartyYouTubeLib : uses
```

---

## 3. Behavioural Design Patterns

*Focus: Algorithms and the assignment of responsibilities/communication between objects.*

### 3.1 Chain of Responsibility (`ComponentWithContextualHelp`)
* **Problem:** In a hierarchical GUI, pressing `F1` on any widget (`Button`, `Dialog`, `Panel`, `Window`) should show the most specific help available. Coupling leaf widgets to all parent containers or writing `instanceof` chains breaks reusability.
* **Solution:** Define a common `Handler` interface (`ComponentWithContextualHelp.showHelp()`) and a base `Component` holding a `container` successor link (`Container` extends `Component`). Each handler displays local help if present or forwards upward (`super.showHelp()`) until `Window` acts as the guaranteed fallback.
* **Exam Traps:**
  * **CoR vs Composite:** Both often share a tree structure (`Panel` inside `Dialog` inside `Window`), *but* **Composite** aggregates results across *all* children top-down (`Folder.getSize()`), whereas **CoR** passes a single request *upward/sequentially* until *one* handler handles it.

```mermaid
classDiagram
    class ComponentWithContextualHelp {
        <<interface>>
        +showHelp()
    }
    class Component {
        <<abstract>>
        #container: Container
        +tooltipText: String
        +showHelp()
    }
    class Container {
        <<abstract>>
        #children: List~Component~
        +add(child: Component)
    }
    class Button { +showHelp() }
    class Panel { +showHelp() }
    class Dialog { +showHelp() }
    class Window { +showHelp() }
    ComponentWithContextualHelp <|.. Component
    Component <|-- Button
    Component <|-- Container
    Container <|-- Panel
    Container <|-- Dialog
    Container <|-- Window
    Component --> Container : container (successor)
```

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
* **Problem:** A `Navigator` app supports driving, walking, public transit, and cycling routes (`RoadStrategy`, `WalkingStrategy`, `PublicTransportStrategy`, `CyclistStrategy`). Similarly, `Order` supports `PayByPayPal` and `PayByCreditCard`. Hardcoding all algorithms inside `Navigator` or `Order` via `if/else` creates a God Class, violates OCP, and prevents runtime mode switching.
* **Solution:** Extract each algorithm into a standalone class implementing `RouteStrategy` (`buildRoute(A, B)`) or `PayStrategy`. The Context (`Navigator` / `Order`) holds a strategy reference via **composition** and delegates work, allowing runtime swaps via `setRouteStrategy(...)`.

```mermaid
classDiagram
    class Navigator {
        -routeStrategy: RouteStrategy
        +setRouteStrategy(strategy: RouteStrategy)
        +buildRoute(a: Point, b: Point) Route
    }
    class RouteStrategy {
        <<interface>>
        +buildRoute(a: Point, b: Point) Route
    }
    class RoadStrategy { +buildRoute(a: Point, b: Point) Route }
    class WalkingStrategy { +buildRoute(a: Point, b: Point) Route }
    class PublicTransportStrategy { +buildRoute(a: Point, b: Point) Route }
    class CyclistStrategy { +buildRoute(a: Point, b: Point) Route }
    Navigator --> RouteStrategy : delegates
    RouteStrategy <|.. RoadStrategy
    RouteStrategy <|.. WalkingStrategy
    RouteStrategy <|.. PublicTransportStrategy
    RouteStrategy <|.. CyclistStrategy
```

---

### 3.4 Template Method (`DataMiner` & `SocialNetwork`)
* **Problem:** Processing `.doc`, `.csv`, and `.pdf` files shares an identical macro pipeline (`open -> extract -> parse -> analyze -> report -> close`), while low-level extraction and parsing differ per format. Likewise, `SocialNetwork` (`Facebook`, `Twitter`) shares `post(message)` (`logIn -> sendData -> logOut`). Copy-pasting the pipeline violates DRY and risks inconsistent steps or leaked file handles.
* **Solution:** Define a `final` template method (`public final Analysis mine(String path)` in `DataMiner`, `public boolean post(String message)` in `Network`) that fixes the step order and calls `abstract` primitive operations (`extractData`, `parseData` / `logIn`, `sendData`, `logOut`) and optional **hooks** (default no-op methods subclasses may override).
* **Hollywood Principle:** *"Don't call us, we'll call you."* — The superclass (`DataMiner` / `Network`) controls the execution flow and invokes subclass methods.

```mermaid
classDiagram
    class DataMiner {
        <<abstract>>
        +mine(path: String) Analysis
        #openFile(path: String) File
        #extractData(file: File)* RawData
        #parseData(raw: RawData)* Data
        #analyzeData(data: Data) Analysis
        #sendReport(analysis: Analysis)
        #closeFile(file: File)
    }
    class DocDataMiner {
        #extractData(file: File) RawData
        #parseData(raw: RawData) Data
    }
    class CsvDataMiner {
        #extractData(file: File) RawData
        #parseData(raw: RawData) Data
    }
    class PdfDataMiner {
        #extractData(file: File) RawData
        #parseData(raw: RawData) Data
    }
    DataMiner <|-- DocDataMiner
    DataMiner <|-- CsvDataMiner
    DataMiner <|-- PdfDataMiner
```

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
5. **Composite vs Decorator (Similarities & Dissimilarities):**
   * *Similarities:* Both use recursive composition over a shared `Component` interface, treat simple and composed objects uniformly, and follow OCP.
   * *Dissimilarities:* **Composite** models a part-whole tree holding a **list** of children and aggregates results (`Folder.getSize()`); **Decorator** wraps **one** `wrappee` to layer extra responsibilities (`EncryptionDecorator`).
6. **Patterns Similar to Proxy (`Decorator` & `Adapter`):**
   * *Similarities:* All three are Structural wrappers that sit in front of an inner object and delegate calls.
   * *Dissimilarities:* **Proxy** keeps the same interface, often manages the real object's lifecycle (lazy load), and controls access; **Decorator** keeps the same interface, receives the wrappee from the client, and is meant for multi-layer stacking; **Adapter** changes the interface.
7. **Chain of Responsibility vs Decorator:** Both pass requests through linked objects sharing a common interface, *but* **CoR** stops at the **first** handler that resolves the request, whereas **Decorator** runs **every** wrapper layer.

### 4.4 Pattern Identification & Class Diagram Blueprint (Single & Multi-Pattern)

#### A. 3-Step Method for Any Exam Scenario (Especially Multi-Pattern)
1. **Split by Independent Requirement (Do NOT force 1 pattern on the whole story):**
   * Underline each separate problem in the prompt. Most long exam scenarios combine **2–3 patterns** (e.g., *fixed steps* = **Template Method** + *optional add-ons* = **Decorator** + *notify others* = **Observer**).
2. **Match Each Requirement Using the 2-Question Filter:**
   * **Is it about object structure/wrapping/interfaces?** -> **Structural**:
     * *Incompatible API/units?* -> **Adapter**
     * *Part-whole tree (item + container treated same)?* -> **Composite**
     * *Stackable optional add-ons at runtime?* -> **Decorator**
     * *Control access, cache, or lazy-load real object?* -> **Proxy**
   * **Is it about behaviour/algorithms/communication?** -> **Behavioural**:
     * *Pass request along handlers until 1 handles it?* -> **Chain of Responsibility**
     * *1 event notifies many subscribers automatically?* -> **Observer**
     * *Swap whole algorithm at runtime (`if/else` replacement)?* -> **Strategy**
     * *Fixed `final` step order, subclasses fill inner steps?* -> **Template Method**
3. **Draw the UML Using the 60-Second Skeleton + Plug Patterns Together:**
   * Replace generic participant names (`Target`, `Component`, `Strategy`, etc.) with the **exact nouns and method names from the scenario**.
   * When **multiple patterns** appear, connect them at a **shared interface** (see Part D below).

#### B. Quick Clue & Memory Table
| Pattern | Scenario Clue Words | Key Question to Confirm | Don't Confuse With |
| :--- | :--- | :--- | :--- |
| **Adapter** | *legacy, 3rd-party SDK, incompatible signature, convert units* | Does the wrapper **change** the interface? (**Yes**) | **Proxy** (keeps same interface) |
| **Composite** | *tree, hierarchy, folder/file, menu/submenu, recursive total* | Does container hold a **list** of the same interface? | **Decorator** (wraps **1** object) |
| **Decorator** | *optional features, add-ons, combinations, avoid subclass explosion* | Can client **stack** layers in any order? | **Composite** / **Proxy** |
| **Proxy** | *lazy load, heavy object, role/auth check, cache, remote* | Does it **control access/lifecycle** with same interface? | **Decorator** / **Adapter** |
| **Chain of Responsibility** | *approval levels, escalation, fallback, bubble up, first match* | Does it **stop** at the first handler that succeeds? | **Observer** (notifies **all**) / **Decorator** (runs **all**) |
| **Observer** | *subscribe/unsubscribe, notify all, dashboard/email/alert on change* | Is it **1-to-many** broadcast on state change? | **CoR** (1-by-1 until handled) |
| **Strategy** | *switch mode/payment/discount/route at runtime, remove `if/else`* | Can you **swap the whole algorithm** at runtime? | **Template Method** (fixed skeleton) |
| **Template Method** | *exact sequence, fixed pipeline, shared steps + varying steps* | Is the **outer order `final`** and inner steps overridden? | **Strategy** (composition, not inheritance) |

#### C. 60-Second Class Diagram Blueprints (Fill in Scenario Nouns)
* **Adapter:** `Client --> Target <<interface>>` | `Target <|.. Adapter` | `Adapter --> "1" Adaptee` *(Adapter has `-adaptee` field & translates method/units)*
* **Composite:** `Component <<interface>> <|.. Leaf` | `Component <|.. Composite` | `Composite o--> "0..*" Component` *(Composite has `add/remove` & loops over children)*
* **Decorator:** `Component <<interface>> <|.. ConcreteComponent` | `Component <|.. BaseDecorator` | `BaseDecorator o--> "1" Component` | `BaseDecorator <|-- ConcreteDecoratorA/B`
* **Proxy:** `Subject <<interface>> <|.. RealSubject` | `Subject <|.. Proxy` | `Proxy --> "0..1" RealSubject` *(Proxy checks role/cache/null before delegating)*
* **Chain of Responsibility:** `Handler <<abstract>>` (`#next: Handler`, `setNext()`, `handle()`) | `Handler --> "0..1" Handler : next` | `Handler <|-- ConcreteHandlerA/B`
* **Observer:** `Subject` (`-observers: List<Observer>`, `subscribe/unsubscribe/notify`) `o--> "*" Observer <<interface>>` | `Observer <|.. ConcreteObserverA/B`
* **Strategy:** `Context` (`-strategy: Strategy`, `setStrategy()`, `execute()`) `o--> "1" Strategy <<interface>>` | `Strategy <|.. ConcreteStrategyA/B`
* **Template Method:** `AbstractClass` (`+final templateMethod()`, `#fixedStep()`, `#varyingStep()*`) `<|-- ConcreteClassA/B`

#### D. How Multi-Pattern Scenarios Connect in One UML Diagram
1. **Strategy + Adapter** *(Problem 3)*: `Adapter` **implements the `Strategy` interface** (`PayStrategy <|.. EuroPayAdapter --> EuroPayService`) so `Checkout` treats adapted 3rd-party APIs just like native strategies.
2. **Template Method + Decorator + Observer** *(Problem 1)*: `AbstractReportGenerator` (`Template Method`) delegates export to a `ReportExporter` wrapped by `ExporterDecorator`s (`Decorator`), then calls `ReportEventManager.notify()` (`Observer`).
3. **Proxy + Observer** *(Problem 5)*: `PriceTracker` (`Subject`) depends on `StockFeed <<interface>>`, while `StockFeedProxy` implements `StockFeed` to guard/lazy-load `RealStockFeed` before notifying `StockObserver`s.
4. **Composite + Chain of Responsibility** *(Problem 4)*: Both share the same tree (`Container o--> "*" Component` + `Component --> Container`), but **Composite** aggregates **top-down** (`getSize()`) while **CoR** bubbles **bottom-up** (`showHelp()`).

#### E. 5 Tie-Breaker Rules (How to Avoid Confusion)
When two patterns look alike in a scenario, ask **one** tie-breaker question:
1. **Decorator vs Proxy** -> *Why is it wrapped?*
   * Client stacks layers to **add features** (`encrypt + compress`, `milk + cream`) = **Decorator**.
   * Wrapper **controls access, caches, or lazy-loads** the real object = **Proxy**.
2. **Decorator vs Composite** -> *1 child or a List?*
   * Holds **1** `wrappee` to layer behaviour = **Decorator**.
   * Holds a **`List<Component>`** (tree) to group & aggregate = **Composite**.
3. **Proxy vs Adapter** -> *Does the interface change?*
   * **Same** interface = **Proxy**.
   * **Different / incompatible** interface translated = **Adapter**.
4. **Strategy vs Template Method** -> *Swap whole algorithm or fix step order?*
   * Swap **whole** algorithm at runtime via **composition** (`setStrategy`) = **Strategy**.
   * Fix **`final` step order** in superclass, override inner steps via **inheritance** = **Template Method**.
5. **Chain of Responsibility vs Observer vs Decorator** -> *Who runs?*
   * Stops at the **first** handler that handles it = **Chain of Responsibility**.
   * Broadcasts to **all** subscribers at once = **Observer**.
   * Executes **every** wrapper layer in the stack = **Decorator**.

---

## 5. Final Exam Practice Problems & Worked Solutions

### Problem 1 — Pattern Selection & Justification (Scenario Analysis)
**Scenario:**
Suppose we are building a university Learning Management System (LMS) that generates course grade reports. Every report must follow the exact same workflow: authenticate the user, fetch student scores, format the report body, export the file, and write an audit log. PDF and CSV exporters share the authentication, score fetching, and audit logging steps, but differ in formatting and exporting. In addition, instructors should be able to optionally attach watermarking, digital signing, and ZIP compression in any order before the file is saved. Finally, whenever a grade report is finalized, the Student Portal, Email Notifier, and Analytics Dashboard must all be updated automatically without modifying the report generator.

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
   * **Why:** Features (watermark, sign, zip) must be combined dynamically in arbitrary combinations and orders. Using inheritance alone would cause a **combinatorial class explosion** (`2³ = 8` subclasses, or more if order matters, e.g., `SignedZippedPdfReport`, `ZippedSignedPdfReport`).
   * **Participants:** `ReportExporter` (Component), `BaseFileExporter` (ConcreteComponent), `ExporterDecorator` (Base Decorator), `WatermarkDecorator`, `SignatureDecorator`, `ZipDecorator` (ConcreteDecorators).
3. **Requirement C -> Observer**
   * **Why:** One-to-many dependency where multiple independent listeners react to a single state change (`reportFinalized`) without coupling the publisher to concrete subscribers.
   * **Participants:** `ReportEventManager` (Subject), `ReportListener` (Observer interface), `StudentPortalListener`, `EmailNotifierListener`, `AnalyticsDashboardListener` (ConcreteObservers).

```mermaid
classDiagram
    direction TB
    class AbstractReportGenerator {
        <<abstract>>
        -eventManager: ReportEventManager
        +generateReport() void
        #authenticateUser() void
        #fetchScores() void
        #formatBody()* void
        #exportFile()* ReportExporter
        #logAudit() void
    }
    class PdfReportGenerator {
        #formatBody() void
        #exportFile() ReportExporter
    }
    class CsvReportGenerator {
        #formatBody() void
        #exportFile() ReportExporter
    }
    class ReportExporter {
        <<interface>>
        +export(data: byte[]) void
    }
    class BaseFileExporter { +export(data: byte[]) void }
    class ExporterDecorator {
        <<abstract>>
        #wrappee: ReportExporter
        +export(data: byte[]) void
    }
    class WatermarkDecorator { +export(data: byte[]) void }
    class SignatureDecorator { +export(data: byte[]) void }
    class ZipDecorator { +export(data: byte[]) void }
    class ReportEventManager {
        -listeners: List~ReportListener~
        +subscribe(listener: ReportListener) void
        +notifyFinalized(reportId: String) void
    }
    class ReportListener {
        <<interface>>
        +onReportFinalized(reportId: String) void
    }
    AbstractReportGenerator <|-- PdfReportGenerator
    AbstractReportGenerator <|-- CsvReportGenerator
    AbstractReportGenerator --> ReportExporter : delegates export
    AbstractReportGenerator --> ReportEventManager : notifies
    ReportExporter <|.. BaseFileExporter
    ReportExporter <|.. ExporterDecorator
    ExporterDecorator o--> "1" ReportExporter : wrappee
    ExporterDecorator <|-- WatermarkDecorator
    ExporterDecorator <|-- SignatureDecorator
    ExporterDecorator <|-- ZipDecorator
    ReportEventManager o--> "*" ReportListener : notifies
```

* **Most Important / Tricky Part (Locking the Pipeline + Chaining Decorators + Notifying):**
```java
public final void generateReport(String courseId) {
    authenticateUser();
    fetchScores();
    formatBody();
    ReportExporter exporter = new ZipDecorator(
        new SignatureDecorator(new WatermarkDecorator(exportFile())));
    exporter.export(renderedBytes);
    logAudit();
    eventManager.notifyFinalized(courseId);
}
```

</details>

---

### Problem 2 — Decorator Stack Output Trace
**Scenario:**
Suppose we are building a secure file-storage module that reads and writes sensitive student grade records (`grades.dat`). By default, data is written as plain text to disk. However, the system must allow callers to dynamically add compression and encryption layers around the basic file writer at runtime—writing compressed and encrypted bytes out, and automatically decrypting and decompressing when reading back.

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
**Scenario:**
Suppose we are building an e-commerce checkout service that supports multiple payment methods such as PayPal and Credit Card, and must allow new payment methods to be added or switched at runtime. Recently, the company partnered with a European provider (`EuroPayService`) whose existing SDK only exposes `executeEuroPayment(double amountEur)` instead of our checkout system's standard USD payment method. A junior developer put all payment logic and third-party conversion inside a giant `if/else` block in `CheckoutService`.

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

```mermaid
classDiagram
    direction TB
    class CheckoutService {
        -strategy: PayStrategy
        +setStrategy(strategy: PayStrategy) void
        +pay(amountUsd: double) void
    }
    class PayStrategy {
        <<interface>>
        +pay(amountUsd: double) void
    }
    class PayPalStrategy { +pay(amountUsd: double) void }
    class CreditCardStrategy { +pay(amountUsd: double) void }
    class EuroPayAdapter {
        -euroPayService: EuroPayService
        +pay(amountUsd: double) void
    }
    class EuroPayService {
        +executeEuroPayment(amountEur: double) void
    }
    CheckoutService o--> "1" PayStrategy : delegates
    PayStrategy <|.. PayPalStrategy
    PayStrategy <|.. CreditCardStrategy
    PayStrategy <|.. EuroPayAdapter
    EuroPayAdapter --> "1" EuroPayService : wraps & converts
```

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
**Scenario:**
Suppose we are designing two tree-structured modules in a desktop application: (1) a File Explorer where folders contain files and nested subfolders and must compute total folder size across all descendants, and (2) a Contextual Help UI where a `Button` sits inside a `Panel`, which sits inside a `Dialog`, which sits inside a `Window`. When the user presses `F1` on a widget, the system should show the widget's tooltip if available, or otherwise pass the help request up to its parent container until a container handles it.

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
**Scenario:**
Suppose we are developing a real-time Stock Monitoring platform. Fetching live market prices from `RealStockFeed` is resource-intensive and must only be accessible to authorized `UserType` accounts (and should only connect to the live feed when an authorized request actually arrives). Meanwhile, multiple UI widgets (`Dashboard` and `PriceAlert`) need to be notified automatically whenever `PriceTracker` receives a new stock price update.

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

```mermaid
classDiagram
    direction TB
    class StockFeed {
        <<interface>>
        +getPrice(symbol: String) double
    }
    class RealStockFeed { +getPrice(symbol: String) double }
    class StockFeedProxy {
        -realFeed: RealStockFeed
        -userType: UserType
        +getPrice(symbol: String) double
    }
    class PriceTracker {
        -feed: StockFeed
        -observers: List~StockObserver~
        +subscribe(o: StockObserver) void
        +fetchAndNotify(symbol: String) void
    }
    class StockObserver {
        <<interface>>
        +update(symbol: String, price: double) void
    }
    class Dashboard { +update(symbol: String, price: double) void }
    class PriceAlert { +update(symbol: String, price: double) void }
    StockFeed <|.. RealStockFeed
    StockFeed <|.. StockFeedProxy
    StockFeedProxy --> "0..1" RealStockFeed : lazy + auth check
    PriceTracker --> StockFeed : reads
    PriceTracker o--> "*" StockObserver : notifies
    StockObserver <|.. Dashboard
    StockObserver <|.. PriceAlert
```

</details>

---

### Problem 6 — Template Method & Hollywood Principle (`DataMiner` / `SocialNetwork`)
**Scenario:**
Suppose we are building a document data-mining tool that processes `.doc`, `.csv`, and `.pdf` files. Every file type follows the exact same 6-step processing pipeline: open the file, extract raw data, parse the data, analyze it, send a report, and close the file. Opening, analyzing, reporting, and closing are identical for all file types, while extracting and parsing depend on the file format. Subclasses must never skip closing the file or change the pipeline order.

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

---

### Problem 7 — File System Design Specification (Composite Pattern)
**Scenario:**
Suppose we are creating a very simple file system where we have to maintain data for files and folders. Files are the basic elements saved in the file system, storing `file_name`, `file_extension`, `creation_time`, `file_size`, and `location`. A folder stores `folder_name`, `creation_time`, and `location`, and can contain several files as well as one or more nested folders. A folder must maintain the list of items inside it, support adding and removing files or subfolders, compute total size, and provide `getFiles()` to list the files inside it.

**Question:**
Design a simple file system where files are basic elements (`file_name`, `file_extension`, `creation_time`, `file_size`, `location`) and folders (`folder_name`, `creation_time`, `location`) can contain multiple files as well as nested folders. A folder must maintain its children, support adding/removing files and subfolders, and provide `getFiles()` to list files inside it. Which pattern fits, what are the participants, and how does it satisfy OCP?

<details>
<summary><strong>Solution 7</strong></summary>

* **Pattern:** **Composite Design Pattern** (`IFileSystemItem` / `FileSystemItem`, `File`, `Folder`).
* **Participants:**
  1. **Component (`FileSystemItem`):** Common interface (`getName()`, `getLocation()`, `getCreationTime()`, `getSize()`, `display()`).
  2. **Leaf (`File`):** Stores `file_name`, `file_extension`, `creation_time`, `file_size`, `location`; returns its own `file_size`.
  3. **Composite (`Folder`):** Stores `folder_name`, `creation_time`, `location`, and `List<FileSystemItem> items`; implements `addItem()`, `removeItem()`, `getFiles()`, and computes `getSize()` recursively across `items`.
* **Why OCP is satisfied:** Clients depend only on `FileSystemItem`, so new item types (e.g., `Shortcut`, `ZipArchive`) can be added without modifying `Folder` or client traversal code.

```mermaid
classDiagram
    direction TB
    class FileSystemClient { +main() void }
    class FileSystemItem {
        <<interface>>
        +getName() String
        +getLocation() String
        +getCreationTime() LocalDateTime
        +getSize() long
        +display(indent: int) void
    }
    class File {
        -file_name: String
        -file_extension: String
        -creation_time: LocalDateTime
        -file_size: long
        -location: String
        +getSize() long
    }
    class Folder {
        -folder_name: String
        -creation_time: LocalDateTime
        -location: String
        -items: List~FileSystemItem~
        +addItem(item: FileSystemItem) void
        +removeItem(item: FileSystemItem) boolean
        +getFiles() List~File~
        +getSize() long
    }
    FileSystemClient --> FileSystemItem : uses
    FileSystemItem <|.. File
    FileSystemItem <|.. Folder
    Folder "1" o--> "0..*" FileSystemItem : contains
```

* **Most Important / Tricky Part (Recursive `getSize()` & Type-Filtered `getFiles()`):**
  The trick in Composite is that `Folder` treats every child as `FileSystemItem` when summing sizes (recursing into nested folders automatically), while `getFiles()` filters only `File` instances:
```java
@Override
public long getSize() {
    long total = 0;
    for (FileSystemItem item : items) {
        total += item.getSize(); // File returns its size; nested Folder recurses
    }
    return total;
}

public List<File> getFiles() {
    List<File> files = new ArrayList<>();
    for (FileSystemItem item : items) {
        if (item instanceof File) files.add((File) item);
    }
    return files;
}
```

</details>

---

### Problem 8 — Leave Approval System (Chain of Responsibility)
**Scenario:**
Suppose we are building an HR leave-approval workflow for an organization. An employee submits a leave request for `N` days. A `TeamLead` is authorized to approve requests up to 2 days, a `Manager` can approve up to 5 days, and a `Director` can approve up to 15 days. If an approver cannot handle the request, it must be escalated automatically to the next higher authority, and any request exceeding 15 days must be rejected.

**Question:**
An employee submits a leave request for `N` days. A `TeamLead` approves up to 2 days, a `Manager` up to 5 days, and a `Director` up to 15 days. Requests over 15 days are rejected. Design the system and draw the class diagram.

<details>
<summary><strong>Solution 8</strong></summary>

* **Pattern:** **Chain of Responsibility**
* **Participants:** `Approver` (Abstract Handler holding `#nextApprover: Approver` and `approveLeave(int days)`), `TeamLead` (`MAX_DAYS = 2`), `Manager` (`MAX_DAYS = 5`), `Director` (`MAX_DAYS = 15`), `LeaveClient`.

```mermaid
classDiagram
    direction TB
    class Approver {
        <<abstract>>
        #nextApprover: Approver
        +setNext(next: Approver) void
        +approveLeave(days: int)* void
    }
    class TeamLead { +approveLeave(days: int) void }
    class Manager { +approveLeave(days: int) void }
    class Director { +approveLeave(days: int) void }
    Approver <|-- TeamLead
    Approver <|-- Manager
    Approver <|-- Director
    Approver --> "0..1" Approver : nextApprover
```

* **Most Important / Tricky Part (Forwarding + End-of-Chain Fallback):**
  Each handler either approves within its limit or passes the request to `nextApprover`. Always guard `nextApprover != null` so requests over 15 days are cleanly rejected instead of throwing `NullPointerException`:
```java
// Inside TeamLead (MAX_DAYS = 2), Manager (MAX_DAYS = 5), Director (MAX_DAYS = 15)
@Override
public void approveLeave(int days) {
    if (days <= MAX_DAYS) {
        System.out.println(getClass().getSimpleName() + " approved " + days + " days.");
    } else if (nextApprover != null) {
        nextApprover.approveLeave(days); // forward up the chain
    } else {
        System.out.println("Leave request for " + days + " days rejected.");
    }
}
```

</details>

---

### Problem 9 — Stock Price Alert System (Observer)
**Scenario:**
Suppose we are building a financial market ticker application. A central `StockMarket` feed tracks live stock prices. Whenever a stock's price changes, both a `MobileApp` and a `WebDashboard` must receive the updated symbol and price automatically. Users must also be able to subscribe or unsubscribe display clients dynamically at runtime without modifying `StockMarket`.

**Question:**
A `StockMarket` feed tracks stock prices. Whenever a price changes, a `MobileApp` and a `WebDashboard` must be notified automatically, and displays must be able to subscribe/unsubscribe at runtime. Design the system and draw the class diagram.

<details>
<summary><strong>Solution 9</strong></summary>

* **Pattern:** **Observer**
* **Participants:** `StockObserver` (`update(symbol, price)`), `StockMarket` (Subject with `subscribe`, `unsubscribe`, `setPrice`, `notifyObservers`), `MobileApp` & `WebDashboard` (ConcreteObservers).

```mermaid
classDiagram
    direction TB
    class StockMarket {
        -observers: List~StockObserver~
        +subscribe(observer: StockObserver) void
        +unsubscribe(observer: StockObserver) void
        +setPrice(newPrice: double) void
    }
    class StockObserver {
        <<interface>>
        +update(symbol: String, price: double) void
    }
    class MobileApp { +update(symbol: String, price: double) void }
    class WebDashboard { +update(symbol: String, price: double) void }
    StockMarket "1" o--> "0..*" StockObserver : notifies
    StockObserver <|.. MobileApp
    StockObserver <|.. WebDashboard
```

* **Most Important / Tricky Part (Automatic Broadcast on State Change):**
  `StockMarket` never knows concrete display classes—`setPrice()` updates state and immediately loops over `observers` via the interface:
```java
public void setPrice(String symbol, double newPrice) {
    this.symbol = symbol;
    this.price = newPrice;
    notifyObservers();
}

private void notifyObservers() {
    for (StockObserver observer : observers) {
        observer.update(symbol, price);
    }
}
```

</details>

---

### Problem 10 — E-Commerce Discount System (Strategy)
**Scenario:**
Suppose we are building an online shopping cart checkout system that needs to support multiple promotional discount rules: `NoDiscount`, `PercentageDiscount` (e.g., 10% off), and `FlatDiscount` (e.g., \$20 off). Customers or seasonal campaigns can change the active discount rule at runtime during checkout, and new discount rules should be easy to add without editing `ShoppingCart`.

**Question:**
An online store calculates order totals using interchangeable discount rules: `NoDiscount`, `PercentageDiscount` (e.g., 10% off), and `FlatDiscount` (e.g., \$20 off), swappable at runtime during checkout. Design the system and draw the class diagram.

<details>
<summary><strong>Solution 10</strong></summary>

* **Pattern:** **Strategy**
* **Participants:** `DiscountStrategy` (`applyDiscount(double amount)`), `NoDiscount`, `PercentageDiscount`, `FlatDiscount`, `ShoppingCart` (Context with `setDiscountStrategy` & `checkout`).

```mermaid
classDiagram
    direction TB
    class ShoppingCart {
        -strategy: DiscountStrategy
        +setDiscountStrategy(strategy: DiscountStrategy) void
        +checkout(total: double) double
    }
    class DiscountStrategy {
        <<interface>>
        +applyDiscount(amount: double) double
    }
    class NoDiscount { +applyDiscount(amount: double) double }
    class PercentageDiscount { +applyDiscount(amount: double) double }
    class FlatDiscount { +applyDiscount(amount: double) double }
    ShoppingCart o--> "1" DiscountStrategy : uses
    DiscountStrategy <|.. NoDiscount
    DiscountStrategy <|.. PercentageDiscount
    DiscountStrategy <|.. FlatDiscount
```

* **Most Important / Tricky Part (Runtime Swap + Null-Safe Delegation):**
  `ShoppingCart` holds the interface (not concrete classes) and delegates calculation so discounts swap at runtime without `if/else` chains:
```java
public void setDiscountStrategy(DiscountStrategy strategy) {
    this.strategy = strategy;
}

public double checkout(double total) {
    if (strategy == null) {
        throw new IllegalStateException("Discount strategy not set");
    }
    return strategy.applyDiscount(total);
}
```

</details>

---

### Problem 11 — Report Generator Pipeline (Template Method)
**Scenario:**
Suppose we are developing a business reporting tool that exports both PDF and CSV reports. Every report must run through the same fixed 4-step lifecycle: `fetchData()`, `addHeader()`, `formatData()`, and `export()`. Fetching data and adding the header are identical across all formats, whereas formatting and exporting depend on the specific report type. Subclasses must not alter the 4-step execution order.

**Question:**
An application generates PDF and CSV reports using the same 4 steps: `fetchData()`, `addHeader()`, `formatData()`, and `export()`. `fetchData()` and `addHeader()` are identical across formats, while `formatData()` and `export()` vary. Design the system and draw the class diagram.

<details>
<summary><strong>Solution 11</strong></summary>

* **Pattern:** **Template Method**
* **Participants:** `ReportGenerator` (AbstractClass with `final generateReport()`, concrete `fetchData()` & `addHeader()`, abstract `formatData()` & `export()`), `PdfReport`, `CsvReport`.

```mermaid
classDiagram
    direction TB
    class ReportGenerator {
        <<abstract>>
        +generateReport() void
        -fetchData() void
        #addHeader() void
        #formatData()* void
        #export()* void
    }
    class PdfReport {
        #formatData() void
        #export() void
    }
    class CsvReport {
        #formatData() void
        #export() void
    }
    ReportGenerator <|-- PdfReport
    ReportGenerator <|-- CsvReport
```

* **Most Important / Tricky Part (`final` Template Method Locking Step Order):**
  Declaring `generateReport()` as `final` is essential—subclasses can customize `formatData()` and `export()` but cannot reorder or skip `fetchData()` / `addHeader()`:
```java
public final void generateReport() {
    fetchData();   // fixed concrete step
    addHeader();   // fixed concrete step
    formatData();  // abstract: subclass overrides
    export();      // abstract: subclass overrides
}
```

</details>

---

### Problem 12 — Legacy Weather Service Integration (Adapter)
**Scenario:**
Suppose our modern weather application expects to call `WeatherService.getTemperatureCelsius(String city)` to display temperatures in Celsius by city name. However, we must integrate a third-party `LegacyWeatherAPI` library that only provides `int fetchTempFahrenheit(String zipCode)` and cannot be modified. Our application code must also remain unchanged.

**Question:**
Your app expects `WeatherService.getTemperatureCelsius(String city)`, but a third-party `LegacyWeatherAPI` only provides `int fetchTempFahrenheit(String zipCode)`. Integrate it without modifying either your app or the third-party library, and draw the class diagram.

<details>
<summary><strong>Solution 12</strong></summary>

* **Pattern:** **Adapter** (Object Adapter)
* **Participants:** `WeatherService` (Target), `LegacyWeatherAPI` (Adaptee), `WeatherAdapter` (wraps `LegacyWeatherAPI`, maps `city` -> `zipCode` and Fahrenheit -> Celsius), `WeatherApp_Client`.

```mermaid
classDiagram
    direction TB
    class WeatherService {
        <<interface>>
        +getTemperatureCelsius(city: String) double
    }
    class WeatherAdapter {
        -legacyApi: LegacyWeatherAPI
        +getTemperatureCelsius(city: String) double
    }
    class LegacyWeatherAPI {
        +fetchTempFahrenheit(zipCode: String) int
    }
    WeatherService <|.. WeatherAdapter
    WeatherAdapter --> "1" LegacyWeatherAPI : wraps & translates
```

* **Most Important / Tricky Part (Input + Unit Translation in the Adapter):**
  The adapter does two translations in one place: `city -> zipCode` before calling the legacy API, and `Fahrenheit -> Celsius` on the returned `int`:
```java
@Override
public double getTemperatureCelsius(String city) {
    String zipCode = lookupZipCode(city); // translate input
    int tempF = legacyApi.fetchTempFahrenheit(zipCode);
    return (tempF - 32) * 5.0 / 9.0;      // translate unit
}
```

</details>

---

### Problem 13 — Role-Based Document Access (Proxy)
**Scenario:**
Suppose we are building a secure enterprise document viewer where `RealDocument` loads large, sensitive files from disk upon creation. Only users with the `"ADMIN"` role are allowed to read the document. Furthermore, to save memory and disk I/O, the heavy `RealDocument` must not be loaded from disk until an authorized `"ADMIN"` user actually requests to view it.

**Question:**
`RealDocument` loads heavy sensitive files from disk. Ensure only `"ADMIN"` users can read the document, and defer disk loading until an authorized user requests it. Design the system and draw the class diagram.

<details>
<summary><strong>Solution 13</strong></summary>

* **Pattern:** **Proxy** (combining **Protection Proxy** + **Virtual Proxy**)
* **Participants:** `Document` (`displayContent()`), `RealDocument` (RealSubject), `DocumentProxy` (checks `userRole.equals("ADMIN")`, lazily instantiates `RealDocument` on first authorized call).

```mermaid
classDiagram
    direction TB
    class Document {
        <<interface>>
        +displayContent() void
    }
    class RealDocument {
        +displayContent() void
    }
    class DocumentProxy {
        -userRole: String
        -realDoc: RealDocument
        +displayContent() void
    }
    Document <|.. RealDocument
    Document <|.. DocumentProxy
    DocumentProxy --> "0..1" RealDocument : lazily creates & controls
```

* **Most Important / Tricky Part (Protection Check + Lazy Virtual Initialization):**
  Order matters: check `"ADMIN"` **before** creating `RealDocument`, otherwise unauthorized users still trigger the expensive disk load:
```java
@Override
public void displayContent() {
    if (!"ADMIN".equals(userRole)) {
        throw new SecurityException("Access denied: ADMIN role required.");
    }
    if (realDoc == null) {
        realDoc = new RealDocument(filePath); // lazy load only on first authorized call
    }
    realDoc.displayContent();
}
```

</details>

---

### Problem 14 — Coffee Shop Ordering with Add-ons (Decorator)
**Scenario:**
Suppose we are building a point-of-sale ordering system for a coffee shop. A `BasicCoffee` costs \$5, and customers can customize their drink with any combination of add-ons such as `Milk` (+\$1) and `WhippedCream` (+\$2)—including double or triple portions of the same add-on. The system must calculate the final description and cost dynamically without creating a separate subclass for every possible combination.

**Question:**
A coffee shop sells `BasicCoffee` (\$5) and lets customers add any combination of `Milk` (+\$1) and `WhippedCream` (+\$2), including double add-ons. Design a flexible system without subclass explosion and draw the class diagram.

<details>
<summary><strong>Solution 14</strong></summary>

* **Pattern:** **Decorator**
* **Participants:** `Coffee` (`getDescription()`, `getCost()`), `BasicCoffee` (ConcreteComponent), `CoffeeDecorator` (Base Decorator holding `#wrappedCoffee: Coffee`), `MilkDecorator`, `WhippedCreamDecorator`.

```mermaid
classDiagram
    direction TB
    class Coffee {
        <<interface>>
        +getDescription() String
        +getCost() double
    }
    class BasicCoffee {
        +getDescription() String
        +getCost() double
    }
    class CoffeeDecorator {
        <<abstract>>
        #wrappedCoffee: Coffee
        +getDescription() String
        +getCost() double
    }
    class MilkDecorator {
        +getDescription() String
        +getCost() double
    }
    class WhippedCreamDecorator {
        +getDescription() String
        +getCost() double
    }
    Coffee <|.. BasicCoffee
    Coffee <|.. CoffeeDecorator
    CoffeeDecorator o--> "1" Coffee : wraps
    CoffeeDecorator <|-- MilkDecorator
    CoffeeDecorator <|-- WhippedCreamDecorator
```

* **Most Important / Tricky Part (Recursive Cost & Description Stacking):**
  Each decorator delegates to `wrappedCoffee` first and adds its own cost/label on top—this is what makes `new MilkDecorator(new MilkDecorator(new BasicCoffee()))` work automatically:
```java
// Inside MilkDecorator extends CoffeeDecorator
@Override
public String getDescription() {
    return wrappedCoffee.getDescription() + ", Milk";
}

@Override
public double getCost() {
    return wrappedCoffee.getCost() + 1.0;
}
```

</details>

---

## 6. Rapid-Fire Exam Theory Q&A

1. **What is the Hollywood Principle, and which pattern uses it?**  
   *"Don't call us, we'll call you."* Used by **Template Method**: the abstract superclass controls the workflow inside its `final` template method and invokes subclass overrides when needed.
2. **Why does Decorator prefer composition over inheritance?**  
   Inheritance is static and causes combinatorial class explosion for optional feature combinations; composition lets you stack/unstack behaviours dynamically at runtime.
3. **Difference between Virtual Proxy and Caching Proxy?**  
   **Virtual Proxy** delays creating a heavy object until first use (lazy initialization); **Caching Proxy** stores expensive operation results (`YouTubeCacheProxy`) to avoid repeated network/DB calls.
4. **Difference between Push and Pull models in Observer?**  
   **Push** sends full updated data in `update(data)`; **Pull** sends a bare notification so each observer queries only the getters it needs from the Subject.
5. **What happens in Chain of Responsibility if no handler handles the request?**  
   Either the request falls off the end unhandled, or a terminal fallback handler (like `Window` in `ComponentWithContextualHelp`) catches it.
6. **When should you use Strategy instead of Template Method?**  
   Use **Strategy** when you want to swap an **entire algorithm at runtime** via composition (e.g., switching payment methods at checkout); use **Template Method** when the outer steps are **fixed** and only inner steps vary via inheritance.
7. **How does Composite help the client follow the Open/Closed Principle?**  
   Clients depend only on the shared `Component` interface (`IFileSystemItem`), so adding a new leaf or container type requires zero changes to client code or `Folder`.
