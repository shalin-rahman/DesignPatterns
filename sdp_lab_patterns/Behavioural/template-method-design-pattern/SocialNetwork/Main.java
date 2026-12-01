/**
 * Client driver demonstrating the Template Method design pattern across multiple scenarios.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("   Template Method Pattern Demonstration: Social Network Posting");
        System.out.println("=================================================================");

        // Scenario 1: Posting an update to Facebook
        printScenario(1, "Post to Facebook (Valid Credentials)",
                "Template executes: Facebook.logIn -> Facebook.sendData -> Facebook.logOut");
        Network facebook = new Facebook("john_doe", "p@ssword123");
        facebook.post("Hello Facebook! Learning Design Patterns from Refactoring Guru.");

        // Scenario 2: Posting an update to Twitter
        printScenario(2, "Post to Twitter (Valid Credentials)",
                "Template executes: Twitter.logIn -> Twitter.sendData -> Twitter.logOut");
        Network twitter = new Twitter("john_dev", "tw_sec_token_999");
        twitter.post("Mastering Template Method pattern in Java! Skeleton defined in superclass, steps in subclasses.");

        // Scenario 3: Authentication failure (early abort by template method)
        printScenario(3, "Failed Login Attempt on Facebook",
                "Authentication fails -> Template method aborts immediately without sending data or logging out.");
        Network invalidFacebook = new Facebook("intruder_x", "12"); // Password too short
        boolean success = invalidFacebook.post("This post must never be published!");
        System.out.println("[Main] Post operation result: " + (success ? "SUCCESS" : "FAILED AS EXPECTED"));

        // Scenario 4: Platform-specific constraint failure (Twitter 280-char limit)
        printScenario(4, "Twitter Post Exceeding Character Limit",
                "logIn succeeds -> sendData() catches 280-char overflow -> logOut runs reliably.");
        Network longTweetUser = new Twitter("verbose_writer", "valid_oauth_key");
        String longTweet = "A".repeat(290);
        longTweetUser.post(longTweet);

        System.out.println();
        System.out.println("=================================================================");
        System.out.println("   Template Method Demonstration Complete");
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
