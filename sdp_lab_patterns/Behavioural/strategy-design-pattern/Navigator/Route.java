import java.util.Collections;
import java.util.List;

/**
 * Domain entity representing a calculated navigation route between two endpoints.
 */
public class Route {

    private final Point origin;
    private final Point destination;
    private final String transportMode;
    private final double distanceKm;
    private final int estimatedMinutes;
    private final List<String> checkpoints;
    private final String directionsSummary;

    public Route(Point origin, Point destination, String transportMode, double distanceKm,
                 int estimatedMinutes, List<String> checkpoints, String directionsSummary) {
        this.origin = origin;
        this.destination = destination;
        this.transportMode = transportMode;
        this.distanceKm = distanceKm;
        this.estimatedMinutes = estimatedMinutes;
        this.checkpoints = (checkpoints != null) ? checkpoints : Collections.emptyList();
        this.directionsSummary = directionsSummary;
    }

    public Point getOrigin() {
        return origin;
    }

    public Point getDestination() {
        return destination;
    }

    public String getTransportMode() {
        return transportMode;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public List<String> getCheckpoints() {
        return checkpoints;
    }

    public String getDirectionsSummary() {
        return directionsSummary;
    }

    public void printSummary() {
        System.out.println("   [Route Details]");
        System.out.println("   -> Mode: " + transportMode);
        System.out.println("   -> Distance: " + String.format("%.2f", distanceKm) + " km");
        System.out.println("   -> ETA: ~" + estimatedMinutes + " mins");
        System.out.println("   -> Checkpoints: " + String.join(" -> ", checkpoints));
        System.out.println("   -> Summary: " + directionsSummary);
    }
}
