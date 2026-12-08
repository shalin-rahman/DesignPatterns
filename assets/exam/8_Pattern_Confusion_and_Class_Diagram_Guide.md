# Design Patterns: Confusion Pairs and Class Diagram Guide

Scope: the 8 final-exam patterns.

- Structural: Adapter, Composite, Decorator, Proxy
- Behavioural: Chain of Responsibility (CoR), Observer, Strategy, Template Method

This file answers five questions:

1. How do I read and draw each class diagram from memory? (Parts 1 and 2)
2. How do the diagrams differ when two patterns look alike? (Part 3)
3. Where does each pattern use inheritance, and what does its interface do? (Parts 4 and 5)
4. When a scenario fits two patterns, which one is right, and why not the other? (Parts 6 to 8)
5. If I pick the wrong pattern for a scenario, what exactly goes wrong? (Part 10)

Related files:

- [6_Final_Exam_Structural_and_Behavioural_Patterns.md](6_Final_Exam_Structural_and_Behavioural_Patterns.md): full guide with 14 solved problems
- [7_Final_Exam_Cheatsheet.md](7_Final_Exam_Cheatsheet.md): one-page revision sheet
- [diagram_viewer.html](diagram_viewer.html): zoomable UML diagrams for the same 8 patterns
- [5-pattern deep comparison](../../docs/5_Pattern_Comparison_Composite_Decorator_CoR_Observer_Proxy.md): Composite, Decorator, CoR, Observer and Proxy in depth

---

## Contents

1. [Read any class diagram with 4 questions](#1-read-any-class-diagram-with-4-questions)
2. [Diagram cards for the 8 patterns](#2-diagram-cards-for-the-8-patterns)
3. [Side-by-side diagram comparison tables](#3-side-by-side-diagram-comparison-tables)
4. [Where each pattern uses inheritance](#4-where-each-pattern-uses-inheritance)
5. [What the interface or abstract class does in each pattern](#5-what-the-interface-or-abstract-class-does-in-each-pattern)
6. [Which patterns share what: similarity families](#6-which-patterns-share-what-similarity-families)
7. [Why not X instead of Y: 14 confusion pairs](#7-why-not-x-instead-of-y-14-confusion-pairs)
8. [From problem text to pattern](#8-from-problem-text-to-pattern)
9. [Memorise the diagrams: the must-have reference](#9-memorise-the-diagrams-the-must-have-reference)
10. [Pick wrong, pay for it: what breaks with the wrong pattern](#10-pick-wrong-pay-for-it-what-breaks-with-the-wrong-pattern)
11. [Practice questions with answers](#11-practice-questions-with-answers)

---

## 1. Read any class diagram with 4 questions

All 8 diagrams are built from the same few parts: one interface or abstract class at the top, a few classes that implement it, and usually one "has-a" arrow. Ask these four questions in order. The answers name the pattern.

| #  | Question                                                               | What to look at                                                                    |
| :- | :--------------------------------------------------------------------- | :--------------------------------------------------------------------------------- |
| Q1 | Is there inheritance only, with no has-a arrow?                        | Only triangles, no field arrows: Template Method                                   |
| Q2 | Which class holds a reference (a field)?                               | The tail of the solid arrow or diamond                                             |
| Q3 | What type does that field point to, and how many?                      | The head of the arrow and its multiplicity: `1`, `0..1`, `*`                 |
| Q4 | Does the class holding the field also implement the type it points to? | A field pointing back to its own type means recursion: Decorator, Composite or CoR |

### UML arrows you need

| Arrow                               | Means                                             | Java                                           |
| :---------------------------------- | :------------------------------------------------ | :--------------------------------------------- |
| `A <\|-- B` solid line, hollow triangle | B extends A (generalization) | `class B extends A` |
| `A <\|.. B` dashed line, hollow triangle | B implements A (realization) | `class B implements A` |
| `A --> B` solid line, open arrow  | A has a field of type B (association)             | `private B b;`                               |
| `A o--> B` hollow diamond at A    | A holds B, but B can live without A (aggregation) | `private List<B> items;` filled from outside |
| `A *--> B` filled diamond at A    | A owns B; B dies with A (composition)             | `private B b = new B();`                     |
| `A ..> B` dashed line, open arrow | A uses B but keeps no field (dependency)          | a parameter or local variable                  |

Exam note: for pattern diagrams, `-->` and `o-->` are both accepted for "has-a" unless the question asks about lifetime. What matters is the direction, the target type and the multiplicity.

---

## 2. Diagram cards for the 8 patterns

Each card gives the same five things:

- **Structure:** the boxes
- **Components:** each role, what kind of type it is, and its job
- **Hook:** a short phrase to recall the pattern
- **Connections:** the arrows
- **Key visual cue:** the one thing that tells this diagram apart
- **Must-have reference:** the field without which it is a different pattern
- **Repo names:** the lab classes that play each role

### 2.1 Adapter (object adapter)

```
Client ----> Target <<interface>>
             + request()
                 ^
                 :  (implements)
              Adapter  -------------------->  Adaptee
           + request()                      + specificRequest()
           { adaptee.specificRequest() }    (no link to Target)
```

- **Structure:** four boxes: `Client`, `Target` (interface), `Adapter`, `Adaptee`.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Client` | class | Calls `request()` and knows only `Target` |
  | `Target` | interface | The method the client wants |
  | `Adapter` | class, implements `Target` | Holds the adaptee and translates the call: names, parameters, units |
  | `Adaptee` | existing class | Does the real work but has the wrong interface; you cannot or should not change it |

- **Hook:** *"Same job, wrong plug."* The adapter is the travel plug between your socket and a foreign device.
- **Connections:** `Adapter` implements `Target` (dashed line, hollow triangle). `Adapter` holds a reference to `Adaptee` (solid arrow).
- **Key visual cue:** `Adaptee` has **no line to `Target`**. It does not implement the interface the client wants. The method names differ: `request()` maps to `specificRequest()`.
- **Must-have reference:** `Adapter --> Adaptee`, pointing to an **unrelated** class.
- **Repo names:** `PaymentProcessor` (Target); `EuroPayAdapter --> EuroPayService`, `LegacyBankAdapter --> LegacyBankGateway`, `QuickPayAdapter --> QuickPaySDK`; client `Checkout`.
- **Note:** the rarer *class adapter* uses inheritance instead: `Adapter extends Adaptee implements Target`. Java allows this only because `Target` is an interface. Draw the object adapter unless asked.

### 2.2 Proxy

```
Client ----> Subject <<interface>>
             + request()
              ^         ^
              :         :        (both implement Subject)
            Proxy --------------> RealSubject
         + request()              + request()
         { check / cache / lazy-create, then realSubject.request() }
```

- **Structure:** four boxes: `Client`, `Subject` (interface), `Proxy`, `RealSubject`.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Client` | class | Knows only `Subject`; cannot tell proxy from real object |
  | `Subject` | interface | The methods both the proxy and the real object have |
  | `RealSubject` | class, implements `Subject` | Does the real work; often heavy, remote or sensitive |
  | `Proxy` | class, implements `Subject` | Checks, caches or creates the real object late, then forwards the **same** call |

- **Hook:** *"Same face, guard at the door."* The guard looks like the house from outside and decides who gets in.
- **Connections:** **both** `Proxy` and `RealSubject` implement `Subject`. `Proxy` holds a reference to `RealSubject`.
- **Key visual cue:** a **triangle** formed by `Subject`, `Proxy` and `RealSubject`. Same method names on both sides: `Proxy.request()` calls `realSubject.request()`.
- **Must-have reference:** `Proxy --> RealSubject`, multiplicity `1` or `0..1` (`0..1` when created lazily). In the GoF diagram it points to the **concrete** `RealSubject`, because the proxy often creates it.
- **Repo names:** `ThirdPartyYouTubeLib` (Subject), `ThirdPartyYouTubeClass` (RealSubject), `YouTubeCacheProxy` (caching proxy; its field is typed as the interface and passed in). `StockFeedProxy --> RealStockFeed` (protection and lazy proxy; field typed as the concrete class and created inside).

### 2.3 Decorator

```
Client ----> Component <<interface>>  <-------------------+
             + operation()                                |  wrappee (1)
              ^              ^                            |
              :              :                            |
   ConcreteComponent     BaseDecorator  ------------------+
   + operation()         - wrappee : Component
                         + operation() { wrappee.operation() }
                              ^             ^
                              |             |   (extends)
                     DecoratorA        DecoratorB
                     + operation()     + operation()
                     { extra; super.operation(); extra }
```

- **Structure:** `Component` (interface), `ConcreteComponent`, `BaseDecorator` (abstract), and two or more concrete decorators.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Component` | interface | The operation the core and every layer share |
  | `ConcreteComponent` | class | The plain core object; the stack always ends here |
  | `BaseDecorator` | abstract class, implements `Component` | Stores `wrappee` once and forwards the call by default |
  | `DecoratorA`, `DecoratorB` | classes, extend `BaseDecorator` | Add work before or after `super.operation()` |

- **Hook:** *"Wrap, add, pass on."* Russian dolls: each doll holds exactly one doll inside.
- **Connections:** `ConcreteComponent` and `BaseDecorator` implement `Component`. `BaseDecorator` holds **one** `Component`. Concrete decorators extend `BaseDecorator`.
- **Key visual cue:** the has-a arrow goes **back up to the interface**, not to a concrete class. That is why a decorator can wrap another decorator: `new A(new B(new Concrete()))`. There is also a second inheritance level under `BaseDecorator`.
- **Must-have reference:** `BaseDecorator --> Component` (the interface), multiplicity `1`.
- **Repo names:** `DataSource`, `FileDataSource`, `DataSourceDecorator` (field `wrappee : DataSource`), `EncryptionDecorator`, `CompressionDecorator`.

### 2.4 Composite

```
Client ----> Component <<interface>>  <----------------+
             + operation()                             |  children (0..*)
              ^            ^                           |
              :            :                           |
            Leaf        Composite  <>------------------+
       + operation()    - children : List<Component>
                        + add(c), remove(c)
                        + operation() { for each child: child.operation() }
```

- **Structure:** `Component` (interface), `Leaf`, `Composite`.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Component` | interface | The operation single items and groups share |
  | `Leaf` | class | A single item; does the work itself; has no children |
  | `Composite` | class, implements `Component` | Holds `List<Component>`, has `add()` and `remove()`, calls every child and combines the results |
  | `Client` | class | Treats one leaf and a whole tree the same way |

- **Hook:** *"A box of boxes answers like one box."* Ask a folder its size and it asks everything inside.
- **Connections:** `Leaf` and `Composite` implement `Component`. `Composite` holds a **list** of `Component` (diamond at `Composite`, `0..*` at the other end).
- **Key visual cue:** the same loop back to the interface as Decorator, but with `*` instead of `1`, and `add()`/`remove()` methods on `Composite`.
- **Must-have reference:** `Composite o--> "0..*" Component`.
- **Repo names:** `IFileSystemItem`, `File` (Leaf), `Folder` (field `children : List<IFileSystemItem>`).

### 2.5 Chain of Responsibility

```
Client ----> Handler (abstract)  <--------------+
             - next : Handler                   |  next (0..1)
             + setNext(h : Handler)  -----------+
             + handle(request)
             { if canHandle: do it; else if next != null: next.handle(request) }
                 ^             ^
                 |             |   (extends)
           HandlerA       HandlerB
```

- **Structure:** `Handler` (abstract class, or an interface plus a base class) and two or more concrete handlers.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Handler` | interface or abstract class | Declares `handle(request)` and `setNext(handler)` |
  | `BaseHandler` | abstract class | Stores `next`; by default passes the request on |
  | `HandlerA`, `HandlerB` | classes, extend `BaseHandler` | Handle the request if they can; otherwise pass it to `next` |
  | `Client` | class | Builds the chain and sends the request to the **first** handler only |

- **Hook:** *"Not mine? Pass it on."* A call-centre: front desk, then supervisor, then manager, and it stops at whoever solves it.
- **Connections:** `Handler` holds a reference to **its own type**, called `next`. Concrete handlers extend `Handler`.
- **Key visual cue:** a **self-loop** arrow on `Handler` with `0..1`. There is no separate wrapped class: every node in the chain is a handler.
- **Must-have reference:** `- next : Handler`, `0..1`. `null` ends the chain.
- **Repo names:** `ComponentWithContextualHelp` (interface), `Component` (field `container : Component` is the `next` link), `Container`, `Button`, `Panel`, `Dialog`, `Window`. Here "next" is the parent in the UI tree, so help moves **up**: `Button -> Panel -> Dialog`.

### 2.6 Observer

```
Subject / Publisher                          Observer <<interface>>
- observers : List<Observer>  <>---------->  + update(data)
+ subscribe(o), unsubscribe(o)        0..*        ^        ^
+ notifyObservers()                               :        :
{ for each o: o.update(data) }          ConcreteObserverA  ConcreteObserverB
```

- **Structure:** `Subject` (often a concrete class), `Observer` (interface), two or more concrete observers.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Subject` (publisher) | class | Keeps the list; has `subscribe()`, `unsubscribe()`, `notify()` |
  | `Observer` | interface | One method: `update(data)` |
  | `ObserverA`, `ObserverB` | classes, implement `Observer` | Each reacts in its own way; they do not know each other |
  | `Client` | class | Creates observers and subscribes them |

- **Hook:** *"One shouts, every subscriber hears."* A YouTube channel and its subscribers.
- **Connections:** `Subject` holds a **list** of `Observer`. Concrete observers implement `Observer`.
- **Key visual cue:** a list, like Composite, but the list points to a **different** interface. `Subject` does **not** implement `Observer`, so there is no loop back.
- **Must-have reference:** `Subject o--> "0..*" Observer`, plus `subscribe()` and `unsubscribe()`.
- **Repo names:** EventManager: `EventManager` (field `Map<String, List<EventListener>>`), `EventListener`, `LogOpenListener`, `EmailNotificationListener`; `Editor` owns an `EventManager`. StockMonitoring: `PriceTracker` (field `List<StockObserver>`), `StockObserver`, `Dashboard`, `PriceAlert`.

### 2.7 Strategy

```
Client ---> Context                               Strategy <<interface>>
            - strategy : Strategy  ------------>  + execute(data)
            + setStrategy(s : Strategy)    1         ^          ^
            + doWork() { strategy.execute(data) }    :          :
                                            ConcreteStrategyA  ConcreteStrategyB
```

- **Structure:** `Context`, `Strategy` (interface), two or more concrete strategies.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `Context` | class | Holds **one** strategy, calls it, and has `setStrategy()` to swap it |
  | `Strategy` | interface | One method for the algorithm, such as `execute(data)` |
  | `StrategyA`, `StrategyB` | classes, implement `Strategy` | One whole algorithm each; they do not know each other |
  | `Client` | class | Picks the strategy and gives it to the context |

- **Hook:** *"Same car, change gear."* The car (context) stays; the gear (strategy) changes while you drive.
- **Connections:** `Context` holds **one** `Strategy`. Concrete strategies implement `Strategy`.
- **Key visual cue:** like Observer, but with multiplicity `1` and a `setStrategy()` setter. `Context` does **not** implement `Strategy`.
- **Must-have reference:** `Context --> "1" Strategy`, with a setter or constructor parameter so it can be swapped.
- **Repo names:** `Navigator --> RouteStrategy` (`RoadStrategy`, `WalkingStrategy`, `PublicTransportStrategy`, `CyclistStrategy`); `Order` / checkout `--> PayStrategy` (`PayByPayPal`, `PayByCreditCard`).

### 2.8 Template Method

```
AbstractClass  (abstract)
+ templateMethod()  {final}    { step1(); step2(); hook(); }
# step1()   (abstract, italic)
# step2()   (abstract, italic)
# hook()    (empty default, optional override)
        ^                 ^
        |  (extends)      |
  ConcreteClassA     ConcreteClassB
  # step1()          # step1()
  # step2()          # step2()
```

- **Structure:** two or three boxes: `AbstractClass` and one or more `ConcreteClass`.
- **Components:**

  | Role | Kind | Its job, in one line |
  | :--- | :--- | :--- |
  | `AbstractClass` | abstract class | `final templateMethod()` fixes the order; shared steps written once; abstract steps; hooks with empty defaults |
  | `ConcreteClassA`, `B` | classes, extend `AbstractClass` | Fill in the abstract steps and may override hooks; cannot change the order |
  | `Client` | class | Calls `templateMethod()` on a concrete class |

- **Hook:** *"The recipe is fixed; you fill in the blanks."* The base class says when; the subclass says how.
- **Connections:** concrete classes extend `AbstractClass` (solid line, hollow triangle). No has-a arrows and no outside interface.
- **Key visual cue:** look inside `AbstractClass`. A concrete `final templateMethod()` sits next to *italic* abstract steps. The subclasses list the same steps in normal font, which means they implement them.
- **Must-have reference:** none. The must-have is the **`final` template method calling abstract steps**.
- **Repo names:** `DataMiner` (`final mine()`), `DocDataMiner`, `CsvDataMiner`, `PdfDataMiner`. `Network` (`post()`), `Facebook`, `Twitter`.

---

## 3. Side-by-side diagram comparison tables

Each table compares patterns that people mix up. Rows are UML elements, so you can check a diagram line by line.

### 3.1 Adapter vs Proxy vs Template Method

| UML element              | Adapter (object adapter)                                                                             | Proxy                                                                                                | Template Method                                                                        |
| :----------------------- | :--------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------- |
| Primary relationship | Association (`Adapter --> Adaptee`) | Association (`Proxy --> RealSubject`) | Generalization (`AbstractClass <\|-- ConcreteClass`) |
| Interface implementation | `Adapter` implements `Target`; wraps an `Adaptee` that does **not** implement `Target` | `Proxy` implements `Subject`; wraps `RealSubject`, which **also** implements `Subject` | No outside interface; an `AbstractClass` and its subclasses                          |
| Method signatures        | `Adapter.request()` calls `adaptee.specificRequest()` (different names)                          | `Proxy.request()` calls `realSubject.request()` (same name)                                      | `templateMethod()` calls abstract `step1()`, `step2()` that subclasses implement |
| Flow of control          | Horizontal: Client -> Adapter -> Adaptee                                                             | Horizontal: Client -> Proxy -> RealSubject                                                           | Vertical: base class calls down into subclass                                          |
| Shape to remember        | A line going **out sideways** to a stranger                                                    | A **triangle** (Subject, Proxy, RealSubject)                                                   | A **tree** with no side arrows                                                   |

### 3.2 The three wrappers: Adapter vs Proxy vs Decorator

| UML element                                           | Adapter                         | Proxy                                             | Decorator                             |
| :---------------------------------------------------- | :------------------------------ | :------------------------------------------------ | :------------------------------------ |
| Does the wrapper implement the client's interface?    | Yes (`Target`)                | Yes (`Subject`)                                 | Yes (`Component`)                   |
| Does the wrapped class implement that same interface? | **No**                    | Yes                                               | Yes                                   |
| Field type                                            | Concrete `Adaptee`            | Usually concrete `RealSubject` (or `Subject`) | **Interface** `Component`     |
| Multiplicity                                          | 1                               | 1 or 0..1                                         | 1                                     |
| Can it wrap another wrapper of its own kind?          | No                              | Rarely                                            | **Yes, by design** (stacking)   |
| Extra inheritance level? | No | No | Yes: `BaseDecorator <\|-- DecoratorA, B` |
| Who creates the wrapped object?                       | Client passes it in             | Often the proxy itself (lazy)                     | Client passes it in                   |
| Method name inside                                    | Different (`specificRequest`) | Same                                              | Same, with extra work before or after |
| Purpose                                               | Fix an interface mismatch       | Control access to the real object                 | Add behaviour in layers               |

### 3.3 The self-referencing patterns: Decorator vs Composite vs CoR

All three have a class that holds a reference to the same type it belongs to. Look at the multiplicity and at who runs.

| UML element                | Decorator                            | Composite                                  | Chain of Responsibility                             |
| :------------------------- | :----------------------------------- | :----------------------------------------- | :-------------------------------------------------- |
| Field                      | `wrappee : Component`              | `children : List<Component>`             | `next : Handler`                                  |
| Multiplicity               | exactly 1                            | 0..*                                       | 0..1                                                |
| Where the field lives      | `BaseDecorator` only               | `Composite` only (not `Leaf`)          | Every handler (in the base class)                   |
| Structure built at runtime | A straight stack                     | A tree                                     | A straight line                                     |
| Who does the work          | **Every** layer, then the core | **Every** child, results combined    | **The first** handler that can; the rest skip |
| End of structure           | The `ConcreteComponent`            | Leaves                                     | `next == null` (or a fallback handler)            |
| Signature methods          | Constructor takes `Component`      | `add()`, `remove()`, `getChildren()` | `setNext()`, `handle()`                         |

### 3.4 "Holds an interface" patterns: Strategy vs Observer vs Proxy

| UML element                              | Strategy                         | Observer                                         | Proxy                                      |
| :--------------------------------------- | :------------------------------- | :----------------------------------------------- | :----------------------------------------- |
| Holder                                   | `Context`                      | `Subject`                                      | `Proxy`                                  |
| Does the holder implement the held type? | No                               | No                                               | **Yes** (both implement `Subject`) |
| Multiplicity                             | 1                                | 0..*                                             | 1                                          |
| Methods on holder                        | `setStrategy()`                | `subscribe()`, `unsubscribe()`, `notify()` | Same methods as `Subject`                |
| When the held object is called           | When Context needs the algorithm | When Subject's state changes                     | After the proxy's check                    |
| Swap at runtime                          | Replace the one strategy         | Add or remove observers                          | Usually fixed                              |

### 3.5 Varying an algorithm: Strategy vs Template Method

| UML element                | Strategy                                 | Template Method                                              |
| :------------------------- | :--------------------------------------- | :----------------------------------------------------------- |
| Core relationship | Composition (`Context --> Strategy`) | Inheritance (`AbstractClass <\|-- ConcreteClass`) |
| Top type                   | Interface                                | Abstract class                                               |
| What varies                | The **whole** algorithm            | Some **steps** of one algorithm                        |
| Who keeps the step order   | Each strategy, on its own                | The `final` template method in the base class              |
| Who calls the varying code | `Context`                              | `templateMethod()` in the base class (Hollywood Principle) |
| When the choice is made    | Any time (`setStrategy()`)             | When the object is created (`new CsvDataMiner()`)          |
| Duplicate code risk        | Shared steps may repeat in each strategy | Shared steps written once in the base class                  |

### 3.6 Who receives the call: Observer vs CoR vs Decorator

| UML element                             | Observer                              | Chain of Responsibility    | Decorator                     |
| :-------------------------------------- | :------------------------------------ | :------------------------- | :---------------------------- |
| Reference shape                         | 1 subject -> many observers (fan-out) | 1 handler -> 1 next (line) | 1 wrapper -> 1 wrappee (line) |
| How many receivers act                  | All                                   | One (the first that can)   | All, in order                 |
| Can a receiver stop the rest?           | No                                    | Yes, by not passing on     | Not normally                  |
| Do receivers know each other?           | No                                    | Each knows only `next`   | Each knows only `wrappee`   |
| Same interface for sender and receiver? | No                                    | Yes (all are handlers)     | Yes (all are components)      |

### 3.7 All 8 diagrams side by side

All 8 diagrams share the same skeleton: a client depends on one top type, and two or more classes sit under it. They differ in only four things, which are the columns below.

| Pattern | Top type | Has-a arrow: holder -> target | How many | Does the holder implement the target type? | Extra methods that give it away | Call direction |
| :--- | :--- | :--- | :---: | :---: | :--- | :--- |
| Adapter | interface `Target` | `Adapter` -> `Adaptee` (outside the tree) | 1 | No: the adaptee is a stranger | `request()` calls `specificRequest()` | sideways, once |
| Proxy | interface `Subject` | `Proxy` -> `RealSubject` (sibling) | 1 or 0..1 | Both implement `Subject` | none; same methods as `Subject` | sideways, once |
| Decorator | interface `Component` | `BaseDecorator` -> `Component` | 1 | Yes | constructor takes a `Component` | down the stack, every layer |
| Composite | interface `Component` | `Composite` -> `Component` | 0..* | Yes | `add()`, `remove()` | down the tree, every child |
| CoR | `Handler` | `Handler` -> `Handler` (self) | 0..1 | Yes | `setNext()` | along the line, stops at first |
| Observer | interface `Observer` | `Subject` -> `Observer` | 0..* | No | `subscribe()`, `unsubscribe()`, `notify()` | fan out, every observer |
| Strategy | interface `Strategy` | `Context` -> `Strategy` | 1 | No | `setStrategy()` | sideways, the one chosen |
| Template Method | abstract class | none | - | - | `final templateMethod()` | up and down inside one tree |

**What they share:**

- **All 8:** the client depends on the top type, never on a concrete class.
- **7 of 8 (all but Template Method):** one has-a arrow does the work.
- **Holder implements the target type:** Proxy, Decorator, Composite and CoR. The client cannot tell the wrapper from what it wraps.
- **Holder does not implement it:** Adapter, Observer and Strategy. The holder is a different kind of thing from what it holds.
- **Multiplicity 1:** Adapter, Proxy, Decorator, Strategy. **0..1:** CoR, and a lazy Proxy. **0..\*:** Composite, Observer.

**What tells them apart:** change one knob and you get a different pattern.

- Decorator with `1` changed to `*` gives **Composite**.
- Composite whose list points to a different interface gives **Observer**.
- Observer with `*` changed to `1` and a setter added gives **Strategy**.
- Proxy whose wrapped class stops implementing `Subject` gives **Adapter**.
- Decorator whose field may be `null` and whose layers may stop the call gives **CoR**.
- Strategy with the field removed and the algorithm moved into subclasses gives **Template Method**.

---

## 4. Where each pattern uses inheritance

Inheritance appears in all 8 diagrams, but it does different jobs. Sort the patterns into three groups.

### 4.1 Group A: inheritance **is** the pattern

The behaviour changes because you pick a different subclass. Remove inheritance and the pattern is gone.

| Pattern                   | Tree                                          | What the subclass supplies               |
| :------------------------ | :-------------------------------------------- | :--------------------------------------- |
| Template Method | `AbstractClass <\|-- ConcreteClassA, B` | The varying steps (`step1()`, `step2()`) |
| Class Adapter (rare form) | `Adapter extends Adaptee implements Target` | Reuses `Adaptee` code by inheriting it |

### 4.2 Group B: inheritance gives a **shared type** so objects can be swapped

The real work comes from holding a reference (composition). Inheritance, usually `implements`, only makes the objects interchangeable behind one type.

| Pattern          | Tree        | Why the shared type is needed |
| :--------------- | :---------- | :---------------------------- |
| Strategy | `Strategy <\|.. ConcreteStrategyA, B` | `Context` can hold any of them in one field |
| Observer | `Observer <\|.. ConcreteObserverA, B` | `Subject` keeps them all in one list |
| Adapter (object) | `Target <\|.. Adapter` | Client sees the adapter as a normal `Target` |
| Proxy | `Subject <\|.. Proxy`, `Subject <\|.. RealSubject` | Client cannot tell the proxy from the real object |

### 4.3 Group C: inheritance gives a shared type **and** the class refers back to it (recursion)

| Pattern   | Tree         | Depth                                 | The recursive field                 |
| :-------- | :----------- | :------------------------------------ | :---------------------------------- |
| Decorator | `Component <\|.. ConcreteComponent`, `Component <\|.. BaseDecorator <\|-- DecoratorA, B` | 2 | `wrappee : Component` (1) |
| Composite | `Component <\|.. Leaf`, `Component <\|.. Composite` | 1 | `children : List<Component>` (0..*) |
| CoR | `Handler <\|-- BaseHandler <\|-- HandlerA, B` (repo: `Component <\|-- Button`, `Component <\|-- Container <\|-- Panel, Dialog`) | 2 | `next : Handler` (0..1) |

### 4.4 Inheritance depth at a glance

```
Depth 1 (one level) : Template Method, Strategy, Observer, Adapter, Proxy, Composite
Depth 2 (two levels): Decorator (Component > BaseDecorator > ConcreteDecorator)
                      CoR       (Handler > BaseHandler > ConcreteHandler)
```

A second level under an abstract base class appears when the base class holds a field (`wrappee`, `next`) that every subclass needs. The base class stores the reference once, so each subclass only adds its own behaviour.

### 4.5 Inheritance vs composition in one line each

| Pattern         | Main mechanism                | Behaviour fixed when?        |
| :-------------- | :---------------------------- | :--------------------------- |
| Template Method | Inheritance                   | When you choose the subclass |
| Strategy        | Composition                   | Any time (`setStrategy()`) |
| Observer        | Composition (list)            | Any time (`subscribe()`)   |
| CoR             | Composition (`next`)        | When the chain is wired      |
| Decorator       | Composition (`wrappee`)     | When the stack is built      |
| Composite       | Composition (`children`)    | When the tree is built       |
| Proxy           | Composition (`realSubject`) | Usually fixed                |
| Adapter         | Composition (`adaptee`)     | Fixed                        |

Only Template Method relies on inheritance for its behaviour. The other seven prefer composition, which is the GoF advice "favour composition over inheritance".

---

## 5. What the interface or abstract class does in each pattern

### 5.1 Interface or abstract class? Use this rule

- Use an **interface** when the top type only promises methods: Strategy, Observer, Adapter's `Target`, Proxy's `Subject`, Composite's `Component`, Decorator's `Component`.
- Use an **abstract class** when the type must hold **shared code or a shared field**:
  - Template Method: holds the `final` algorithm.
  - Decorator: `BaseDecorator` holds `wrappee` and the default forwarding.
  - CoR: the base handler holds `next` and the default "pass it on" code.

### 5.2 The abstraction in each pattern

| Pattern         | Top abstraction   | Interface or abstract class                   | Who depends on it                   | What it hides from the client      |
| :-------------- | :---------------- | :-------------------------------------------- | :---------------------------------- | :--------------------------------- |
| Adapter         | `Target`        | interface                                     | Client                              | That a foreign class does the work |
| Proxy           | `Subject`       | interface                                     | Client                              | That a gatekeeper sits in front    |
| Decorator       | `Component`     | interface (plus abstract `BaseDecorator`)   | Client and every decorator          | How many layers are stacked        |
| Composite       | `Component`     | interface (or abstract class)                 | Client and `Composite`            | Whether it is one item or a tree   |
| CoR             | `Handler`       | abstract class (or interface plus base class) | Client and each handler             | Which handler actually answers     |
| Observer        | `Observer`      | interface                                     | Subject                             | Who is listening, and how many     |
| Strategy        | `Strategy`      | interface                                     | Context                             | Which algorithm runs               |
| Template Method | `AbstractClass` | abstract class                                | Client (calls `templateMethod()`) | Which subclass fills the steps     |

### 5.3 Who shares the interface with whom

This is the fastest way to tell the structural patterns apart.

| Pattern   | Wrapper implements the client's interface? | Wrapped object implements it too?    | So...                                              |
| :-------- | :----------------------------------------- | :----------------------------------- | :------------------------------------------------- |
| Adapter   | Yes                                        | **No**                         | The interface **changes** across the wrapper |
| Proxy     | Yes                                        | Yes                                  | Same interface, one real object behind             |
| Decorator | Yes                                        | Yes, and it may be another decorator | Same interface, stack of any depth                 |
| Composite | Yes                                        | Yes, and it may be another composite | Same interface, tree of any depth                  |

For the behavioural patterns, ask whether the holder implements the type it holds:

| Pattern         | Holder implements the type it holds?                 |
| :-------------- | :--------------------------------------------------- |
| Strategy        | No. `Context` holds a `Strategy` but is not one. |
| Observer        | No. `Subject` holds `Observer`s but is not one.  |
| CoR             | **Yes.** A handler holds the next handler.     |
| Template Method | Holds nothing.                                       |

### 5.4 Who sees which type

| Pattern         | The client talks to...             | The client never sees...                     |
| :-------------- | :--------------------------------- | :------------------------------------------- |
| Adapter         | `Target`                         | `Adaptee`                                  |
| Proxy           | `Subject`                        | Whether it got the proxy or the real subject |
| Decorator       | `Component`                      | How many decorators wrap the core            |
| Composite       | `Component`                      | Whether it holds a leaf or a whole tree      |
| CoR             | The first `Handler`              | Which handler in the chain answered          |
| Observer        | `Subject` (to subscribe)         | The other observers                          |
| Strategy        | `Context` (and picks a strategy) | The code inside the strategy                 |
| Template Method | `AbstractClass.templateMethod()` | The step order inside                        |

---

## 6. Which patterns share what: similarity families

### 6.1 Feature matrix

`Y` = yes, `-` = no, `~` = sometimes.

| Feature                                                 | Adapter | Proxy | Decorator | Composite | CoR | Observer | Strategy | Template M. |
| :------------------------------------------------------ | :-----: | :---: | :-------: | :-------: | :-: | :------: | :------: | :---------: |
| Inheritance is the core mechanism                       |    -    |   -   |     -     |     -     |  -  |    -    |    -    |      Y      |
| Holds a reference (composition)                         |    Y    |   Y   |     Y     |     Y     |  Y  |    Y    |    Y    |      -      |
| Holder implements the type it holds                     |    -    |   Y   |     Y     |     Y     |  Y  |    -    |    -    |      -      |
| Holds a collection                                      |    -    |   -   |     -     |     Y     |  -  |    Y    |    -    |      -      |
| Wrapper keeps the same interface                        |    -    |   Y   |     Y     |     Y     |  -  |    -    |    -    |      -      |
| Changes the interface                                   |    Y    |   -   |     -     |     -     |  -  |    -    |    -    |      -      |
| Behaviour can change at runtime                         |    -    |   -   |     Y     |     Y     |  Y  |    Y    |    Y    |      -      |
| Client builds the structure                             |    -    |   -   |     Y     |     Y     |  Y  |    Y    |    ~    |      -      |
| Every receiver runs                                     |    -    |   -   |     Y     |     Y     |  -  |    Y    |    -    |      -      |
| Only one receiver runs                                  |    Y    |   Y   |     -     |     -     |  Y  |    -    |    Y    |      -      |
| Replaces `if/else` on a type                          |    -    |   -   |     -     |     ~     |  Y  |    -    |    Y    |      ~      |
| Supports Open/Closed (add a class, change nothing else) |    Y    |   Y   |     Y     |     Y     |  Y  |    Y    |    Y    |      Y      |

### 6.2 The families in words

| Family                                        | Members                     | What they share                                           | What separates them                                                                      |
| :-------------------------------------------- | :-------------------------- | :-------------------------------------------------------- | :--------------------------------------------------------------------------------------- |
| **Wrappers**                            | Adapter, Proxy, Decorator   | Sit in front of another object and forward calls          | Adapter changes the interface; Proxy controls access; Decorator adds features and stacks |
| **Recursive structures**                | Decorator, Composite, CoR   | A class holds a reference to its own type                 | 1 (Decorator), many (Composite), 0..1 and may stop early (CoR)                           |
| **Holds a list**                        | Composite, Observer         | A `List<...>` field and a loop over it                  | Composite's list is its own type (tree); Observer's list is another type (fan-out)       |
| **Same interface front and back**       | Proxy, Decorator, Composite | Client cannot tell wrapper from wrapped                   | Proxy guards, Decorator adds, Composite groups                                           |
| **Swap one object to change behaviour** | Strategy, (State)           | Context holds an interface; inject another implementation | Strategy: client switches; State: the states switch themselves                           |
| **Vary an algorithm**                   | Strategy, Template Method   | Several versions of one job                               | Strategy swaps the whole job by composition; Template Method varies steps by inheritance |
| **Decouple sender from receiver**       | CoR, Observer               | Sender does not know who will act                         | CoR: one receiver; Observer: all receivers                                               |
| **Pass the call along a line**          | CoR, Decorator              | Each object knows the next one                            | CoR may stop; Decorator always goes to the end                                           |

### 6.3 Patterns that often appear together

| Combination                            | How they join                                                                  | Repo / problem                        |
| :------------------------------------- | :----------------------------------------------------------------------------- | :------------------------------------ |
| Strategy + Adapter                     | An adapter implements the `Strategy` interface for a third-party API         | Problem 3 in file 6                   |
| Proxy + Observer                       | Subject reads its data through a proxy                                         | `StockMonitoring`                   |
| Composite + CoR                        | Child-to-parent link is the chain; parent-to-children list is the tree         | `ComponentWithContextualHelp`       |
| Template Method + Decorator + Observer | Template runs fixed steps, exports through decorators, then notifies observers | Problem 1 in file 6                   |
| Template Method + Strategy             | One step of the template delegates to a strategy                               | Theory question                       |
| Decorator + Composite                  | Decorate one node of a tree (a border around a panel)                          | Theory question                       |
| Decorator + Proxy                      | A proxy guards an object that is already decorated                             | 5-pattern comparison doc, section 4.4 |

---

## 7. Why not X instead of Y: 14 confusion pairs

Each pair has the same layout:

- **Scenario that causes confusion:** a realistic exam story
- **Why it looks like both**
- **Test question:** the one question that decides it
- **Answer and why not the other**
- **Diagram difference:** what to draw differently

### 7.1 Adapter vs Proxy

- **Scenario:** "The app calls `VideoService.getVideo(id)`. Add a class in front of the YouTube library, between our code and it."
- **Why it looks like both:** both sit in front of a third-party class and forward calls.
- **Test question:** Does the third-party class already have the method our code calls, with the same signature?
- **Answer:**
  - The library already implements `VideoService` and we want caching or access checks: **Proxy**.
  - The library has `fetchClip(String url)` and we must turn our call into that: **Adapter**.
  - Why not Proxy for a mismatch: a proxy must have the same interface as the real object. If the real object does not have it, there is nothing to proxy.
- **Diagram difference:** in Proxy the wrapped class has a realization arrow to the interface (a triangle). In Adapter it does not.

### 7.2 Adapter vs Decorator

- **Scenario:** "Wrap the old `LegacyLogger` so our code can call `log(level, msg)`, and also add timestamps."
- **Why it looks like both:** both wrap one object and add code around the call.
- **Test question:** Is the main job to change the method signature, or to add behaviour to something that already has the right signature?
- **Answer:** making `LegacyLogger.write(String)` usable as `Logger.log(level, msg)`: **Adapter**. Adding timestamps to a class that **already** implements `Logger`: **Decorator**. If both are needed, use both: adapt first, then decorate the adapter.
- **Why not Decorator:** a decorator's wrappee must already implement the same interface. `LegacyLogger` does not.
- **Diagram difference:** Decorator's field points to the **interface** (`Component`). Adapter's field points to the **concrete foreign class**.

### 7.3 Proxy vs Decorator

- **Scenario:** "Add logging around every call to `ReportService`." Or: "Add a cache in front of `ReportService`."
- **Why it looks like both:** same interface on both sides, one wrapped object, code before and after the call. The UML is almost the same.
- **Test question:** Who decides it is there, and is it about **controlling access** or **adding features**?
- **Answer:**
  - Cache, lazy loading, role check, remote call: **Proxy**. The proxy often creates the real object itself, and the client usually does not choose to add it.
  - Optional features that the client mixes and stacks (`log + compress + encrypt`): **Decorator**.
  - Logging alone is a grey area. Write your assumption (see 8.3).
- **Diagram difference:** Decorator has `BaseDecorator` plus several concrete decorators, and its field points to the **interface**. Proxy is one class whose field usually points to the **concrete** `RealSubject`.
- **If you pick wrong:** a "decorator" that creates its own wrappee cannot be stacked. A "proxy" stacked five deep is a decorator.

### 7.4 Composite vs Decorator

- **Scenario:** "A menu can contain items and sub-menus. The price of a menu is the sum of its items." Versus "A coffee can have milk, then sugar, then cream added."
- **Why it looks like both:** both have a class that implements `Component` and holds `Component`.
- **Test question:** One child or many?
- **Answer:** many children, combine their results: **Composite**. One wrappee, add to its result: **Decorator**.
- **Why not Decorator for menus:** a decorator holds one object, so it cannot sum a list of items.
- **Diagram difference:** multiplicity `0..*` with `add()` and `remove()` (Composite) versus `1` with a constructor parameter (Decorator).

### 7.5 Composite vs Chain of Responsibility

- **Scenario:** "In a GUI, a button sits in a panel, inside a dialog. Pressing F1 shows the nearest help text."
- **Why it looks like both:** the objects form a tree, and the call travels through it.
- **Test question:** Does the call go **down** to all children and combine results, or **up** to one parent until someone answers?
- **Answer:** going up and stopping at the first match: **CoR**. Going down to every child: **Composite**. The repo's `ComponentWithContextualHelp` uses both: `Container` holds a `List<Component>` (Composite), and each `Component` holds its `container` as the next handler (CoR).
- **Diagram difference:** Composite: `Composite o--> 0..* Component`. CoR: `Handler --> 0..1 Handler`.

### 7.6 Chain of Responsibility vs Decorator

- **Scenario:** "An HTTP request passes through authentication, logging and compression before reaching the controller."
- **Why it looks like both:** a line of objects, each holding the next one, each with the same interface.
- **Test question:** Can one link stop the request so later links never run?
- **Answer:** authentication can reject the request and stop it: **CoR** (middleware). If every layer always runs and passes on: **Decorator**.
- **Why not Decorator for approval levels:** a manager who approves a leave request should stop it from going to the director. A decorator always forwards.
- **Diagram difference:** CoR's field is `0..1` (may be `null`) and lives in the base handler. Decorator's field is exactly `1`, and the stack ends at a `ConcreteComponent`, which is not a decorator.

### 7.7 Chain of Responsibility vs Observer

- **Scenario:** "When a support ticket arrives, the right team must deal with it." Versus "When a ticket arrives, the dashboard, the email service and the audit log must all be told."
- **Why it looks like both:** one sender, several possible receivers, and the sender does not know them.
- **Test question:** One receiver or all of them?
- **Answer:** one (the first that can): **CoR**. All: **Observer**.
- **Diagram difference:** CoR is a line (`next`, `0..1`). Observer is a fan (`List<Observer>`, `0..*`), and the subject is not an observer.

### 7.8 Chain of Responsibility vs Proxy

- **Scenario:** "Before a document opens, check that the user is logged in and has permission."
- **Why it looks like both:** both can run a check and refuse the call.
- **Test question:** Is it one fixed gatekeeper in front of one object, or a list of checks that can grow, be reordered, or end at different handlers?
- **Answer:** one guard with the same interface as `Document`: **Protection Proxy**. Several independent checks (login, role, quota, virus scan), each able to reject, wired at runtime: **CoR**.
- **Diagram difference:** Proxy points to a different class (`RealSubject`) that shares its interface. CoR points to its own type (`next : Handler`).

### 7.9 Observer vs Strategy

- **Scenario:** "The order service must send a confirmation by email, SMS or push, depending on user preference."
- **Why it looks like both:** a class holds an interface and calls it; there are several implementations.
- **Test question:** Does exactly one implementation run, chosen for this case, or do all registered ones run on an event?
- **Answer:** one chosen channel: **Strategy**. "Notify every subscribed channel when the order ships": **Observer**.
- **Why not Observer:** the word "notification" does not mean Observer. Observer needs a one-to-many subscription.
- **Diagram difference:** Strategy has multiplicity `1` and `setStrategy()`. Observer has `0..*`, `subscribe()` and `unsubscribe()`.

### 7.10 Observer vs Proxy

- **Scenario (StockMonitoring):** "Investors get price alerts. Free users see delayed prices; premium users see live prices."
- **Why it looks like both:** a class sits between the data and the users.
- **Test question:** Is the class pushing updates out to many, or guarding access to one?
- **Answer:** pushing price changes to dashboards and alerts: **Observer** (`PriceTracker`). Checking user type and caching before calling the real feed: **Proxy** (`StockFeedProxy`). The scenario needs both.
- **Diagram difference:** Observer: `PriceTracker o--> * StockObserver`. Proxy: `StockFeedProxy` and `RealStockFeed` both implement `StockFeed`.

### 7.11 Strategy vs Template Method

- **Scenario:** "Data mining reads DOC, CSV and PDF files. Each file is opened, parsed, analysed and closed, in that order."
- **Why it looks like both:** both let you vary an algorithm.
- **Test question:** Must the step order be fixed for everyone, with only some steps varying? Or is the whole algorithm swapped, possibly at runtime?
- **Answer:** fixed order, varying steps: **Template Method** (`DataMiner.mine()` is `final`). Whole algorithm swapped at runtime ("the user switches from driving to walking"): **Strategy**.
- **Why not Strategy for data mining:** each strategy would repeat open, analyse and close, and nothing would stop one from skipping `closeFile()`.
- **Why not Template Method for routes:** you cannot change an object's subclass at runtime. Switching mode would mean creating a new `Navigator`.
- **Diagram difference:** Template Method has only triangles. Strategy has a `Context --> Strategy` arrow.

### 7.12 Decorator vs Strategy

- **Scenario:** "A text editor can show text plain, spell-checked, or with grammar hints, or any mix of these." Versus "The editor saves text as TXT, PDF or HTML, chosen by the user."
- **Why it looks like both:** both change what an object does without changing its class.
- **Test question:** Do you **add** behaviour around the existing one (and can several be combined), or **replace** the core behaviour with one choice?
- **Answer:** add and combine (spell check + grammar): **Decorator**. Replace with one chosen format: **Strategy**. GoF puts it as: Decorator changes the skin, Strategy changes the guts.
- **Diagram difference:** a decorator **implements** the same interface it wraps. A context does **not** implement `Strategy`; it only holds one.

### 7.13 Template Method vs Chain of Responsibility

- **Scenario:** "A loan request goes through credit check, income check and fraud check."
- **Why it looks like both:** a series of steps run in order.
- **Test question:** Must every step run in a fixed order for every request, or can any step stop the request, and can the steps be reordered or added at runtime?
- **Answer:** fixed order, all steps run, subclasses change how a step works: **Template Method**. Any check can reject and stop, and the bank wants to add or reorder checks without touching the others: **CoR**.
- **Diagram difference:** Template Method is one class tree with no arrows. CoR has the `next` self-link.

### 7.14 Strategy vs State (outside the 8, asked often)

- **Scenario:** "A vending machine behaves differently when idle, when it has coins, and when it is out of stock."
- **Why it looks like both:** the UML is the same: `Context --> 1 Interface`, several implementations.
- **Test question:** Who changes the current object?
- **Answer:** the objects switch to each other (`HasCoinState` sets the context to `IdleState`): **State**. The client picks one and the strategies do not know each other: **Strategy**.
- **Diagram difference:** in State, concrete states usually hold a reference back to `Context` so they can call `setState()`.

### 7.15 One-line summary of all pairs

| Pair                        | Decide by                                                       |
| :-------------------------- | :-------------------------------------------------------------- |
| Adapter vs Proxy            | Does the interface change?                                      |
| Adapter vs Decorator        | Fix a signature, or add behaviour to one that already matches?  |
| Proxy vs Decorator          | Control access, or add stackable features?                      |
| Composite vs Decorator      | One child or many?                                              |
| Composite vs CoR            | Down to all children, or up until one answers?                  |
| CoR vs Decorator            | Can a link stop the rest?                                       |
| CoR vs Observer             | One receiver or all?                                            |
| CoR vs Proxy                | Many pluggable checks, or one fixed guard?                      |
| Observer vs Strategy        | All subscribers on an event, or one chosen behaviour?           |
| Observer vs Proxy           | Push out to many, or guard one?                                 |
| Strategy vs Template Method | Swap the whole algorithm, or fix the order and vary steps?      |
| Decorator vs Strategy       | Add around (combinable), or replace the core (one choice)?      |
| Template Method vs CoR      | Every step always runs in fixed order, or any step can stop it? |
| Strategy vs State           | Does the client switch, or do the objects switch themselves?    |

---

## 8. From problem text to pattern

### 8.1 Decision path for the 8 patterns

```
1. Is it about how objects are WRAPPED or COMBINED?          (Structural)
   |- existing class has the wrong interface ................ Adapter
   |- same interface, control access / cache / lazy-load .... Proxy
   |- same interface, optional features stacked in any order  Decorator
   '- part-whole tree, treat one item and a group the same .. Composite

2. Is it about BEHAVIOUR or COMMUNICATION?                    (Behavioural)
   |- request passes along until one handler takes it ....... Chain of Responsibility
   |- one change must reach many listeners .................. Observer
   |- swap the whole algorithm at runtime ................... Strategy
   '- fixed order of steps, subclasses fill some steps ...... Template Method
```

### 8.2 Words that mislead

These words appear in scenarios but do not decide the pattern on their own.

| Word in the problem                         | Can point to                    | Check this instead                                        |
| :------------------------------------------ | :------------------------------ | :-------------------------------------------------------- |
| "wrap", "wrapper"                           | Adapter, Proxy, Decorator       | Interface change? Access control? Stacking?               |
| "chain", "pipeline"                         | CoR, Decorator, Template Method | Can a link stop it? Is the order fixed in one base class? |
| "notify", "notification", "alert"           | Observer, Strategy              | Many subscribers on an event, or one chosen channel?      |
| "tree", "hierarchy", "nested"               | Composite, CoR                  | Down to all, or up until one?                             |
| "layer", "level"                            | Decorator, CoR                  | Do all layers run?                                        |
| "type", "mode", "different ways"            | Strategy, Template Method       | Swap at runtime, or fixed order with varying steps?       |
| "check", "validate"                         | CoR, Proxy, Template Method     | Pluggable checks, one guard, or a fixed step?             |
| "legacy", "third-party"                     | Adapter, Proxy                  | Does its interface match ours?                            |
| "approve", "escalate"                       | CoR                             | Almost always CoR                                         |
| "subscribe", "unsubscribe"                  | Observer                        | Almost always Observer                                    |
| "lazy", "expensive to create", "permission" | Proxy                           | Almost always Proxy                                       |
| "any combination of extras"                 | Decorator                       | Almost always Decorator                                   |

### 8.3 When a scenario fits two patterns

1. Split the story into separate requirements. Long scenarios usually need two or three patterns.
2. For each requirement, apply the test question from Part 7.
3. If it is still a grey area (logging as Proxy or Decorator, middleware as CoR or Decorator), name one, write one sentence on why, and name the other with the reason you rejected it. Examiners mark the reasoning.

Example answer for a grey area:

> I use **Decorator** for logging, because the client can add it together with compression and encryption in any order. **Proxy** would fit if logging were the only wrapper and it also controlled access to the service, but the scenario does not ask for access control.

### 8.4 Spot the pattern from the pain

Exam stories often describe the problem in the code **before** the pattern. Match the pain.

| What hurts now | Example from a question | Pattern that removes it |
| :--- | :--- | :--- |
| Our code cannot call a class because its methods, parameters or units differ, and we cannot edit it | "The SDK has `executeEuroPayment(eur)`; checkout calls `pay(usd)`" | Adapter |
| A heavy or sensitive object is created or called even when it is not needed; checks are copied before every call | "Loading every video at startup is slow"; "every method starts with `if (!isAdmin)`" | Proxy |
| One subclass for every mix of options | `CoffeeWithMilk`, `CoffeeWithMilkAndSugar`, `CoffeeWithSugarAndCream`, ... | Decorator |
| Client code full of `instanceof Folder` checks and its own recursion | "Count files, but folders can hold folders" | Composite |
| A long `if / else if` ladder where each branch is a level that may or may not handle it | `if (days <= 2) lead... else if (days <= 10) manager...` | Chain of Responsibility |
| A class calls each dependant by name, or dependants keep polling for changes | `tracker.update()` calls `dashboard.refresh(); alert.check(); log.write();` | Observer |
| A `switch` on mode or type that picks one algorithm, and it grows with each new mode | `switch (mode) { case CAR: ... case WALK: ... }` | Strategy |
| The same steps copied across classes, with only one or two steps different | `DocMiner`, `CsvMiner`, `PdfMiner` all repeat open, analyse, close | Template Method |

---

## 9. Memorise the diagrams: the must-have reference

### 9.1 Follow the has-a arrow

Find the main has-a arrow. Where it lands names the pattern.

| The has-a arrow...                                                           | Multiplicity | Pattern                 |
| :--------------------------------------------------------------------------- | :----------- | :---------------------- |
| does not exist; only inheritance triangles                                   | -            | Template Method         |
| points to an **unrelated** class that does not implement the interface | 1            | Adapter                 |
| points to a **sibling** that implements the same interface             | 1 or 0..1    | Proxy                   |
| points **back to the shared interface**                                | 1            | Decorator               |
| points **back to the shared interface**                                | 0..*         | Composite               |
| points to **its own handler type** (`next`)                          | 0..1         | Chain of Responsibility |
| points to a **different** interface                                    | 0..*         | Observer                |
| points to a **different** interface, with a setter                     | 1            | Strategy                |

### 9.2 Must-have members per pattern

If one of these is missing from your diagram, the examiner may read it as a different pattern.

| Pattern         | Must-have field                               | Must-have method                                               | Must-have relationship                 |
| :-------------- | :-------------------------------------------- | :------------------------------------------------------------- | :------------------------------------- |
| Adapter | `-adaptee : Adaptee` | `request()` calling `specificRequest()` | `Target <\|.. Adapter`, `Adapter --> Adaptee` (no line from `Adaptee` to `Target`) |
| Proxy | `-realSubject : RealSubject` | same methods as `Subject` | `Subject <\|.. Proxy`, `Subject <\|.. RealSubject`, `Proxy --> RealSubject` |
| Decorator | `-wrappee : Component` in `BaseDecorator` | constructor `(Component)` | `Component <\|.. BaseDecorator`, `BaseDecorator --> 1 Component` |
| Composite | `-children : List<Component>` | `add()`, `remove()` | `Component <\|.. Composite`, `Composite o--> 0..* Component` |
| CoR             | `-next : Handler`                           | `setNext()`, `handle()`                                    | `Handler --> 0..1 Handler`           |
| Observer        | `-observers : List<Observer>`               | `subscribe()`, `unsubscribe()`, `notify()`, `update()` | `Subject o--> 0..* Observer`         |
| Strategy        | `-strategy : Strategy`                      | `setStrategy()`, `execute()`                               | `Context --> 1 Strategy`             |
| Template Method | none | `+templateMethod() {final}`, abstract steps | `AbstractClass <\|-- ConcreteClass` |

### 9.3 Shape mnemonics

| Pattern         | Picture it as                                                                                                           |
| :-------------- | :---------------------------------------------------------------------------------------------------------------------- |
| Adapter         | **A plug converter.** A line going out sideways to a stranger who is not on the interface.                        |
| Proxy           | **A triangle.** Interface on top, proxy and real subject below, proxy points to real subject.                     |
| Decorator       | **A loop plus a second floor.** Arrow back up to the interface (`1`), with concrete decorators one level lower. |
| Composite       | **A loop with a crowd.** Arrow back up to the interface with `*`.                                               |
| CoR             | **Train carriages.** Each handler is hooked to the next one, `0..1`.                                            |
| Observer        | **A radio tower.** One subject, a list of listeners of a different type.                                          |
| Strategy        | **A socket with one plug.** Context holds one interface; the plugs can be swapped.                                |
| Template Method | **A recipe card.** The base class has the fixed recipe; subclasses only fill in the blanks.                       |

### 9.4 Draw any diagram in 60 seconds

1. Draw the **top abstraction** first (interface or abstract class). Write `<<interface>>` or the *italic* name.
2. Draw the **implementers** under it with the correct triangle (dashed for `implements`, solid for `extends`).
3. Draw the **must-have arrow** from 9.2. Write the multiplicity at the head.
4. Write the **must-have methods** from 9.2 in each box.
5. Add the **client** with an arrow to the top abstraction (or to `Context` / `Subject`), never to a concrete implementation.
6. Rename the roles with the scenario's nouns (`Target` -> `PaymentProcessor`, `Adaptee` -> `EuroPayService`).

### 9.5 Common drawing mistakes

| Mistake                                               | Why it is wrong                                | Fix                                           |
| :---------------------------------------------------- | :--------------------------------------------- | :-------------------------------------------- |
| `Adaptee` drawn implementing `Target`             | Then there is nothing to adapt; it is a Proxy  | Remove the triangle from `Adaptee`          |
| Decorator's field pointing to `ConcreteComponent`   | Decorators can no longer wrap other decorators | Point it to `Component`                     |
| Composite's field multiplicity `1`                  | That is a Decorator                            | Use `0..*` and add `add()` / `remove()` |
| `Leaf` holding children                             | Leaves have no children                        | Only `Composite` holds the list             |
| Template method not marked `final`                  | Subclasses could change the order              | Write `{final}` or "final"                  |
| Strategy with no setter or constructor parameter      | The strategy cannot be swapped                 | Add `setStrategy(Strategy)`                 |
| `Context` implementing `Strategy`                 | That makes it a wrapper, not a context         | Context only holds the strategy               |
| Observer without `unsubscribe()`                    | Observers cannot leave                         | Add `subscribe()` and `unsubscribe()`     |
| CoR without the `next` self-link                    | Requests cannot move on                        | Add `Handler --> 0..1 Handler`              |
| Proxy and `RealSubject` with different method names | That is an Adapter                             | Both implement the same `Subject`           |

---

## 10. Pick wrong, pay for it: what breaks with the wrong pattern

Part 7 shows how to choose between two patterns. This part goes the other way: take one scenario, name the right pattern, then show what actually goes wrong if you use another one. "Why not Y?" questions are marked on exactly this.

Each scenario has the same layout:

- **Scenario:** the exam story
- **Right pattern:** and the one fact that makes it right
- **A table:** "If you use..." and "What goes wrong"

### 10.1 Adapter is right

- **Scenario:** Checkout calls `PaymentProcessor.pay(double usd)`. The new provider's SDK only has `EuroPayService.executeEuroPayment(double eur)`. You cannot edit the SDK.
- **Right pattern:** **Adapter**, because the SDK does the right job behind the wrong interface.

| If you use... | What goes wrong |
| :--- | :--- |
| Proxy | A proxy must implement the **same** interface as the real object. `EuroPayService` does not implement `PaymentProcessor`, so there is nothing to proxy. The code will not compile without translation, and the translation is the adapter. |
| Decorator | A decorator wraps a `PaymentProcessor`. The SDK is not one, so it cannot be the wrappee. |
| Strategy | Strategy chooses between classes that already implement `PayStrategy`. The SDK does not, so you still need a class that converts the call. That class is the adapter. Strategy and Adapter often work together here; Strategy alone is not enough. |
| No pattern: `if (provider == EURO)` in checkout | Checkout now knows SDK details and currency rules. Every new provider means editing checkout, which breaks Open/Closed. |

### 10.2 Proxy is right

- **Scenario:** A `Video` object loads a 4K file and takes 3 seconds to create. It should load only when first played. Free users must not play premium videos.
- **Right pattern:** **Proxy** (virtual and protection), because it controls **when** and **whether** the real object is used, and keeps the same `Video` interface.

| If you use... | What goes wrong |
| :--- | :--- |
| Decorator | The client builds decorators around an object it has already created, so the 3-second load still happens up front. The access check is optional: a client can build the stack without it. |
| Adapter | There is no interface mismatch. You add a translation class that translates nothing. |
| Chain of Responsibility | You get `setNext()` wiring and a request object for one fixed check on one object. A chain also gives no lazy creation. |
| No pattern: checks inside `Video` | `Video` now mixes playback with user rules (breaks single responsibility). You cannot add caching or lazy loading without editing it. |

### 10.3 Decorator is right

- **Scenario:** A `DataSource` can be written plain, encrypted, compressed, or both, in any order the user picks at runtime.
- **Right pattern:** **Decorator**, because each option adds to the result of the one inside it, and options stack.

| If you use... | What goes wrong |
| :--- | :--- |
| Subclasses | `EncryptedSource`, `CompressedSource`, `EncryptedCompressedSource`, `CompressedEncryptedSource`, ... With n options you need up to 2^n classes, and the order is fixed when you compile. |
| Composite | Composite calls its children side by side and combines their results. Encryption must work on the **output** of compression, not next to it. |
| Chain of Responsibility | The first handler that handles the request stops it. Compression would stop encryption from running. |
| Strategy | A context holds **one** strategy, so you get encryption or compression, never both. |
| Proxy | A proxy is one fixed wrapper chosen by the system, not a stack the client builds. |

### 10.4 Composite is right

- **Scenario:** A folder's size is the total of all its files and sub-folders, at any depth.
- **Right pattern:** **Composite**, because the call must reach **every** child, and a folder must look like a file to its parent.

| If you use... | What goes wrong |
| :--- | :--- |
| Decorator | A decorator holds **one** wrappee, so a folder could hold only one item. |
| Chain of Responsibility | The chain stops at the first handler that answers. You need every child's size. |
| Observer | Observer's list holds a different type (`Observer`), not more items. An observer cannot hold its own observers, so you cannot nest, and sizes do not flow back to the subject. |
| No pattern: `instanceof` checks | The client writes `if (item instanceof Folder)` and its own recursion everywhere. A new item type, such as a shortcut, breaks all of them. |

### 10.5 Chain of Responsibility is right

- **Scenario:** A team lead approves leave up to 2 days, a manager up to 10, a director above that. HR adds or reorders levels often.
- **Right pattern:** **Chain of Responsibility**, because exactly one approver should act, and it should stop there.

| If you use... | What goes wrong |
| :--- | :--- |
| Decorator | Every layer always runs. The director would also process a 1-day request. Nothing stops the request. |
| Observer | Every approver gets the request at the same time. Two may approve it, or none may know it is theirs. |
| Template Method | The order is fixed in a `final` method in the base class. Adding a level means editing that class, and you cannot reorder levels at runtime. |
| No pattern: one `if / else if` ladder | The method grows with every level and must be edited for each change, which breaks Open/Closed. The sender knows every approver. |

### 10.6 Observer is right

- **Scenario:** When a stock price changes, the dashboard, the price alert and the logger must all update. Users can switch alerts on and off.
- **Right pattern:** **Observer**, because **all** current listeners must hear about one change, and the list changes at runtime.

| If you use... | What goes wrong |
| :--- | :--- |
| Strategy | The context holds **one** strategy, so only one listener is told. |
| Chain of Responsibility | The chain stops at the first handler that handles the update, so the others miss it. |
| No pattern: direct calls | `PriceTracker` calls `dashboard.refresh(); alert.check(); log.write();` by name. Adding SMS means editing `PriceTracker`, and a user cannot switch an alert off at runtime. |
| No pattern: polling | Each listener keeps asking "has it changed?". This wastes calls and updates arrive late. |

### 10.7 Strategy is right

- **Scenario:** A navigator plans routes by car, on foot or by bus. The user can switch mode in the middle of a trip.
- **Right pattern:** **Strategy**, because exactly **one** whole algorithm runs, and it is swapped on the **same** object at runtime.

| If you use... | What goes wrong |
| :--- | :--- |
| Template Method | The mode is fixed by the subclass when the object is created. Switching means creating a new `Navigator` and losing the current trip. |
| Decorator | Decorators add to each other. "Car wrapped in walking" means nothing; the route must be **replaced**, not added to. |
| Observer | All route algorithms would run on every change, and you would get three routes. |
| No pattern: `switch (mode)` | Every new mode, such as cycling, edits `Navigator`. The method grows and mixes all the algorithms. |

### 10.8 Template Method is right

- **Scenario:** Data mining reads DOC, CSV and PDF files. Every type must open the file, extract, parse, analyse, report and close, in that order. Only extract and parse differ.
- **Right pattern:** **Template Method**, because the order is fixed for everyone, and only some steps vary.

| If you use... | What goes wrong |
| :--- | :--- |
| Strategy | Each strategy repeats open, analyse, report and close, so the code is duplicated. Nothing forces the order: one strategy can forget `closeFile()` and leak the file. |
| Chain of Responsibility | Any link can stop the request. Here every step must run; the steps are not alternatives. |
| Decorator | The client builds the layers, so the client could build them in the wrong order or leave one out. |
| No pattern: three copied classes | A fix in `analyse()` must be made in three places, and they drift apart. |

### 10.9 One table: right pattern and the main mistake

| Scenario | Right | Most common wrong pick | The single reason it fails |
| :--- | :--- | :--- | :--- |
| SDK with the wrong method names | Adapter | Proxy | Proxy needs the same interface |
| Load a heavy object late, check rights | Proxy | Decorator | The client creates the object first; the check is optional |
| Any mix of extras | Decorator | Subclasses or Strategy | Class explosion, or only one extra at a time |
| Sum over a nested tree | Composite | Decorator | Holds one child, not many |
| Approve at the right level only | CoR | Decorator | Every layer runs; nothing stops |
| Tell every listener | Observer | Strategy | Holds only one |
| Switch algorithm mid-run | Strategy | Template Method | A subclass cannot change at runtime |
| Same steps, fixed order | Template Method | Strategy | Order not enforced, shared steps copied |

## 11. Practice questions with answers

### 11.1 Name the pattern from the diagram description

1. Class `X` implements `Shape` and has a field `inner : Shape`. `X` has two subclasses, `RedBorder` and `Shadow`.
2. Class `Report` implements `Printable` and has a field `parts : List<Printable>` and a method `add(Printable)`.
3. Class `AuthCheck` implements `Document`. It has a field `doc : SecretDocument`. `SecretDocument` also implements `Document`.
4. Class `MetricToImperial` implements `ImperialScale` and has a field `scale : MetricScale`. `MetricScale` has no relationship to `ImperialScale`.
5. Abstract class `Approver` has a field `successor : Approver` and a method `setSuccessor(Approver)`.
6. Class `Thermostat` has a field `displays : List<Display>`, where `Display` is an interface with `refresh(temp)`. `Thermostat` does not implement `Display`.
7. Class `Compressor` has a field `algo : CompressionAlgo` and a method `setAlgo(CompressionAlgo)`.
8. Abstract class `Game` has `final play()`, which calls abstract `start()`, `takeTurn()` and `end()`.
9. Class `LazyImage` implements `Image`, has a field `real : HighResImage` that starts as `null`, and creates it inside `display()`.
10. Class `Department` implements `Employee` and has `members : List<Employee>`. `getSalary()` returns the sum of all members' salaries.

**Answers:**

1. Decorator (field points to the interface, `1`, second level of subclasses).
2. Composite (list of the same interface, `add()`).
3. Proxy (both implement `Document`; field points to the concrete sibling).
4. Adapter (adaptee unrelated to the target).
5. Chain of Responsibility (self-link, `0..1`).
6. Observer (list of a different interface).
7. Strategy (one different interface, with a setter).
8. Template Method (`final` method calling abstract steps).
9. Proxy, virtual (lazy) type (`0..1`, creates the real subject itself).
10. Composite (list of the same interface, combines results).

### 11.2 Why not the other one?

1. **A file upload must pass a virus scan, a size check and a type check. Any failure rejects the file. Why CoR and not Decorator?**
   Each check can stop the upload. A decorator always forwards to the next layer.
2. **Pizza price with any number of toppings. Why Decorator and not Composite?**
   Each topping wraps one pizza and adds to its price. Nothing holds a list of children to combine. (Composite fits a combo meal that holds several items.)
3. **A heavy 3D model should load only when first shown. Why Proxy and not Decorator?**
   The goal is to control when the real object is created. The proxy creates it itself. Nothing is stacked.
4. **Payroll calculates pay the same way for everyone (gross, tax, deductions, net), but tax rules differ for full-time and contract staff. Why Template Method and not Strategy?**
   The four-step order is fixed for everyone and only one step varies. Template Method locks the order with `final`. (If the tax rule had to change at runtime for the same employee object, a Strategy for the tax step would fit better.)
5. **A map app lets the user switch between car, walk and bus at any moment. Why Strategy and not Template Method?**
   The choice changes at runtime on the same `Navigator`. A subclass cannot be changed after the object is created.
6. **A news site sends each new article to every subscriber. Why Observer and not CoR?**
   All subscribers must get it. CoR would stop at the first one.
7. **The app talks to an XML-only stock service, but our analytics library needs JSON. Why Adapter and not Proxy?**
   The interfaces differ. A proxy must have the same interface as the real object.
8. **Only admins may delete documents. Why Proxy and not Adapter?**
   The interface stays the same (`delete()`); only access is checked. Nothing is translated.
9. **A camera app lets the user add any mix of filters (sepia, blur, frame) to a photo. Why Decorator and not Strategy?**
   Filters are combined, and each one adds to the result of the one inside it. A strategy picks exactly one algorithm.
10. **A folder's size is the total of its files and sub-folders. Why Composite and not CoR?**
    The call must go down to every child and add up the results. CoR would stop at the first handler that answers.

### 11.3 Spot the mistake in the diagram

1. `Folder` implements `Item` and has `child : Item` (multiplicity 1) with `add(Item)`.
   **Mistake:** multiplicity must be `0..*` (`List<Item>`). With 1 it has the Decorator shape.
2. `CachedImage` implements `Image` and has `real : Image`. The diagram also shows `CachedImage` extended by `BorderedCachedImage` and `ShadowCachedImage`.
   **Mistake:** concrete wrappers that add features mean Decorator. If the intent is caching, remove the subclasses and keep one proxy.
3. `ReportGenerator` (abstract) has a public non-final `generate()` that calls abstract `fetch()` and `format()`.
   **Mistake:** `generate()` should be `final`, or a subclass can reorder or skip steps.
4. `Navigator` implements `RouteStrategy` and has `strategy : RouteStrategy`.
   **Mistake:** the context must not implement the strategy interface. Remove the triangle from `Navigator`.
5. `PdfAdapter` implements `Document` and has `pdf : PdfLib`. `PdfLib` also implements `Document`.
   **Mistake:** if `PdfLib` already implements `Document`, no adapter is needed. Either remove the triangle from `PdfLib` or call the class a Proxy.
