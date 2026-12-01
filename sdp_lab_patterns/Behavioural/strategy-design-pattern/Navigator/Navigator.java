/**
 * Context class maintaining a reference to the active RouteStrategy and delegating route planning.
 * Uncoupled from concrete transport algorithms; algorithms can be swapped dynamically at runtime.
 */
public class Navigator {

    private RouteStrategy routeStrategy;

    public Navigator() {
    }

    public Navigator(RouteStrategy routeStrategy) {
        this.routeStrategy = routeStrategy;
    }

    /**
     * Swaps the active routing strategy at runtime.
     *
     * @param routeStrategy The routing algorithm to activate.
     */
    public void setRouteStrategy(RouteStrategy routeStrategy) {
        this.routeStrategy = routeStrategy;
    }

    public RouteStrategy getRouteStrategy() {
        return routeStrategy;
    }

    /**
     * Plans a route from origin to destination using the active strategy.
     *
     * @param origin Starting point coordinate.
     * @param destination Target destination coordinate.
     * @return Computed Route details.
     */
    public Route planRoute(Point origin, Point destination) {
        if (routeStrategy == null) {
            System.out.println("[Navigator] Error: No routing strategy configured! Please select a mode of transport.");
            return null;
        }

        System.out.println("[Navigator] Planning route from " + origin.getName() + " to " + destination.getName() + "...");
        Route route = routeStrategy.buildRoute(origin, destination);
        route.printSummary();
        return route;
    }
}
