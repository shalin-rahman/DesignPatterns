# Refactoring Guru: Navigator — Strategy Design Pattern

A clean, production-grade Java implementation of the **Strategy** behavioural design pattern based on Refactoring Guru's classic **Navigator** travel routing architecture.

> **Source:** [Refactoring Guru — Strategy Pattern](https://refactoring.guru/design-patterns/strategy)
> **Category:** Behavioural Design Pattern — Behavioural patterns deal with communication and dynamic assignment of responsibilities between objects. The **Strategy** pattern defines a family of interchangeable routing algorithms, encapsulates each one inside a dedicated class implementing a common interface, and makes their objects interchangeable within the `Navigator` context at runtime.

---

## 1. Component Definitions

| Component                             | Pattern Role                           | File                                                            | Responsibility                                                                                                                                                |
| :------------------------------------ | :------------------------------------- | :-------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **`RouteStrategy`**           | **Strategy Interface**           | [`RouteStrategy.java`](RouteStrategy.java)                     | Declares the common contract (`buildRoute(Point origin, Point destination)`) implemented by all transport routing algorithms.                               |
| **`RoadStrategy`**            | **Concrete Strategy**            | [`RoadStrategy.java`](RoadStrategy.java)                       | Calculates vehicle driving routes via highways and arterial roads, accounting for speed limits, toll options, and vehicle-accessible roadways.                |
| **`WalkingStrategy`**         | **Concrete Strategy**            | [`WalkingStrategy.java`](WalkingStrategy.java)                 | Calculates pedestrian walking routes via sidewalks, pedestrian plazas, and park paths while avoiding motorways.                                               |
| **`PublicTransportStrategy`** | **Concrete Strategy**            | [`PublicTransportStrategy.java`](PublicTransportStrategy.java) | Calculates transit routes utilizing subway/metro lines, city bus corridors, and scheduled transfer interchanges.                                              |
| **`CyclistStrategy`**         | **Concrete Strategy**            | [`CyclistStrategy.java`](CyclistStrategy.java)                 | Calculates bicycle routes prioritizing dedicated cycle tracks, residential streets, and flat elevation profiles.                                              |
| **`Point`**                   | **Domain Entity / Value Object** | [`Point.java`](Point.java)                                     | Represents geolocation map coordinates (`name`, `latitude`, `longitude`) with spherical distance heuristics.                                            |
| **`Route`**                   | **Output DTO**                   | [`Route.java`](Route.java)                                     | Encapsulates computed route details (`origin`, `destination`, `transportMode`, `distanceKm`, `estimatedMinutes`, `checkpoints`, `summary`).     |
| **`Navigator`**               | **Context**                      | [`Navigator.java`](Navigator.java)                             | Maintains a reference to the active `RouteStrategy`, delegates route calculations, and allows dynamic runtime strategy swapping via `setRouteStrategy()`. |
| **`Main`**                    | **Client Driver**                | [`Main.java`](Main.java)                                       | Demonstrates multi-modal routing (Car, Walking, Transit, Bike) and dynamic runtime strategy swapping during traffic congestion events.                        |

---

## 2. Core Concepts

### Problem Statement

> **Core Dilemma:** A smart navigation application plans travel routes between two map coordinates across multiple transportation modes: driving (highways and tolls), walking (sidewalks and parks), public transit (subways and buses), and cycling (protected bike paths). Each mode requires a radically different pathfinding algorithm and heuristics.
>
> **Key Symptoms & Failure Modes:**
>
> - **Monolithic God Class (`Navigator`):** Cramming driving graphs, pedestrian constraints, transit timetables, and bicycle elevation profiles into one class creates a bloated, unmaintainable codebase.
> - **Open/Closed Principle (OCP) Violation:** Introducing a new transport mode (e.g., Electric Scooters or Rideshare) requires modifying existing routing logic, risking bugs and regressions across already-tested modes.
> - **Inflexible Runtime Switching:** Users cannot seamlessly hot-swap transport modes (e.g., switching from car to metro during traffic gridlock) without evaluating cumbersome conditional branches.
>
> **Root Cause:** Hardcoding multiple algorithmic variants inside the context class using conditional branching rather than encapsulating each algorithm into an interchangeable, standalone strategy object.

### Detailed Problem Context: Monolithic Routing Code in Navigation Apps

A smart travel app initially launches with road navigation for cars. Later, users demand walking directions, followed by public transit routes, and eventually bicycle greenways. Without the Strategy pattern, all these heterogeneous algorithms get crammed directly into the `Navigator` class:

```java
// Anti-Pattern: Monolithic Routing & Conditional Explosion
class Navigator {
    public Route buildRoute(Point a, Point b, String mode) {
        if (mode.equals("CAR")) {
            // 200 lines of road graphs, highway speed calculations, tollway algorithms...
        } else if (mode.equals("WALK")) {
            // 150 lines of pedestrian footpaths, sidewalk safety checks, stair avoidance...
        } else if (mode.equals("TRANSIT")) {
            // 300 lines of timetable queries, train schedules, bus transfer heuristics...
        } else if (mode.equals("BIKE")) {
            // 180 lines of cycle lane detection, elevation profiles, slope calculations...
        }
    }
}
```

#### Why Naive Solutions Fail

- **Violates Open/Closed Principle (OCP)**: Every time a new transport mode (e.g., Electric Scooters, Sightseeing Tours, Rideshare) is added or modified, the `Navigator` class must be edited, risking regressions in core routing logic.
- **Code Bloat & God Class Anti-Pattern**: The `Navigator` becomes enormous, tightly coupled to dozens of distinct transport data structures, maps, and APIs.
- **Lack of Dynamic Flexibility**: Switching routing modes on-the-fly requires re-evaluating nested conditionals, making the UI clunky and difficult to maintain.

```mermaid
classDiagram
    class Main["Client: Main"]
    class Navigator["Context: Navigator"]
    class RouteStrategy {
        <<interface>>
    }
    class RoadStrategy
    class WalkingStrategy
    class PublicTransportStrategy
    class CyclistStrategy

    Main --> Navigator : configures & calls planRoute()
    Navigator o--> RouteStrategy : owns via composition
    RouteStrategy <|.. RoadStrategy : implements
    RouteStrategy <|.. WalkingStrategy : implements
    RouteStrategy <|.. PublicTransportStrategy : implements
    RouteStrategy <|.. CyclistStrategy : implements
```

### Solution: Strategy Pattern

- **Algorithm Encapsulation**: Each routing algorithm is isolated in its own strategy class (`RoadStrategy`, `WalkingStrategy`, `PublicTransportStrategy`, `CyclistStrategy`).
- **Context Delegation**: The `Navigator` context references `RouteStrategy` generically; it does not know or care which transport mode is currently executing.
- **Dynamic Hot-Swapping**: The user can switch from Car to Transit or Walking with a single call to `navigator.setRouteStrategy(...)`.

### Architectural Principles Applied

- **Favor Composition over Inheritance**: Instead of subclassing `CarNavigator` or `BikeNavigator`, the `Navigator` composes an interchangeable `RouteStrategy`.
- **Open/Closed Principle (OCP)**: New routing strategies (e.g., `CarpoolStrategy`, `ScenicStrategy`) can be added without changing `Navigator` or existing strategies.
- **Single Responsibility Principle (SRP)**: `Navigator` manages app-level routing coordination; each strategy focuses solely on its mode-specific routing algorithms.
- **Dependency Inversion Principle (DIP)**: `Navigator` depends upon the abstraction `RouteStrategy`, not concrete routing implementations.

---

## 3. Implementation Details as per Pattern

### 1. Strategy Interface (`RouteStrategy`)
Think of this as a universal plug socket for directions: *"Give me a start point and an end point, and hand back a `Route`."* It doesn't care whether you travel by car, foot, bus, or bike.

```java
public interface RouteStrategy {
    Route buildRoute(Point origin, Point destination);
}
```

### 2. Concrete Strategies
Each travel mode lives in its own separate class with its own math and rules. Adding a new mode (like Electric Scooter) means creating one new file instead of touching existing driving or walking code.

- **`RoadStrategy`**: Accounts for highway speeds (65 km/h vs 45 km/h non-toll), expressways (I-95), and vehicle road curvature (~1.25x direct distance).
- **`WalkingStrategy`**: Optimizes for footpaths, pedestrian plazas, and park walkways (~1.10x direct distance at 4.8 km/h).
- **`PublicTransportStrategy`**: Schedules train/metro stops and bus lines, factoring in fixed timetable buffers (+7 mins transfer time).
- **`CyclistStrategy`**: Targets dedicated cycleways and protected greenways (~1.15x direct distance at 18.0 km/h).

### 3. Context Class (`Navigator`)
`Navigator` is the GPS screen the user interacts with. It doesn't know how to calculate any route itself—it just holds one `RouteStrategy` object and delegates the job to it, letting you swap modes mid-trip with `setRouteStrategy()`.

```java
public class Navigator {
    private RouteStrategy routeStrategy;

    public void setRouteStrategy(RouteStrategy routeStrategy) {
        this.routeStrategy = routeStrategy;
    }

    public Route planRoute(Point origin, Point destination) {
        if (routeStrategy == null) {
            System.out.println("[Navigator] Error: No routing strategy configured!");
            return null;
        }
        return routeStrategy.buildRoute(origin, destination);
    }
}
```

### 4. Client Driver (`Main`)
Acts like the user tapping transport icons in a map app—testing car, walking, transit, and bike routes, and then switching from car to metro on the fly when traffic hits.

- Demonstrates 5 real-world scenarios:
  1. Car driving mode.
  2. Pedestrian walking mode.
  3. Public transit (metro & bus) mode.
  4. Bicycle cycling mode.
  5. Dynamic strategy swapping (user hits severe highway traffic $\rightarrow$ app switches from Driving to Public Transit).

---

## 4. UML Class Diagram

*Based on Refactoring Guru's Navigator architecture and synchronized with this repository's Java implementation.*

```mermaid
classDiagram
    direction TB

    class RouteStrategy {
        <<interface>>
        +buildRoute(origin: Point, destination: Point)* Route
    }

    class RoadStrategy {
        -boolean avoidTolls
        +RoadStrategy()
        +RoadStrategy(avoidTolls: boolean)
        +buildRoute(origin: Point, destination: Point) Route
    }

    class WalkingStrategy {
        +buildRoute(origin: Point, destination: Point) Route
    }

    class PublicTransportStrategy {
        +buildRoute(origin: Point, destination: Point) Route
    }

    class CyclistStrategy {
        +buildRoute(origin: Point, destination: Point) Route
    }

    class Point {
        -String name
        -double latitude
        -double longitude
        +getName() String
        +getLatitude() double
        +getLongitude() double
        +distanceTo(other: Point) double
        +toString() String
    }

    class Route {
        -Point origin
        -Point destination
        -String transportMode
        -double distanceKm
        -int estimatedMinutes
        -List~String~ checkpoints
        -String directionsSummary
        +getOrigin() Point
        +getDestination() Point
        +getTransportMode() String
        +getDistanceKm() double
        +getEstimatedMinutes() int
        +getCheckpoints() List~String~
        +getDirectionsSummary() String
        +printSummary() void
    }

    class Navigator {
        -RouteStrategy routeStrategy
        +Navigator()
        +Navigator(routeStrategy: RouteStrategy)
        +setRouteStrategy(routeStrategy: RouteStrategy) void
        +getRouteStrategy() RouteStrategy
        +planRoute(origin: Point, destination: Point) Route
    }

    class Main {
        +main(args: String[])$ void
        -printScenario(number: int, title: String, expectation: String)$ void
    }

    RouteStrategy <|.. RoadStrategy : implements
    RouteStrategy <|.. WalkingStrategy : implements
    RouteStrategy <|.. PublicTransportStrategy : implements
    RouteStrategy <|.. CyclistStrategy : implements
    Navigator o--> RouteStrategy : delegates to strategy
    RouteStrategy ..> Point : uses coordinates
    RouteStrategy ..> Route : returns calculated route
    Main ..> Navigator : configures & executes
```

---

## 5. UML Sequence Diagram

Illustrating multi-strategy execution and runtime mode switching:

```mermaid
sequenceDiagram
    autonumber
    actor Client as Main
    participant Nav as :Navigator (Context)
    participant Road as :RoadStrategy (Strategy 1)
    participant Transit as :PublicTransportStrategy (Strategy 2)

    Note over Client, Road: Scenario 1: Initial Highway Driving Route
    Client->>Nav: setRouteStrategy(roadStrategy)
    Client->>Nav: planRoute(uptownOffice, downtownMuseum)
    Nav->>Road: buildRoute(uptownOffice, downtownMuseum)
    Road-->>Nav: route (6.91 km, 6 mins via I-95)
    Nav-->>Client: route details printed

    Note over Client, Transit: Scenario 5: Dynamic Runtime Strategy Swapping
    Note over Client: Traffic Jam detected on Highway (+45 mins delay)
    Client->>Nav: setRouteStrategy(transitStrategy)
    Client->>Nav: planRoute(uptownOffice, downtownMuseum)
    Nav->>Transit: buildRoute(uptownOffice, downtownMuseum)
    Transit-->>Nav: route (7.18 km, 19 mins via Metro Red Line)
    Nav-->>Client: transit route details printed
```

---

## 6. Step-by-Step Dry Run Walkthrough

### Scenario 1: Driving Route via `RoadStrategy`

1. **Invocation**: `navigator.setRouteStrategy(new RoadStrategy(false))` $\rightarrow$ calls `planRoute(uptownOffice, downtownMuseum)`.
2. **Strategy Execution**:
   - Computes highway routing $\rightarrow$ 6.91 km at 65 km/h.
   - Checkpoints: `Uptown Corporate Tower` $\rightarrow$ `I-95 Expressway` $\rightarrow$ `Downtown Central Flyover` $\rightarrow$ `Downtown Museum`.
   - Output: ETA ~6 mins via I-95 Expressway.

---

### Scenario 2: Pedestrian Walking via `WalkingStrategy`

1. **Invocation**: `navigator.setRouteStrategy(new WalkingStrategy())` $\rightarrow$ calls `planRoute(uptownOffice, centralStation)`.
2. **Strategy Execution**:
   - Direct footpath routing $\rightarrow$ 1.05 km at 4.8 km/h walking pace.
   - Checkpoints: `Main Street Sidewalk` $\rightarrow$ `Central Botanical Park Pathway` $\rightarrow$ `University Square`.
   - Output: ETA ~13 mins. Zero vehicular hazards.

---

### Scenario 3: Public Transit via `PublicTransportStrategy`

1. **Invocation**: `navigator.setRouteStrategy(new PublicTransportStrategy())`.
2. **Strategy Execution**:
   - Transit corridor routing $\rightarrow$ 7.18 km including metro line and transit interchange.
   - Checkpoints: `Walk 300m` $\rightarrow$ `Metro Red Line (Platform 2)` $\rightarrow$ `Central Station Interchange` $\rightarrow$ `Bus Line 4B`.
   - Output: ETA ~19 mins (1 transfer).

---

### Scenario 4: Dynamic Runtime Strategy Swapping

1. **Traffic Jam Trigger**: A severe gridlock event adds 45 minutes of delay to the driving route.
2. **Strategy Hot-Swap**:
   - `navigator.setRouteStrategy(new PublicTransportStrategy())` is called dynamically without recreating the `Navigator` instance.
3. **Re-planning**: The navigator immediately recalculates the journey using subway lines, delivering an ETA of 19 mins.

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
      Strategy Pattern Demonstration: Navigator Route Planning   
=================================================================

-----------------------------------------------------------------
  Scenario 1: Driving Mode (Vehicular Highway Routing)
  Expected  : Navigator delegates to RoadStrategy -> Builds highway route with expressway checkpoints.
-----------------------------------------------------------------
[Navigator] Planning route from Uptown Corporate Tower to Downtown Museum of Art...
[RoadStrategy] Calculating driving route via roadways and expressways...
   [Route Details]
   -> Mode: Driving (Car)
   -> Distance: 6.91 km
   -> ETA: ~6 mins
   -> Checkpoints: Uptown Corporate Tower -> Interstate Express Tollway I-95 -> Downtown Central Flyover -> Downtown Museum of Art
   -> Summary: Take I-95 Expressway for 6.9 km. Moderate traffic detected.

-----------------------------------------------------------------
  Scenario 2: Walking Mode (Pedestrian Sidewalk Routing)
  Expected  : Navigator delegates to WalkingStrategy -> Builds sidewalk/park route, avoids highways.
-----------------------------------------------------------------
[Navigator] Planning route from Uptown Corporate Tower to Grand Central Terminal...
[WalkingStrategy] Calculating pedestrian walking route via sidewalks and pedestrian plazas...
   [Route Details]
   -> Mode: Walking (Pedestrian)
   -> Distance: 1.05 km
   -> ETA: ~13 mins
   -> Checkpoints: Uptown Corporate Tower -> Main Street Pedestrian Sidewalk -> Central Botanical Park Pathway -> University Square Footpath -> Grand Central Terminal
   -> Summary: Walk through Central Park footpaths and cross at designated pedestrian crosswalks. Zero vehicle hazards.

-----------------------------------------------------------------
  Scenario 3: Public Transit Mode (Metro & Bus Routing)
  Expected  : Navigator delegates to PublicTransportStrategy -> Computes subway line and transfer stops.
-----------------------------------------------------------------
[Navigator] Planning route from Uptown Corporate Tower to Downtown Museum of Art...
[PublicTransportStrategy] Calculating transit route via metro lines and bus corridors...
   [Route Details]
   -> Mode: Public Transit (Metro & Bus)
   -> Distance: 7.18 km
   -> ETA: ~19 mins
   -> Checkpoints: Uptown Corporate Tower (Walk 300m) -> Metro Red Line (Platform 2) -> Central Station Transit Interchange -> Bus Rapid Transit Line 4B -> Downtown Museum of Art
   -> Summary: Board Metro Red Line at 6th Ave, transfer at Central Station to Bus 4B. 1 transfer, reliable schedule.

-----------------------------------------------------------------
  Scenario 4: Cycling Mode (Protected Bike Lane Routing)
  Expected  : Navigator delegates to CyclistStrategy -> Computes riverfront cycleway with safe bike lanes.
-----------------------------------------------------------------
[Navigator] Planning route from Grand Central Terminal to Downtown Museum of Art...
[CyclistStrategy] Calculating cycling route via protected bike paths and greenways...
   [Route Details]
   -> Mode: Bicycle (Cycling)
   -> Distance: 5.98 km
   -> ETA: ~20 mins
   -> Checkpoints: Grand Central Terminal -> Riverfront Protected Cycleway -> Greenway Commuter Bike Corridor -> East Campus Bike Lanes -> Downtown Museum of Art
   -> Summary: Follow Riverfront Cycleway and protected greenway. Safe for all bike types with minimal vehicular conflict.

-----------------------------------------------------------------
  Scenario 5: Dynamic Runtime Strategy Swapping (Traffic Jams -> Switch to Metro)
  Expected  : Car route detects severe traffic jam -> App hot-swaps strategy to PublicTransport at runtime.
-----------------------------------------------------------------
[App Event] Traffic alert: Heavy gridlock on I-95 highway (+45 mins delay).
[User Action] Switching navigation mode from Driving to Public Transit...
[Navigator] Planning route from Uptown Corporate Tower to Downtown Museum of Art...
[PublicTransportStrategy] Calculating transit route via metro lines and bus corridors...
   [Route Details]
   -> Mode: Public Transit (Metro & Bus)
   -> Distance: 7.18 km
   -> ETA: ~19 mins
   -> Checkpoints: Uptown Corporate Tower (Walk 300m) -> Metro Red Line (Platform 2) -> Central Station Transit Interchange -> Bus Rapid Transit Line 4B -> Downtown Museum of Art
   -> Summary: Board Metro Red Line at 6th Ave, transfer at Central Station to Bus 4B. 1 transfer, reliable schedule.

=================================================================
      Navigator Strategy Demonstration Complete              
=================================================================
```

---

## 8. Cross-Pattern References & Deep Comparison

| Feature                        | **Strategy**                                               | **Template Method**                                                         | **State**                                                                                |
| :----------------------------- | :--------------------------------------------------------------- | :-------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------- |
| **Primary Intent**       | Encapsulate interchangeable algorithms and swap them at runtime. | Define invariant skeleton in base class; let subclasses override primitive steps. | Alter object behavior when its internal state changes (finite state machine).                  |
| **Coupling / Mechanism** | **Composition**: Context delegates to an interface.        | **Inheritance**: Subclasses extend an abstract class.                       | **Composition**: Context delegates to state interface; states often trigger transitions. |
| **Granularity**          | Encapsulates the entire algorithm.                               | Breaks algorithm into fine-grained primitive steps.                               | Encapsulates state-dependent behaviors across multiple operations.                             |

### Related Pattern Implementations in This Repository

| Pattern                           | Category      | Repo Project                                                                                                                                                 | Core Distinction from Navigator                                                                                                                   |
| :-------------------------------- | :------------ | :----------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Template Method**         | Behavioural   | [`template-method-design-pattern/DataMiner/`](../../template-method-design-pattern/DataMiner/README.md)                                                     | **Inheritance over Composition**: Extends an abstract class to vary steps, whereas Strategy swaps whole algorithms via interfaces.          |
| **Chain of Responsibility** | Behavioural   | [`chain-of-responsibility-design-pattern/ComponentWithContextualHelp/`](../../chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) | **Relay Delegation**: Requests travel through a chain of handlers until one resolves it; Strategy directly delegates to one chosen handler. |
| **Observer**                | Behavioural   | [`observer-design-pattern/EventManager/`](../../observer-design-pattern/EventManager/README.md)                                                             | **1-to-many subscription**: Notifies multiple observers of state changes; Strategy implements a 1-to-1 algorithm delegation.                |
| **Proxy**                   | Structural    | [`proxy-design-pattern/YouTubeManager/`](../../../Structural/proxy-design-pattern/YouTubeManager/README.md)                                                 | **Surrogate / Access control**: Proxy controls access to or caches the real subject, implementing the identical service interface.          |
| **Strategy Overview**       | Pattern Index | [`strategy-design-pattern/README.md`](../README.md)                                                                                                         | Pattern-level anatomy, trade-offs, Strategy vs State vs Template Method, and project index.                                                       |
| **Final Exam Guide**        | Exam Prep     | [`assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md`](../../../../assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md)            | Exam-ready Structural & Behavioural summary, confusion pairs, and worked problems.                                                                |
| **Comprehensive Tutorial**  | Educational   | [`docs/GoF_Design_Patterns_Restaurant_Tutorial.md`](../../../../docs/GoF_Design_Patterns_Restaurant_Tutorial.md)                                            | Full 23-pattern tutorial with real-world analogies and code examples.                                                                             |

### When to Use, Trade-offs & Exam Traps

- **Strategy vs State:** Both use composition (`has-a`), *but* `RoadStrategy`, `WalkingStrategy`, `PublicTransportStrategy`, and `CyclistStrategy` are **independent** and swapped explicitly by the client (`Navigator.setRouteStrategy()`), whereas State objects trigger transitions among themselves.
- **Trade-offs:** Satisfies **OCP** and **SRP** and supports runtime hot-swapping, though clients must understand the differences between strategies to select the right one.
