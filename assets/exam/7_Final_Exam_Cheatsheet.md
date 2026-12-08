# Design Patterns Final Exam: One-Page Cheatsheet

> **Full guide with 14 solved problems:** [6_Final_Exam_Structural_and_Behavioural_Patterns.md](6_Final_Exam_Structural_and_Behavioural_Patterns.md)  
> **Zoomable UML diagrams:** [diagram_viewer.html](diagram_viewer.html)  
> **Confusion pairs, diagram cards and "what breaks if you pick wrong":** [8_Pattern_Confusion_and_Class_Diagram_Guide.md](8_Pattern_Confusion_and_Class_Diagram_Guide.md)  
> **Scope:** Structural (Adapter, Composite, Decorator, Proxy) and Behavioural (Chain of Responsibility, Observer, Strategy, Template Method)

---

## 1. The 8 patterns at a glance

| Pattern | What it does | Roles | Remember it as | Repo folder |
| :--- | :--- | :--- | :--- | :--- |
| **Adapter** | Lets a class with the wrong interface work where another interface is expected. | `Target`, `Adapter`, `Adaptee` | Travel plug | [adapter-design-pattern](../../sdp_lab_patterns/Structural/adapter-design-pattern/README.md) |
| **Composite** | Treats one item and a group of items the same way. | `Component`, `Leaf`, `Composite` | Folder of folders | [composite-design-pattern](../../sdp_lab_patterns/Structural/composite-design-pattern/README.md) |
| **Decorator** | Adds features by wrapping an object; wrappers can be stacked. | `Component`, `ConcreteComponent`, `BaseDecorator`, concrete decorators | Russian dolls | [decorator-design-pattern](../../sdp_lab_patterns/Structural/decorator-design-pattern/README.md) |
| **Proxy** | Stands in front of a real object to check, cache or delay access. Same interface. | `Subject`, `RealSubject`, `Proxy` | Security guard | [YouTubeManager](../../sdp_lab_patterns/Structural/proxy-design-pattern/YouTubeManager/README.md) |
| **Chain of Responsibility** | Passes a request along a line of handlers until one deals with it. | `Handler` (with `next`), concrete handlers | Call-centre escalation | [ComponentWithContextualHelp](../../sdp_lab_patterns/Behavioural/chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) |
| **Observer** | When one object changes, every subscriber is told. | `Subject`, `Observer`, concrete observers | YouTube subscribe button | [EventManager](../../sdp_lab_patterns/Behavioural/observer-design-pattern/EventManager/README.md) |
| **Strategy** | Puts each version of an algorithm in its own class so the one in use can be swapped at runtime. | `Context`, `Strategy`, concrete strategies | Gear lever | [strategy-design-pattern](../../sdp_lab_patterns/Behavioural/strategy-design-pattern/README.md) |
| **Template Method** | A `final` method fixes the step order; subclasses fill in some steps. | `AbstractClass`, concrete classes | Recipe with blanks | [template-method-design-pattern](../../sdp_lab_patterns/Behavioural/template-method-design-pattern/README.md) |

---

## 2. Draw the class diagram: follow the has-a arrow

Every diagram has one interface or abstract class on top. Find the field (the has-a arrow). Where it points, and how many it holds, names the pattern.

| Pattern | The must-have field | Points to | How many | Extra cue |
| :--- | :--- | :--- | :---: | :--- |
| Adapter | `adaptee : Adaptee` | a class that does **not** implement `Target` | 1 | different method names: `request()` calls `specificRequest()` |
| Proxy | `realSubject : RealSubject` | a sibling that implements the **same** `Subject` | 1 or 0..1 | triangle: Subject, Proxy, RealSubject |
| Decorator | `wrappee : Component` | **back up to the interface** | 1 | second level: concrete decorators extend `BaseDecorator` |
| Composite | `children : List<Component>` | **back up to the interface** | 0..* | `add()`, `remove()`; `Leaf` holds nothing |
| CoR | `next : Handler` | **its own type** (self-loop) | 0..1 | `setNext()`; `null` ends the chain |
| Observer | `observers : List<Observer>` | a **different** interface | 0..* | `subscribe()`, `unsubscribe()`, `notify()` |
| Strategy | `strategy : Strategy` | a **different** interface | 1 | `setStrategy()`; `Context` does not implement `Strategy` |
| Template Method | none | no has-a arrow, only inheritance | - | `final templateMethod()` calls abstract steps |

**Draw it in this order:** top abstraction, then the classes that implement or extend it (dashed triangle for `implements`, solid for `extends`), then the must-have field with its multiplicity, then the must-have methods, then the client pointing at the top type.

---

## 3. Spot the pattern from the question

| The question says... | Pattern | But first check |
| :--- | :--- | :--- |
| third-party or legacy class has the wrong method names or units | **Adapter** | If the interface already matches, it is not Adapter |
| tree, part-whole, "a group behaves like one item" (folders, menus, org chart) | **Composite** | Does the call go down to **all** children? |
| optional extras in any combination (milk + sugar, encrypt + compress) | **Decorator** | Does every layer always run? |
| lazy load, check role before access, cache remote calls | **Proxy** | Is the interface unchanged? |
| escalate, approve by level, help text bubbling up | **Chain of Responsibility** | Can one handler stop the request? |
| one change, many listeners react, subscribe / unsubscribe | **Observer** | Must **all** listeners hear it? |
| choose one algorithm and switch it at runtime (`if/else` on payment, route, discount) | **Strategy** | Is exactly **one** used at a time? |
| same steps in the same order for every type; only some steps differ | **Template Method** | Must the order be locked? |

---

## 4. Confusion pairs: one question decides each

| Pair | Ask | Answer |
| :--- | :--- | :--- |
| Adapter vs Proxy | Does the interface change? | Changes: **Adapter**. Same: **Proxy**. |
| Adapter vs Decorator | Fix a signature, or add features to something that already fits? | Fix: **Adapter**. Add: **Decorator**. |
| Proxy vs Decorator | Control access, or add features the client stacks? | Control (often creates the real object itself): **Proxy**. Stack: **Decorator**. |
| Composite vs Decorator | One wrapped object or many children? | Many, results combined: **Composite**. One: **Decorator**. |
| Composite vs CoR | Down to all children, or up until one answers? | All: **Composite**. First match: **CoR**. |
| CoR vs Decorator | Can a link stop the rest? | Yes: **CoR**. Every layer runs: **Decorator**. |
| CoR vs Observer | One receiver or all? | One: **CoR**. All, one after another: **Observer**. |
| Observer vs Strategy | All subscribers on an event, or one chosen behaviour? | All: **Observer**. One: **Strategy**. |
| Strategy vs Template Method | Swap the whole algorithm at runtime, or lock the order and vary some steps? | Swap (composition): **Strategy**. Lock (inheritance): **Template Method**. |
| Strategy vs State | Who switches the current object? | The client: **Strategy**. The states themselves: **State**. |

---

## 5. One-liners examiners like

- **Hollywood Principle:** "Don't call us, we'll call you." In Template Method the base class calls the subclass steps, not the other way round.
- **Why `final` on the template method?** So no subclass can change the step order or skip a step such as `closeFile()` or `logOut()`.
- **Observer push vs pull:** push sends the data in `update(data)`; pull sends only a signal and observers call getters.
- **Proxy types:** virtual (lazy load), protection (access check), caching (stores results), remote (talks over a network).
- **Composition over inheritance:** seven of the eight patterns work by holding a reference. Only Template Method works by inheritance.

---

## 6. Answering a multi-pattern question

1. **Split the story.** Underline each separate need: fixed steps (Template Method), optional add-ons (Decorator), tell everyone (Observer).
2. **Match each need on its own** using Sections 3 and 4.
3. **Join them through interfaces in the UML.** Examples: `EuroPayAdapter implements PayStrategy` joins Adapter and Strategy (file 6, Problem 3; in the lab repo the adapter implements `PaymentProcessor`). `PriceTracker` holds a `StockFeed`, and `StockFeedProxy implements StockFeed`, which joins Observer and Proxy.
4. **For a grey area**, name your pattern, give one reason, and say why you rejected the other one. Examiners mark the reasoning.
