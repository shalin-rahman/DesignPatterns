/**
 * Client driver demonstrating the DataMiner Template Method pattern across multiple document formats.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("   Template Method Pattern Demonstration: Corporate DataMiner    ");
        System.out.println("=================================================================");

        // Scenario 1: Mining Microsoft Word (.doc) document
        printScenario(1, "Mining Microsoft Word (.doc) Document",
                "Template executes invariant workflow: open -> Doc.extract -> Doc.parse -> analyze -> report -> close");
        DataMiner docMiner = new DocDataMiner();
        docMiner.mine("/var/data/reports/Q4_Financial_Review.docx");

        // Scenario 2: Mining Comma-Separated Values (.csv) spreadsheet
        printScenario(2, "Mining Tabular Spreadsheet (.csv) File",
                "Template executes invariant workflow: open -> Csv.extract -> Csv.parse -> analyze -> report -> close");
        DataMiner csvMiner = new CsvDataMiner();
        csvMiner.mine("/var/data/sales/Product_Inventory_2026.csv");

        // Scenario 3: Mining Adobe PDF document
        printScenario(3, "Mining Adobe PDF Research Paper (.pdf)",
                "Template executes invariant workflow: open -> Pdf.extract -> Pdf.parse -> analyze -> report -> close");
        DataMiner pdfMiner = new PdfDataMiner();
        pdfMiner.mine("/var/data/whitepapers/MultiAgentCloud_v2.pdf");

        // Scenario 4: Error handling for unopenable/invalid file path
        printScenario(4, "Error Handling: Invalid / Empty File Path",
                "openFile fails -> Template method aborts immediately without attempting extract or parse");
        DataMiner errorHandlingMiner = new DocDataMiner();
        errorHandlingMiner.mine("");

        System.out.println();
        System.out.println("=================================================================");
        System.out.println("   Corporate DataMiner Demonstration Complete                    ");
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
