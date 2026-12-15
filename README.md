# Assignment 3 – BST Error Tracker

## Description

This application tracks error codes found in log files using a Binary Search Tree (BST).

It records each error code, the files where it occurs, and the line numbers of each occurrence. The tree is saved using serialization so information can be maintained between program executions.

## Requirements

- Java 21
- Eclipse
- JUnit 4

## Running the Application

Open Command Prompt in the folder containing `Tracker.jar`.

The application uses the following format:

    java -jar Tracker.jar <input.txt> -pf/-pl/-po [-f<output.txt>]

Import `assignment3StartingCode` as an existing Eclipse project and use the supplied JUnit 4 container for tests

### Report Options

- `-pf`: Displays error codes using in-order traversal and lists their filenames.
- `-pl`: Displays error codes using pre-order traversal and lists filenames and line numbers.
- `-po`: Displays error codes using post-order traversal and lists filenames, line numbers, and occurrence frequency.
- `-f<output.txt>`: Optional argument to save the report to a text file instead of displaying it in the console.

### Examples

In-order report:

    java -jar Tracker.jar assignment3StartingCode/res/log1.txt -pf

Pre-order report:

    java -jar Tracker.jar assignment3StartingCode/res/log1.txt -pl

Post-order report:

    java -jar Tracker.jar assignment3StartingCode/res/log1.txt -po

Save report to a file:

    java -jar Tracker.jar assignment3StartingCode/res/log1.txt -po -freport.txt

## Repository

The application uses a serialized binary file named `repository.ser` to store the BST.

When the application runs, it loads the existing repository if one is available. New error occurrences are added to the tree, and the updated repository is saved.

## Project Structure

- `assignment3StartingCode/src/appDomain` – Application driver, command-line options, log processing, repository storage, and report generation.
- `assignment3StartingCode/src/implementations` – Binary Search Tree and node implementations.
- `assignment3StartingCode/src/utilities` – Provided BST and iterator interfaces.
- `assignment3StartingCode/test/unitTests` – JUnit tests.
- `assignment3StartingCode/res` – Sample log files.
- `Tracker.jar` – Executable application.
