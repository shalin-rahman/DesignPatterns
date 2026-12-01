import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Strategy for public transportation routing.
 * Routes through scheduled subway/metro lines, city buses, and interchange hubs.
 */
public class PublicTransportStrategy implements RouteStrategy {

    @Override
    public Route buildRoute(Point origin, Point destination) {
        System.out.println("[PublicTransportStrategy] Calculating transit route via metro lines and bus corridors...");
        double rawDistance = origin.distanceTo(destination);
        double transitDistance = Math.max(2.0, rawDistance * 1.30);
        // Effective transit speed including station stops and transfer wait time
        int estimatedMinutes = (int) Math.round((transitDistance / 35.0) * 60.0) + 7; // +7 min transfer buffer

        List<String> checkpoints = new ArrayList<>();
        checkpoints.add(origin.getName() + " (Walk 300m)");
        checkpoints.add("Metro Red Line (Platform 2)");
        checkpoints.add("Central Station Transit Interchange");
        checkpoints.add("Bus Rapid Transit Line 4B");
        checkpoints.add(destination.getName());

        String summary = "Board Metro Red Line at 6th Ave, transfer at Central Station to Bus 4B. 1 transfer, reliable schedule.";

        return new Route(origin, destination, "Public Transit (Metro & Bus)", transitDistance, estimatedMinutes, checkpoints, summary);
    }
}
