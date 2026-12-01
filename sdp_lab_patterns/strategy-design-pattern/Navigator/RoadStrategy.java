import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Strategy for vehicular road routing.
 * Optimizes for highway speeds, arterial thoroughfares, and avoids pedestrian-only alleys.
 */
public class RoadStrategy implements RouteStrategy {

    private final boolean avoidTolls;

    public RoadStrategy() {
        this(false);
    }

    public RoadStrategy(boolean avoidTolls) {
        this.avoidTolls = avoidTolls;
    }

    @Override
    public Route buildRoute(Point origin, Point destination) {
        System.out.println("[RoadStrategy] Calculating driving route via roadways and expressways...");
        double rawDistance = origin.distanceTo(destination);
        // Driving roads include curvature and highway access ramps (approx ~1.25x direct distance)
        double drivingDistance = Math.max(1.5, rawDistance * 1.25);
        double averageSpeedKmH = avoidTolls ? 45.0 : 65.0; // highways vs secondary roads
        int timeMinutes = (int) Math.round((drivingDistance / averageSpeedKmH) * 60.0);

        List<String> checkpoints = new ArrayList<>();
        checkpoints.add(origin.getName());
        if (avoidTolls) {
            checkpoints.add("State Highway 21 (Non-Toll)");
            checkpoints.add("Industrial Boulevard Exit");
        } else {
            checkpoints.add("Interstate Express Tollway I-95");
            checkpoints.add("Downtown Central Flyover");
        }
        checkpoints.add(destination.getName());

        String summary = "Take " + (avoidTolls ? "State Highway 21 (Tolls avoided)" : "I-95 Expressway") +
                " for " + String.format("%.1f", drivingDistance) + " km. Moderate traffic detected.";

        return new Route(origin, destination, "Driving (Car)", drivingDistance, timeMinutes, checkpoints, summary);
    }
}
