# Implementation Plan: Refactoring Guru SocialNetwork Template Method Design Pattern

## Objective
Implement the **Template Method** behavioural design pattern in Java based on Refactoring Guru's Social Network posting architecture (`Network`, `Facebook`, `Twitter`). The project provides clean, production-grade code, rich documentation with UML class and sequence diagrams, step-by-step dry runs, and cross-pattern references matching the repository's standard.

## Architecture & Components
1. **Abstract Class / Template (`Network`)**:
   - Defines the algorithm skeleton in the `final` template method `post(String message)`.
   - Primitive steps / hook methods:
     - `abstract boolean logIn(String userName, String password)`
     - `abstract boolean sendData(byte[] data)`
     - `abstract void logOut()`
   - Orchestrates the sequence: `logIn() -> sendData() -> logOut()`.
2. **Concrete Subclasses**:
   - **`Facebook`**: Implements custom authentication, simulated latency, Facebook API data format, and session logout.
   - **`Twitter`**: Implements Twitter OAuth/credentials validation, 280-character post validation, data sending, and session logout.
3. **Client Driver (`Main`)**:
   - Configures deterministic automated execution scenarios showcasing:
     - Scenario 1: Post to Facebook with valid credentials.
     - Scenario 2: Post to Twitter with valid credentials.
     - Scenario 3: Failed authentication handling (ensures `sendData()` is prevented and algorithm structure is preserved).

## Execution Milestones
1. **Source Code Implementation**:
   - `Network.java`
   - `Facebook.java`
   - `Twitter.java`
   - `Main.java`
2. **Compilation & Verification**:
   - Compile using `javac *.java`.
   - Execute `java Main` and verify exact console outputs.
3. **Comprehensive Documentation**:
   - Produce `README.md` following the exact sections of `ComponentWithContextualHelp/README.md`.
