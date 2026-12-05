# Strategy Design Pattern (`strategy-design-pattern`)

Java implementations of the **Strategy** behavioural design pattern, demonstrating how to encapsulate a family of interchangeable algorithms behind a common interface and swap them dynamically at runtime via **object composition**.

> **Source:** [Refactoring Guru — Strategy](https://refactoring.guru/design-patterns/strategy)  
> **Category:** Behavioural Design Pattern — Behavioural patterns govern communication and responsibility assignment between objects at runtime. Instead of hardcoding `if/else` or `switch` branches inside a monolithic context class, **Strategy** extracts each algorithmic variant into its own class implementing a shared interface, enabling **Open/Closed** extensibility and runtime hot-swapping.

---

## Projects in This Pattern Folder

| Project | Domain | Context | Strategy Interface | Concrete Strategies | Documentation |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`Navigator`** | Multi-Modal Route Planning | [`Navigator`](Navigator/Navigator.java) | [`RouteStrategy`](Navigator/RouteStrategy.java) | [`RoadStrategy`](Navigator/RoadStrategy.java), [`WalkingStrategy`](Navigator/WalkingStrategy.java), [`PublicTransportStrategy`](Navigator/PublicTransportStrategy.java), [`CyclistStrategy`](Navigator/CyclistStrategy.java) | [Navigator/README.md](Navigator/README.md) |
| **`OrderPayment`** | E-Commerce Checkout | [`Order`](OrderPayment/Order.java) | [`PayStrategy`](OrderPayment/PayStrategy.java) | [`PayByPayPal`](OrderPayment/PayByPayPal.java), [`PayByCreditCard`](OrderPayment/PayByCreditCard.java) | [OrderPayment/README.md](OrderPayment/README.md) |

---

## Core Pattern Anatomy

1. **Strategy Interface (`RouteStrategy`, `PayStrategy`)**: Declares the common method signature (`buildRoute(origin, destination)`, `pay(amount)`) used by the Context.
2. **Concrete Strategies**: Standalone classes implementing one specific algorithm variant without knowing about each other or the Context's internal state.
3. **Context (`Navigator`, `Order`)**: Holds a reference to a `Strategy` interface (`has-a` composition), delegates work to it, and exposes a setter/parameter (`setRouteStrategy(...)`) to swap strategies at runtime.
4. **Client (`Main`)**: Selects and injects the appropriate Concrete Strategy into the Context.

---

## When to Use, Trade-offs & Exam Traps

- **Use When:** You have multiple variants of an algorithm (routing modes, payment gateways, sorting/pricing rules) that need to be selected or swapped at runtime; or a class has massive conditional blocks choosing between behaviours.
- **Pros:** Eliminates `if/else` conditional bloat; satisfies **OCP** (add new strategies without editing Context) and **SRP** (isolates algorithm details); allows runtime swapping.
- **Cons:** Increases class count; the **Client must know** the differences between strategies to choose the right one; simple cases with 2 static algorithms may be over-engineered (in modern Java, lambdas/functional interfaces can replace single-method strategy classes).
- **Exam Trap — Strategy vs State:** Both use composition and look identical in UML, *but* **Strategy** algorithms are independent and chosen by the client, whereas **State** objects know about each other and trigger automatic transitions on the Context.
- **Exam Trap — Strategy vs Template Method:** Strategy swaps the **whole** algorithm via **composition**; Template Method varies **individual steps** of a fixed skeleton via **inheritance**.

---

## Related Guides & Cross-Pattern Links

- **[Final Exam Guide: Structural & Behavioural Patterns](../../../assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md)** — Exam-ready notes, comparison matrices, and worked problems.
- **[Interactive Zoomable UML Viewer](../../../assets/exam/diagram_viewer.html)** — Pan & zoom `Navigator` (`#strategy-nav`) and `OrderPayment` (`#strategy-pay`) diagrams in a browser.
- **[Template Method (`template-method-design-pattern/`)](../template-method-design-pattern/README.md)** — Inheritance-based alternative for invariant multi-step pipelines.
- **[Chain of Responsibility (`ComponentWithContextualHelp/`)](../chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md)** — Sequential handler relay instead of 1-to-1 strategy delegation.
- **[GoF Restaurant Tutorial](../../../docs/GoF_Design_Patterns_Restaurant_Tutorial.md)** — Full 23-pattern reference with analogies.
