# Design Patterns Final Exam — 1-Page Cheatsheet

> **Full Guide & 14 Solved Problems:** [6_Final_Exam_Structural_and_Behavioural_Patterns.md](6_Final_Exam_Structural_and_Behavioural_Patterns.md)  
> **Zoomable UML Diagrams:** [diagram_viewer.html](diagram_viewer.html)  
> **Scope:** **Structural** (`Adapter`, `Composite`, `Decorator`, `Proxy`) + **Behavioural** (`Chain of Responsibility`, `Observer`, `Strategy`, `Template Method`)

---

## 1. 8-Pattern Quick Reference

| Category | Pattern | 1-Line Intent | Key Participants | Repo Folder |
| :--- | :--- | :--- | :--- | :--- |
| **Structural** | **Adapter** | Convert an incompatible interface into what the client expects. | `Target`, `Adaptee`, `Adapter` | [adapter-design-pattern](../../sdp_lab_patterns/Structural/adapter-design-pattern/README.md) |
| **Structural** | **Composite** | Treat single leaves and nested trees uniformly via one interface. | `Component`, `Leaf`, `Composite` (`List<Component>`) | [composite-design-pattern](../../sdp_lab_patterns/Structural/composite-design-pattern/README.md) |
| **Structural** | **Decorator** | Stack extra behaviours dynamically via recursive wrapping. | `Component`, `ConcreteComponent`, `BaseDecorator` (`wrappee`) | [decorator-design-pattern](../../sdp_lab_patterns/Structural/decorator-design-pattern/README.md) |
| **Structural** | **Proxy** | Control access, cache, or lazy-load a real subject with the same interface. | `Subject`, `RealSubject`, `Proxy` | [YouTubeManager](../../sdp_lab_patterns/Structural/proxy-design-pattern/YouTubeManager/README.md) |
| **Behavioural** | **Chain of Responsibility** | Pass a request along linked handlers until one handles it or falls back. | `Handler`, `BaseHandler` (`next`), `ConcreteHandler` | [ComponentWithContextualHelp](../../sdp_lab_patterns/Behavioural/chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) |
| **Behavioural** | **Observer** | Notify many subscribers automatically on state change (1-to-many). | `Subject`, `Observer` (`update`), `ConcreteObserver` | [EventManager](../../sdp_lab_patterns/Behavioural/observer-design-pattern/EventManager/README.md) |
| **Behavioural** | **Strategy** | Swap interchangeable algorithms at runtime via composition. | `Context`, `Strategy`, `ConcreteStrategy` | [strategy-design-pattern](../../sdp_lab_patterns/Behavioural/strategy-design-pattern/README.md) |
| **Behavioural** | **Template Method** | Lock a `final` algorithm skeleton; subclasses override specific steps. | `AbstractClass` (`final template()`), `ConcreteClass` | [template-method-design-pattern](../../sdp_lab_patterns/Behavioural/template-method-design-pattern/README.md) |

---

## 2. Exam Pattern Triggers ("Spot the Pattern in 5 Seconds")

- *"Third-party/legacy API has wrong method signature or units"* → **Adapter**
- *"Tree / part-whole hierarchy (files & folders, menus & items) treated uniformly"* → **Composite**
- *"Optional add-ons / layers combined in any order at runtime (encrypt + compress, coffee + milk)"* → **Decorator**
- *"Lazy load heavy object, check user role before access, or cache remote calls"* → **Proxy** (Virtual / Protection / Caching)
- *"Escalation / approval levels / UI help bubbling until first match"* → **Chain of Responsibility**
- *"One object changes, multiple listeners react automatically (`subscribe`/`unsubscribe`)"* → **Observer**
- *"Swap entire algorithm at runtime (`if/else` on payment/routing/discount)"* → **Strategy**
- *"Same fixed multi-step pipeline across subclasses (`final` method + **Hollywood Principle**)"* → **Template Method**

---

## 3. High-Yield Confusion Pairs

| Pair | Similarity | Key Distinction (Exam Answer) |
| :--- | :--- | :--- |
| **Composite vs Decorator** | Recursive composition over a shared `Component` interface. | **Composite** holds a **list** of children & aggregates results; **Decorator** wraps **one** object & layers behaviour. |
| **Decorator vs Proxy** | Same interface as wrapped object; delegates calls. | **Decorator** adds layered features (client stacks them); **Proxy** controls access/lifecycle (often lazy-creates `RealSubject`). |
| **Adapter vs Proxy** | Both wrap another object via composition. | **Adapter** **changes** the interface; **Proxy** keeps the **exact same** interface. |
| **Strategy vs Template Method** | Both encapsulate varying algorithms. | **Strategy** swaps the **whole** algorithm at runtime via **composition**; **Template Method** varies **steps** via **inheritance**. |
| **CoR vs Decorator** | Linked objects sharing a common interface. | **CoR** stops at the **first** handler that handles the request; **Decorator** executes **every** wrapper layer. |
| **CoR vs Observer** | Decouples sender from receivers. | **CoR** relays sequentially until **1** handler acts; **Observer** broadcasts to **all** subscribers simultaneously. |
| **Strategy vs State** | Identical UML (`Context` has-a interface). | **Strategy** variants are independent & chosen by client; **State** objects trigger transitions among themselves. |

---

## 4. Must-Know One-Liners

- **Hollywood Principle:** *"Don't call us, we'll call you"* — **Template Method** superclass invokes subclass hooks/primitives.
- **Observer Push vs Pull:** **Push** sends full data in `update(data)`; **Pull** sends a bare notification and observers call getters.
- **Why `final` on Template Method?** Prevents subclasses from breaking the invariant step order or skipping cleanup (`closeFile()`, `logOut()`).
- **Proxy Subtypes:** **Virtual** (lazy load), **Protection** (role/auth check), **Caching** (memoize expensive calls), **Remote** (network stub).

---

## 5. 5 Tie-Breaker Rules (Avoid Confusion)

1. **Decorator vs Proxy:** Client stacks layers to **add features** = **Decorator**; wrapper **controls access / caches / lazy-loads** = **Proxy**.
2. **Decorator vs Composite:** Holds **1** `wrappee` = **Decorator**; holds **`List<Component>`** tree & aggregates = **Composite**.
3. **Proxy vs Adapter:** **Same** interface = **Proxy**; **incompatible** interface translated = **Adapter**.
4. **Strategy vs Template Method:** Swap **whole** algorithm at runtime (`setStrategy`) = **Strategy**; lock **`final` step order** via inheritance = **Template Method**.
5. **CoR vs Observer vs Decorator:** Stops at **1st** handler = **CoR**; notifies **all** subscribers = **Observer**; runs **every** wrapper = **Decorator**.

---

## 6. Multi-Pattern Exam Strategy (3 Steps)

1. **Split by Requirement:** Underline separate problems (e.g., *fixed steps* = Template Method + *optional add-ons* = Decorator + *notify all* = Observer).
2. **Match Each Separately:** Use Section 2 triggers + Section 5 tie-breakers.
3. **Wire via Interfaces in UML:** e.g., `EuroPayAdapter` implements `PayStrategy` (**Strategy + Adapter**); `StockFeedProxy` implements `StockFeed` used by `PriceTracker` (**Proxy + Observer**).
