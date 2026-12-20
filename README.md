# Maze Solver

A Java console application that turns a text maze into a graph and prints the route from entrance to exit. Compare how different searches explore the same grid, then assign costs to cells to see how the preferred route changes.

## Run

```bash
javac -encoding UTF-8 *.java
java Main data/maze.txt data/weighted.txt
```

Pass one or more files, or start `java Main` to enter a file name interactively.

## Example

Both samples have the same walls. In the weighted maze, crossing the upper corridor costs nine units per interior cell. The solver takes the lower corridor.

```text
Input      Cheapest path
#1#####    #1#####
#19991#    #1    #
#1###1#    #1### #
#11111#    #11111#
#####1#    #####1#
```

The route takes 8 moves and costs 9 units because the entrance also counts. The search visits 10 of the 14 vertices.

![Weighted maze solution with a total cost of 9](docs/example.png)

## Maze format

- Keep every row the same width. Use `#` for walls.
- For an unweighted maze, use spaces for open cells. The program prints depth-first search, breadth-first search and shortest-path results, marking each route with dots.
- For a weighted maze, use digits for cell costs. The cheapest path retains the digits along the route.

Each result includes the vertex count, edge count and number of visited vertices.

## JUnit 5 tests

[MazeGraphTest.java](tests/MazeGraphTest.java) runs separately from the application. Tests compare the cheapest route with the shortest route, check repeated searches and unreachable exits, and reject malformed grids.

Use JDK 17 and Bash (including Git Bash on Windows). From the repository root, run the following commands in a temporary copy if you want to keep build artifacts out of your working tree.

```bash
curl -fsSL --retry 3 -o junit.jar https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar
echo "b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc  junit.jar" | sha256sum -c -
javac -encoding UTF-8 -cp junit.jar -d test-classes *.java tests/*.java
java -jar junit.jar execute --class-path test-classes --scan-class-path --fail-if-no-tests
```

GitHub Actions runs these tests alongside the existing console checks on pushes and pull requests.

## Course

CME2201 - Data Structures, Assignment 2
