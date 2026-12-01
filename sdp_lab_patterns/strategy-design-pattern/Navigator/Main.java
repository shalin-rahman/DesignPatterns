/**
 * Client driver demonstrating the Strategy behavioural design pattern using Refactoring Guru's Navigator architecture.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("      Strategy Pattern Demonstration: Navigator Route Planning   ");
        System.out.println("=================================================================");

        Point uptownOffice = new Point("Uptown Corporate Tower", 40.7589, -73.9851);
        Point centralStation = new Point("Grand Central Terminal", 40.7527, -73.9772);
        Point downtownMuseum = new Point("Downtown Museum of Art", 40.7126, -74.0089);

        Navigator navigator = new Navigator();

        // Scenario 1: Driving Route (RoadStrategy)
        printScenario(1, "Driving Mode (Vehicular Highway Routing)",
                "Navigator delegates to RoadStrategy -> Builds highway route with expressway checkpoints.");
        navigator.setRouteStrategy(new RoadStrategy(false));
        navigator.planRoute(uptownOffice, downtownMuseum);

        // Scenario 2: Pedestrian Walking Route (WalkingStrategy)
        printScenario(2, "Walking Mode (Pedestrian Sidewalk Routing)",
                "Navigator delegates to WalkingStrategy -> Builds sidewalk/park route, avoids highways.");
        navigator.setRouteStrategy(new WalkingStrategy());
        navigator.planRoute(uptownOffice, centralStation);

        // Scenario 3: Public Transit Route (PublicTransportStrategy)
        printScenario(3, "Public Transit Mode (Metro & Bus Routing)",
                "Navigator delegates to PublicTransportStrategy -> Computes subway line and transfer stops.");
        navigator.setRouteStrategy(new PublicTransportStrategy());
        navigator.planRoute(uptownOffice, downtownMuseum);

        // Scenario 4: Cycling Mode (CyclistStrategy)
        printScenario(4, "Cycling Mode (Protected Bike Lane Routing)",
                "Navigator delegates to CyclistStrategy -> Computes riverfront cycleway with safe bike lanes.");
        navigator.setRouteStrategy(new CyclistStrategy());
        navigator.planRoute(centralStation, downtownMuseum);

        // Scenario 5: Dynamic Runtime Strategy Swapping (Traffic congestion event)
        printScenario(5, "Dynamic Runtime Strategy Swapping (Traffic Jams -> Switch to Metro)",
                "Car route detects severe traffic jam -> App hot-swaps strategy to PublicTransport at runtime.");
        System.out.println("[App Event] Traffic alert: Heavy gridlock on I-95 highway (+45 mins delay).");
        System.out.println("[User Action] Switching navigation mode from Driving to Public Transit...");
        navigator.setRouteStrategy(new PublicTransportStrategy()); // Runtime Strategy Swap
        navigator.planRoute(uptownOffice, downtownMuseum);

        System.out.println();
        System.out.println("=================================================================");
        System.out.println("      Navigator Strategy Demonstration Complete                  ");
        System.out.println("=================================================================");
    }

    private static void printScenario(int number, String title, String expectation) {
        System.out.println();
        System.out.println("-----------------------------------------------------------------");
        System.out.println("  Scenario " + number + ": " + title);
        System.out.println("  Expected  : " + expectation);
        System.out.println("-----------------------------------------------------------------");
    }
}
