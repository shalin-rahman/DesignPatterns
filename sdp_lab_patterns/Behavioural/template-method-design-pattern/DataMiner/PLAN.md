# Implementation Plan: Refactoring Guru DataMiner Template Method Design Pattern

## Objective
Implement the **Template Method** behavioural design pattern in Java based on Refactoring Guru's classic **DataMiner** corporate document analytics architecture (`DocDataMiner`, `CsvDataMiner`, `PdfDataMiner`).

## Architecture & Components
1. **Abstract Base Class (`DataMiner`)**:
   - Declares the invariant algorithm skeleton in the `final` template method `mine(String path)`:
     ```java
     File file = openFile(path);
     RawData rawData = extractData(file);
     Data data = parseData(rawData);
     Analysis analysis = analyzeData(data);
     sendReport(analysis);
     closeFile(file);
     ```
   - Abstract primitive operations (custom per document format):
     - `extractData(File file)`
     - `parseData(RawData rawData)`
   - Concrete common operations (standard across all formats):
     - `openFile(String path)`
     - `analyzeData(Data data)`
     - `sendReport(Analysis analysis)`
     - `closeFile(File file)`
   - Hook methods for optional extension / preprocessing.
2. **Concrete Subclasses**:
   - **`DocDataMiner`**: Extracts structured text and tables from Microsoft Word (.doc/.docx) files.
   - **`CsvDataMiner`**: Extracts comma-separated records and columns from tabular CSV spreadsheets.
   - **`PdfDataMiner`**: Extracts text streams, vector font encodings, and layout coordinates from Adobe PDF files.
3. **Data Transfer / Entity Models**:
   - **`File`**: Represents document file metadata (path, size, extension).
   - **`RawData`**: Encapsulates raw byte stream or unparsed string buffer extracted from file.
   - **`Data`**: Structured normalized records ready for cross-format analysis.
   - **`Analysis`**: Formatted summary analytics report (word count, record count, keyword frequency, metric score).
4. **Client Driver (`Main`)**:
   - Demonstrates multi-format document mining across DOC, CSV, and PDF documents.
   - Showcases error handling when file format is unsupported or file fails to open.

## Execution Milestones
1. Source Code Implementation:
   - `File.java`, `RawData.java`, `Data.java`, `Analysis.java`
   - `DataMiner.java`
   - `DocDataMiner.java`, `CsvDataMiner.java`, `PdfDataMiner.java`
   - `Main.java`
2. Compilation and verification via `javac` and `java Main`.
3. Comprehensive documentation in `README.md` following the exact repository standard.
