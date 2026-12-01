/**
 * Strategy interface declaring the routing algorithm contract.
 * Concrete strategies implement specialized calculation logic based on transportation modes.
 */
public interface RouteStrategy {

    /**
     * Calculates the optimal route from origin to destination according to this strategy's rules.
     *
     * @param origin Starting coordinate/location.
     * @param destination Target coordinate/location.
     * @return Computed Route object with distance, time, and checkpoints.
     */
    Route buildRoute(Point origin, Point destination);
}
