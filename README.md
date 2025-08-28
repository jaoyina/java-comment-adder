# Java Comment Adder

This is a simple Java program that scans a directory of Java source files and automatically adds Javadoc-style comments to `public` methods that don't already have them.

## Features

- Recursively scans directories for `.java` files.
- Identifies `public` methods without comments.
- Adds meaningful Javadoc comments for missing ones.
- Preserves existing code formatting.
- Displays progress during processing.
- Optionally excludes files based on the last Git commit author.
- Cleans the output directory before each run.

## Prerequisites

- Java 8 or higher
- Maven
- Git (for author exclusion feature)

## Build

To build the project, run:

```bash
mvn clean package
```

## Run

To run the program, use:

```bash
mvn exec:java -Dexec.args="<path_to_source_directory> [excluded_authors]"
```

Replace `<path_to_source_directory>` with the actual path to the directory containing your Java source files.

To exclude files committed by specific authors, add a comma-separated list of author names as the second argument:

```bash
mvn exec:java -Dexec.args="C:\MyProject\src author1,author2"
```

Examples:

1. Process all files:
   ```bash
   mvn exec:java -Dexec.args="C:\MyProject\src"
   ```

2. Process files but skip those last committed by "ibizdev":
   ```bash
   mvn exec:java -Dexec.args="C:\MyProject\src ibizdev"
   ```

3. Process files but skip those last committed by "ibizdev" or "anotherdev":
   ```bash
   mvn exec:java -Dexec.args="C:\MyProject\src ibizdev,anotherdev"
   ```

## Output

The program will create a `modified_sources` directory in the project root and place all modified files there, preserving the original directory structure. The output directory is automatically cleaned before each run.

## How It Works

1. The program takes a directory path as a command-line argument.
2. It walks through the directory structure to find all `.java` files.
3. If provided, it checks the last Git commit author for each file and skips excluded authors.
4. For each file, it parses the Java code using JavaParser.
5. It identifies all `public` methods.
6. If a method does not have a comment, it generates a meaningful Javadoc comment and adds it.
7. The modified file is written to the `modified_sources` directory.

## Dependencies

- [JavaParser](https://github.com/javaparser/javaparser): For parsing and modifying Java source code.
- [Apache Commons Lang](https://commons.apache.org/proper/commons-lang/): For utility functions like string checks.