# Implementation Plan: Refactoring Guru Navigator Strategy Design Pattern

## Objective
Implement the **Strategy** behavioural design pattern in Java based on Refactoring Guru's classic **Navigator** travel routing architecture (`RouteStrategy`, `RoadStrategy`, `WalkingStrategy`, `PublicTransportStrategy`, `CyclistStrategy`, `Navigator`).

## Architecture & Components
1. **Strategy Interface (`RouteStrategy`)**:
   - Declares common method `Route buildRoute(Point origin, Point destination)`.
2. **Concrete Strategies**:
   - **`RoadStrategy`**: High-speed vehicle road routing (expressways, arterial streets, real-time traffic speeds).
   - **`WalkingStrategy`**: Safe pedestrian walking routing (sidewalks, footpaths, pedestrian plazas, avoiding highways).
   - **`PublicTransportStrategy`**: Transit routing (subway lines, bus routes, scheduled transfers).
   - **`CyclistStrategy`**: Bicycle routing (dedicated bike paths, protected cycle tracks, elevation profiles).
3. **Domain Models**:
   - **`Point`**: Geolocation coordinates (`name`, `latitude`, `longitude`).
   - **`Route`**: Computed route payload (`origin`, `destination`, `transportMode`, `distanceKm`, `estimatedMinutes`, `waypoints`, `directionsSummary`).
4. **Context Class (`Navigator`)**:
   - Maintains a reference to the active `RouteStrategy`.
   - Delegates route calculation via `buildRoute(Point origin, Point destination)`.
   - Allows runtime strategy swapping with `setRouteStrategy(RouteStrategy strategy)`.
5. **Client Driver (`Main`)**:
   - Demonstrates driving, walking, public transit, and cycling route calculations.
   - Showcases dynamic runtime strategy switching (e.g., user switches from Driving to Transit due to traffic congestion).

## Execution Milestones
1. Source Code Implementation:
   - `Point.java`, `Route.java`
   - `RouteStrategy.java`
   - `RoadStrategy.java`, `WalkingStrategy.java`, `PublicTransportStrategy.java`, `CyclistStrategy.java`
   - `Navigator.java`
   - `Main.java`
2. Compilation and verification via `javac` and `java Main`.
3. Comprehensive documentation in `README.md` following the exact repository standard.
