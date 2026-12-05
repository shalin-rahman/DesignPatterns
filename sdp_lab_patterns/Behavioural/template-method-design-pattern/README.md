# Template Method Design Pattern (`template-method-design-pattern`)

Java implementations of the **Template Method** behavioural design pattern, demonstrating how an abstract base class locks an invariant multi-step algorithm skeleton (`final` template method) while delegating format- or platform-specific primitive steps to concrete subclasses.

> **Source:** [Refactoring Guru — Template Method](https://refactoring.guru/design-patterns/template-method)  
> **Category:** Behavioural Design Pattern — Behavioural patterns characterize how objects collaborate and distribute runtime control flow. Unlike **Strategy** (which swaps an entire algorithm via composition), **Template Method** uses **inheritance** and the **Hollywood Principle** (*"Don't call us, we'll call you"*) so the superclass controls the macro pipeline and invokes subclass-specific steps at fixed extension points.

---

## Projects in This Pattern Folder

| Project | Domain | Abstract Class (Template) | Concrete Subclasses | Documentation |
| :--- | :--- | :--- | :--- | :--- |
| **`DataMiner`** | Corporate Document Analytics | [`DataMiner`](DataMiner/DataMiner.java) (`final mine(String path)`) | [`DocDataMiner`](DataMiner/DocDataMiner.java), [`CsvDataMiner`](DataMiner/CsvDataMiner.java), [`PdfDataMiner`](DataMiner/PdfDataMiner.java) | [DataMiner/README.md](DataMiner/README.md) |
| **`SocialNetwork`** | Multi-Platform Social Publishing | [`Network`](SocialNetwork/Network.java) (`post(String message)`) | [`Facebook`](SocialNetwork/Facebook.java), [`Twitter`](SocialNetwork/Twitter.java) | [SocialNetwork/README.md](SocialNetwork/README.md) |

---

## Core Pattern Anatomy

1. **Template Method (`final`)**: Declared in the abstract superclass (`DataMiner.mine()`), defining the exact sequence of steps. Marked `final` to prevent subclasses from altering the invariant workflow.
2. **Common Concrete Steps**: Shared logic implemented once in the superclass (`openFile()`, `analyzeData()`, `sendReport()`, `closeFile()`), eliminating DRY violations and resource leaks.
3. **Abstract Primitive Steps**: Format/platform-specific operations (`extractData()`, `parseData()`, `logIn()`, `sendData()`, `logOut()`) that subclasses *must* implement.
4. **Hooks (Optional)**: Concrete methods in the superclass with empty or default behaviour that subclasses *may* override for optional extension without breaking the skeleton.

---

## When to Use, Trade-offs & Exam Traps

- **Use When:** Multiple classes share an identical macro workflow, differing only in a few inner steps; or you want to enforce resource lifecycle invariants (e.g., always closing a file or logging out after a session).
- **Pros:** Eliminates duplicated pipeline code (DRY); enforces step ordering via `final`; centralizes cross-cutting lifecycle guarantees.
- **Cons:** Relies on **inheritance** (static compile-time binding — cannot swap steps at runtime); subclasses are tightly coupled to the superclass skeleton; too many primitive steps make maintenance harder; careless overrides can violate **Liskov Substitution (LSP)**.
- **Exam Trap — Template Method vs Strategy:** Template Method varies **parts** of an algorithm via **inheritance**; Strategy swaps the **entire** algorithm at runtime via **composition**.

---

## Related Guides & Cross-Pattern Links

- **[Final Exam Guide: Structural & Behavioural Patterns](../../../assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md)** — Exam-ready notes, comparison matrices, and worked problems.
- **[Interactive Zoomable UML Viewer](../../../assets/exam/diagram_viewer.html)** — Pan & zoom `DataMiner` (`#template-miner`) and `SocialNetwork` (`#template-social`) diagrams in a browser.
- **[Strategy Pattern (`strategy-design-pattern/`)](../strategy-design-pattern/README.md)** — Composition-based alternative for runtime algorithm swapping.
- **[Chain of Responsibility (`ComponentWithContextualHelp/`)](../chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md)** — Sequential handler relay across a UI hierarchy.
- **[GoF Restaurant Tutorial](../../../docs/GoF_Design_Patterns_Restaurant_Tutorial.md)** — Full 23-pattern reference with analogies.
