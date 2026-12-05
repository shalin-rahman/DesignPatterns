# Refactoring Guru: DataMiner — Template Method Design Pattern

A clean, production-grade Java implementation of the **Template Method** behavioural design pattern based on Refactoring Guru's corporate **DataMiner** document analytics architecture.

> **Source:** [Refactoring Guru — Template Method](https://refactoring.guru/design-patterns/template-method)  
> **Category:** Behavioural Design Pattern — Behavioural patterns deal with communication and workflow execution between collaborating objects. The **Template Method** defines the skeleton of an algorithm in an abstract base class, fixing the overarching execution pipeline while allowing concrete subclasses to override format-specific primitive steps (extraction and parsing) without modifying the invariant workflow.

---

## 1. Component Definitions

| Component | Pattern Role | File | Responsibility |
| :--- | :--- | :--- | :--- |
| **`DataMiner`** | **Abstract Class (Algorithm Skeleton)** | [`DataMiner.java`](DataMiner.java) | Declares the invariant template method (`mine(String path)`) marked `final`, common steps (`openFile`, `analyzeData`, `sendReport`, `closeFile`), and abstract primitive steps (`extractData`, `parseData`). |
| **`DocDataMiner`** | **Concrete Subclass** | [`DocDataMiner.java`](DocDataMiner.java) | Overrides primitive steps to unpack Microsoft Word (.doc/.docx) binary streams and parse paragraph runs and tables. |
| **`CsvDataMiner`** | **Concrete Subclass** | [`CsvDataMiner.java`](CsvDataMiner.java) | Overrides primitive steps to read raw comma-delimited lines and parse rows into normalized record tokens. |
| **`PdfDataMiner`** | **Concrete Subclass** | [`PdfDataMiner.java`](PdfDataMiner.java) | Overrides primitive steps to decode PDF font tables, cross-references, and reconstruct layout page text. |
| **`File`** | **Domain Entity** | [`File.java`](File.java) | Represents an opened document stream, tracking path, byte size, file extension, and open/closed lifecycle state. |
| **`RawData`** | **Value Object** | [`RawData.java`](RawData.java) | Encapsulates unparsed raw binary/text extracted from the file before structure normalization. |
| **`Data`** | **Data Model** | [`Data.java`](Data.java) | Normalized document data containing structured records and extracted header metadata. |
| **`Analysis`** | **Output DTO** | [`Analysis.java`](Analysis.java) | Finalized analytics report produced by the uniform `analyzeData` step. |
| **`Main`** | **Client Driver** | [`Main.java`](Main.java) | Executes multi-format document mining across DOC, CSV, and PDF documents, and demonstrates error-handling for unopenable paths. |

---

## 2. Core Concepts & Short Understanding Notes

### Problem Statement (Short & Well-Explained)

> **Core Dilemma:** A corporate data mining application processes diverse document formats (Word `.doc`, Tabular `.csv`, Adobe `.pdf`). Across all formats, the high-level analysis pipeline is identical (`open -> extract -> parse -> analyze -> report -> close`), but the low-level byte unpacking and text parsing steps differ completely for each file type.  
>  
> **Key Symptoms & Failure Modes:**  
> - **Massive Code Duplication (DRY Violation):** Copy-pasting the master pipeline (`openFile`, `analyzeData`, `sendReport`, `closeFile`) across separate format classes leads to duplicated boilerplate and divergent analysis heuristics.  
> - **Resource Leaks & Inconsistent Lifecycle:** If individual format handlers manage file opening and closing independently, developers easily forget to release file descriptors during parsing exceptions.  
> - **Unenforceable Execution Sequence:** Without a centralized template, subclasses or clients can invoke steps out of order (e.g., parsing before extracting, or sending reports without closing files).  
>  
> **Root Cause:** Duplicating an invariant multi-step algorithm workflow across multiple classes instead of fixing the skeleton in a single base class and delegating only the variable steps to subclasses.

### Detailed Problem Context: Invariant Pipelines with Format-Specific Parsing
A corporate analytics engine processes documents in diverse formats: Microsoft Word (`.doc`), Comma-Separated Values (`.csv`), and Adobe Acrobat (`.pdf`). Across all formats, the high-level workflow is identical:
1. **Open File**: Acquire a file descriptor/handle and allocate stream buffers.
2. **Extract Data**: Read raw bytes or text from the physical medium.
3. **Parse Data**: Translate format-specific structures (XML tags, commas, PDF byte streams) into normalized records.
4. **Analyze Data**: Execute cross-format analytics (record counts, metric scores, heuristics).
5. **Send Report**: Dispatch analytics findings to dashboards or log sinks.
6. **Close File**: Guarantee cleanup of system file descriptors.

#### Why Naive Solutions Fail
- **Code Duplication (Violates DRY)**: Copying file opening, analysis heuristics, reporting logic, and stream cleanup into separate `DocMiner`, `CsvMiner`, and `PdfMiner` classes produces massive redundancy.
- **Leaky File Descriptors**: If subclasses manage lifecycle steps independently, developers easily forget to close files during exceptions or extraction failures.
- **Tight Coupling & Inconsistent Heuristics**: If each class implements its own analysis or report dispatching, business metrics diverge across document types.

```
DataMiner Invariant Workflow (Template Method):

                   [mine(path)]
                        │
                ┌───────▼───────┐
                │  openFile()   │ (Superclass Common)
                └───────┬───────┘
                        │
                ┌───────▼───────┐
                │ extractData() │ (Subclass Primitive: DOC / CSV / PDF)
                └───────┬───────┘
                        │
                ┌───────▼───────┐
                │  parseData()  │ (Subclass Primitive: DOC / CSV / PDF)
                └───────┬───────┘
                        │
                ┌───────▼───────┐
                │ analyzeData() │ (Superclass Common)
                └───────┬───────┘
                        │
                ┌───────▼───────┐
                │  sendReport() │ (Superclass Common)
                └───────┬───────┘
                        │
                ┌───────▼───────┐
                │  closeFile()  │ (Superclass Cleanup Hook)
                └───────────────┘
```

### Solution: Template Method Pattern
- **Template Method**: `public final Analysis mine(String path)` fixes the execution order.
- **Primitive Operations**: Declared `abstract protected RawData extractData(File file)` and `abstract protected Data parseData(RawData rawData)`. Each format implements only its custom parsing mechanics.
- **Invariant Common Steps**: `openFile()`, `analyzeData()`, `sendReport()`, and `closeFile()` live in the superclass and execute uniformly across all document formats.

### Architectural Principles Applied
- **Hollywood Principle**: High-level `DataMiner` dictates *when* extraction and parsing occur; concrete subclasses only supply *how* they occur.
- **Open/Closed Principle (OCP)**: Adding new formats (e.g., `JsonDataMiner`, `XmlDataMiner`) requires a new subclass with zero modifications to the base class.
- **Single Responsibility Principle (SRP)**: Format mechanics reside in individual subclasses; workflow orchestration and reporting live in the base class.

---

## 3. Implementation Details as per Pattern

### 1. Abstract Base Class (`DataMiner`)
```java
public final Analysis mine(String path) {
    File file = openFile(path);
    if (file == null) return null;

    try {
        RawData rawData = extractData(file);   // Primitive step (abstract)
        Data data = parseData(rawData);        // Primitive step (abstract)
        Analysis analysis = analyzeData(file, data); // Common step
        sendReport(analysis);                  // Common step
        return analysis;
    } finally {
        closeFile(file);                       // Cleanup hook
    }
}
```

### 2. Concrete Subclasses
- **`DocDataMiner`**: Extracts Word paragraphs and XML table cells; parses them into document records.
- **`CsvDataMiner`**: Reads comma-delimited lines; splits headers and extracts row tokens.
- **`PdfDataMiner`**: Decodes font encodings and cross-reference streams; reconstructs page layout texts.

### 3. Client Driver (`Main`)
Demonstrates:
1. Microsoft Word (.docx) document processing.
2. Tabular CSV spreadsheet processing.
3. Adobe PDF research whitepaper processing.
4. Error handling when an invalid/empty file path is provided (early abort before extraction).

---

## 4. UML Class Diagram

*Based on Refactoring Guru's DataMiner architecture and synchronized with this repository's Java implementation.*

```mermaid
classDiagram
    direction TB

    class DataMiner {
        <<abstract>>
        +mine(path: String) Analysis
        #openFile(path: String) File
        #extractData(file: File)* RawData
        #parseData(rawData: RawData)* Data
        #analyzeData(file: File, data: Data) Analysis
        #sendReport(analysis: Analysis) void
        #closeFile(file: File) void
    }

    class DocDataMiner {
        #extractData(file: File) RawData
        #parseData(rawData: RawData) Data
    }

    class CsvDataMiner {
        #extractData(file: File) RawData
        #parseData(rawData: RawData) Data
    }

    class PdfDataMiner {
        #extractData(file: File) RawData
        #parseData(rawData: RawData) Data
    }

    class File {
        -String path
        -String extension
        -long sizeBytes
        -boolean open
        +getPath() String
        +getExtension() String
        +getSizeBytes() long
        +isOpen() boolean
        +close() void
    }

    class RawData {
        -String content
        -String sourceFormat
        +getContent() String
        +getSourceFormat() String
    }

    class Data {
        -String documentType
        -List~String~ records
        -Map~String, String~ metadata
        +getDocumentType() String
        +getRecords() List~String~
        +getMetadata() Map~String, String~
        +size() int
    }

    class Analysis {
        -String documentPath
        -String documentType
        -int totalRecords
        -List~String~ keyInsights
        -double confidenceScore
        +getDocumentPath() String
        +getDocumentType() String
        +getTotalRecords() int
        +getKeyInsights() List~String~
        +getConfidenceScore() double
    }

    class Main {
        +main(args: String[])$ void
        -printScenario(number: int, title: String, expectation: String)$ void
    }

    DataMiner <|-- DocDataMiner : extends
    DataMiner <|-- CsvDataMiner : extends
    DataMiner <|-- PdfDataMiner : extends
    DataMiner ..> File : opens & closes
    DataMiner ..> RawData : extracts
    DataMiner ..> Data : parses
    DataMiner ..> Analysis : generates & publishes
    Main ..> DataMiner : executes mine()
```

---

## 5. UML Sequence Diagram

Illustrating the execution pipeline across different document subclasses:

```mermaid
sequenceDiagram
    autonumber
    actor Client as Main
    participant Super as :DataMiner (Template Method)
    participant Concrete as :DocDataMiner / CsvDataMiner / PdfDataMiner
    participant FileObj as :File

    Client->>Super: mine("/path/to/document.pdf")
    Super->>Super: openFile(path)
    Super->>FileObj: new File(path, size)
    
    Note over Super, Concrete: Subclass-specific primitive steps
    Super->>Concrete: extractData(file)
    Concrete-->>Super: rawData (extracted bytes/text)
    Super->>Concrete: parseData(rawData)
    Concrete-->>Super: data (normalized records)

    Note over Super: Superclass-managed common steps
    Super->>Super: analyzeData(file, data)
    Super->>Super: sendReport(analysis)
    
    Note over Super, FileObj: Superclass-managed cleanup
    Super->>Super: closeFile(file)
    Super->>FileObj: close()
    Super-->>Client: analysis report
```

---

## 6. Step-by-Step Dry Run Walkthrough

### Scenario 1: `docMiner.mine("/var/data/reports/Q4_Financial_Review.docx")`
1. **Step 1 (`openFile`)**: Superclass creates `File` object for path with size ~105KB.
2. **Step 2 (`extractData`)**: `DocDataMiner.extractData()` unpacks DOC binary streams and XML tables.
3. **Step 3 (`parseData`)**: `DocDataMiner.parseData()` separates title into metadata and extracts 3 document records.
4. **Step 4 (`analyzeData`)**: Superclass aggregates metrics $\rightarrow$ 3 records, confidence score 0.96.
5. **Step 5 (`sendReport`)**: Superclass outputs analysis report to console sink.
6. **Step 6 (`closeFile`)**: Superclass safely closes file handle.

---

### Scenario 2: `csvMiner.mine("/var/data/sales/Product_Inventory_2026.csv")`
1. **Step 1 (`openFile`)**: File opened successfully.
2. **Step 2 (`extractData`)**: `CsvDataMiner.extractData()` reads comma-separated lines.
3. **Step 3 (`parseData`)**: Extracts header columns into metadata and parses 4 product inventory rows.
4. **Step 4–6**: Superclass analyzes 4 records, prints report, and closes file handle.

---

### Scenario 3: `errorHandlingMiner.mine("")`
1. **Step 1 (`openFile`)**: Superclass validates path $\rightarrow$ empty string detected $\rightarrow$ returns `null`.
2. **Early Abort**: Template method checks `file == null` $\rightarrow$ prints error message and aborts immediately without calling `extractData` or `parseData`.

---

## 7. Build & Execution

### Compile
```powershell
javac *.java
```

### Run
```powershell
java Main
```

### Verified Console Output
```text
=================================================================
   Template Method Pattern Demonstration: Corporate DataMiner    
=================================================================

-----------------------------------------------------------------
  Scenario 1: Mining Microsoft Word (.doc) Document
  Expected  : Template executes invariant workflow: open -> Doc.extract -> Doc.parse -> analyze -> report -> close
-----------------------------------------------------------------

-----------------------------------------------------------------
[DocDataMiner] Starting mining pipeline for: /var/data/reports/Q4_Financial_Review.docx
-----------------------------------------------------------------
[DocDataMiner] Step 1: Opening file handle: /var/data/reports/Q4_Financial_Review.docx
[DocDataMiner] Step 2: Unpacking DOC binary streams, fonts, and XML text runs...
[DocDataMiner] Step 3: Parsing Word paragraphs, headers, and embedded tables...
[DocDataMiner] Step 4: Analyzing structured records (3 records found)...
[DocDataMiner] Step 5: Publishing analysis report:
   -> Target: /var/data/reports/Q4_Financial_Review.docx
   -> Type: Microsoft Word (DOC) | Records: 3 | Confidence: 0.96
   -> Key Insights: [Document type confirmed: Microsoft Word (DOC), Total normalized records: 3, Header metadata extracted: [DocumentTitle]]
[DocDataMiner] Step 6: Closed file handle for: /var/data/reports/Q4_Financial_Review.docx

-----------------------------------------------------------------
  Scenario 2: Mining Tabular Spreadsheet (.csv) File
  Expected  : Template executes invariant workflow: open -> Csv.extract -> Csv.parse -> analyze -> report -> close
-----------------------------------------------------------------

-----------------------------------------------------------------
[CsvDataMiner] Starting mining pipeline for: /var/data/sales/Product_Inventory_2026.csv
-----------------------------------------------------------------
[CsvDataMiner] Step 1: Opening file handle: /var/data/sales/Product_Inventory_2026.csv
[CsvDataMiner] Step 2: Reading raw comma-separated records line-by-line...
[CsvDataMiner] Step 3: Splitting CSV headers and delimiting row tokens...
[CsvDataMiner] Step 4: Analyzing structured records (4 records found)...
[CsvDataMiner] Step 5: Publishing analysis report:
   -> Target: /var/data/sales/Product_Inventory_2026.csv
   -> Type: Comma-Separated Values (CSV) | Records: 4 | Confidence: 0.96
   -> Key Insights: [Document type confirmed: Comma-Separated Values (CSV), Total normalized records: 4, Header metadata extracted: [HeaderColumns]]
[CsvDataMiner] Step 6: Closed file handle for: /var/data/sales/Product_Inventory_2026.csv

-----------------------------------------------------------------
  Scenario 3: Mining Adobe PDF Research Paper (.pdf)
  Expected  : Template executes invariant workflow: open -> Pdf.extract -> Pdf.parse -> analyze -> report -> close
-----------------------------------------------------------------

-----------------------------------------------------------------
[PdfDataMiner] Starting mining pipeline for: /var/data/whitepapers/MultiAgentCloud_v2.pdf
-----------------------------------------------------------------
[PdfDataMiner] Step 1: Opening file handle: /var/data/whitepapers/MultiAgentCloud_v2.pdf
[PdfDataMiner] Step 2: Decoding PDF cross-reference tables, font streams, and page objects...
[PdfDataMiner] Step 3: Decompressing stream tokens and reconstructing logical page text...
[PdfDataMiner] Step 4: Analyzing structured records (4 records found)...
[PdfDataMiner] Step 5: Publishing analysis report:
   -> Target: /var/data/whitepapers/MultiAgentCloud_v2.pdf
   -> Type: Adobe Portable Document (PDF) | Records: 4 | Confidence: 0.96
   -> Key Insights: [Document type confirmed: Adobe Portable Document (PDF), Total normalized records: 4, Header metadata extracted: [PDFVersion]]
[PdfDataMiner] Step 6: Closed file handle for: /var/data/whitepapers/MultiAgentCloud_v2.pdf

-----------------------------------------------------------------
  Scenario 4: Error Handling: Invalid / Empty File Path
  Expected  : openFile fails -> Template method aborts immediately without attempting extract or parse
-----------------------------------------------------------------

-----------------------------------------------------------------
[DocDataMiner] Starting mining pipeline for: 
-----------------------------------------------------------------
[DocDataMiner] Step 1: Opening file handle: 
[DocDataMiner] Error: Unable to open file at path: 

=================================================================
   Corporate DataMiner Demonstration Complete                    
=================================================================
```

---

## 8. Cross-Pattern References & Deep Comparison

| Feature | **Template Method** | **Strategy** | **Chain of Responsibility** |
| :--- | :--- | :--- | :--- |
| **Mechanism** | **Inheritance**: Subclasses extend an abstract class and override primitive steps. | **Composition**: Context delegates the whole algorithm to an interchangeable strategy object. | **Relay Delegation**: Request passes along a chain of handlers until one resolves it. |
| **Algorithm Scope** | Defines skeleton of an algorithm; subclasses only tweak individual steps. | Encapsulates the entire algorithm inside separate interchangeable strategy objects. | Handlers can either process the request or forward it along the chain. |
| **Runtime Swapping** | Cannot swap steps at runtime once instantiated. | Easily swapped at runtime by injecting a new strategy into context. | Handlers and links can be reorganized dynamically. |

### Related Pattern Implementations in This Repository

| Pattern | Category | Repo Project | Core Distinction from DataMiner |
| :--- | :--- | :--- | :--- |
| **Strategy** | Behavioural | [`strategy-design-pattern/Navigator/`](../../strategy-design-pattern/Navigator/README.md) | **Composition over Inheritance**: Swaps complete routing algorithms via interfaces instead of superclass extension. |
| **Chain of Responsibility** | Behavioural | [`chain-of-responsibility-design-pattern/ComponentWithContextualHelp/`](../../chain-of-responsibility-design-pattern/ComponentWithContextualHelp/README.md) | **Sequential propagation**: Requests pass through a handler chain until handled; Template Method executes a fixed step pipeline. |
| **Proxy** | Structural | [`proxy-design-pattern/YouTubeManager/`](../../../Structural/proxy-design-pattern/YouTubeManager/README.md) | **Surrogate / Access control**: Proxy controls access to or caches the real subject, implementing the identical service interface. |
| **Template Method Overview** | Pattern Index | [`template-method-design-pattern/README.md`](../README.md) | Pattern-level anatomy, hooks, trade-offs, and index of all Template Method implementations. |
| **Final Exam Guide** | Exam Prep | [`assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md`](../../../../assets/exam/6_Final_Exam_Structural_and_Behavioural_Patterns.md) | Exam-ready Structural & Behavioural summary, confusion pairs, and worked problems. |
| **Comprehensive Tutorial** | Educational | [`docs/GoF_Design_Patterns_Restaurant_Tutorial.md`](../../../../docs/GoF_Design_Patterns_Restaurant_Tutorial.md) | Full 23-pattern tutorial with real-world analogies and code examples. |

### When to Use, Trade-offs & Exam Traps
- **Why `mine()` is `final`:** Prevents subclasses (`DocDataMiner`, `CsvDataMiner`, `PdfDataMiner`) from overriding the macro sequence and accidentally skipping `closeFile()` or reordering `extractData()` / `parseData()`.
- **Trade-offs:** Eliminates boilerplate duplication (DRY) and enforces lifecycle safety, at the cost of static compile-time inheritance binding (cannot swap `extractData` at runtime without creating a new subclass) and potential **LSP** risk if a subclass breaks superclass invariants.
