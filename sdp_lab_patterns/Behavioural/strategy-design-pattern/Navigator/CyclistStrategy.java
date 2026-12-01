import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Strategy for bicycle routing.
 * Prioritizes dedicated cycling tracks, low-speed residential streets, and flat elevation profiles.
 */
public class CyclistStrategy implements RouteStrategy {

    @Override
    public Route buildRoute(Point origin, Point destination) {
        System.out.println("[CyclistStrategy] Calculating cycling route via protected bike paths and greenways...");
        double rawDistance = origin.distanceTo(destination);
        double cyclingDistance = Math.max(1.0, rawDistance * 1.15);
        double cyclingSpeedKmH = 18.0; // Average cycling speed
        int timeMinutes = (int) Math.round((cyclingDistance / cyclingSpeedKmH) * 60.0);

        List<String> checkpoints = new ArrayList<>();
        checkpoints.add(origin.getName());
        checkpoints.add("Riverfront Protected Cycleway");
        checkpoints.add("Greenway Commuter Bike Corridor");
        checkpoints.add("East Campus Bike Lanes");
        checkpoints.add(destination.getName());

        String summary = "Follow Riverfront Cycleway and protected greenway. Safe for all bike types with minimal vehicular conflict.";

        return new Route(origin, destination, "Bicycle (Cycling)", cyclingDistance, timeMinutes, checkpoints, summary);
    }
}
