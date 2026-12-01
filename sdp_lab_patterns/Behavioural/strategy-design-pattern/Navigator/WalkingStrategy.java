import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Strategy for pedestrian navigation.
 * Routes through sidewalks, crosswalks, park paths, and strictly avoids highways or motorways.
 */
public class WalkingStrategy implements RouteStrategy {

    @Override
    public Route buildRoute(Point origin, Point destination) {
        System.out.println("[WalkingStrategy] Calculating pedestrian walking route via sidewalks and pedestrian plazas...");
        double rawDistance = origin.distanceTo(destination);
        // Pedestrians can take short-cuts through walkways/parks (approx ~1.10x direct distance)
        double walkingDistance = Math.max(0.5, rawDistance * 1.10);
        double walkingSpeedKmH = 4.8; // Average human walking speed
        int timeMinutes = (int) Math.round((walkingDistance / walkingSpeedKmH) * 60.0);

        List<String> checkpoints = new ArrayList<>();
        checkpoints.add(origin.getName());
        checkpoints.add("Main Street Pedestrian Sidewalk");
        checkpoints.add("Central Botanical Park Pathway");
        checkpoints.add("University Square Footpath");
        checkpoints.add(destination.getName());

        String summary = "Walk through Central Park footpaths and cross at designated pedestrian crosswalks. Zero vehicle hazards.";

        return new Route(origin, destination, "Walking (Pedestrian)", walkingDistance, timeMinutes, checkpoints, summary);
    }
}
