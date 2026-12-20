import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main
{
    private static void printResult(String algorithm, Maze maze, MazeGraph graph, PathResult result)
    {
        System.out.println();
        System.out.println(algorithm);
        if (result.isFound())
        {
            maze.printPath(result);
            if (maze.isWeighted())
            {
                System.out.println("Total cost: " + result.getTotalCost()
                        + " (" + result.getCellCount() + " steps)");
                System.out.println("Path length: " + result.getLength() + " moves");
            }
            else
            {
                System.out.println("Path length: " + result.getLength() + " steps");
            }
        }
        else
        {
            System.out.println("No path found.");
        }
        System.out.println("|V| = " + graph.getVertexCount() + ", |E| = " + graph.getEdgeCount()
                + ", |Vvisited| = " + result.getVisitedCount());
    }

    private static Maze readMaze(File file) throws FileNotFoundException
    {
        try
        {
            return new Maze(file);
        }
        catch (FileNotFoundException exception)
        {
            // Try the data folder only for a file name without a path.
            if (file.getName().equals(file.toString()))
            {
                return new Maze(new File("data/" + file.getName()));
            }
            throw exception;
        }
    }

    private static void solve(File file) throws FileNotFoundException
    {
        Maze maze = readMaze(file);
        MazeGraph graph = new MazeGraph(maze);
        System.out.println(file.getName() + " (" + maze.getHeight() + " x " + maze.getWidth() + ")");
        System.out.println("Start: " + graph.getEntrance().getName() + "   End: " + graph.getExit().getName());
        String marker = maze.isWeighted() ? "digits" : ".";
        System.out.println("Path: " + marker + "   Wall: #");

        if (maze.isWeighted())
        {
            printResult("Cheapest Path", maze, graph, graph.getCheapestPath());
        }
        else
        {
            printResult("Depth-First Search", maze, graph, graph.depthFirstSearch());
            printResult("Breadth-First Search", maze, graph, graph.breadthFirstSearch());
            printResult("Shortest Path", maze, graph, graph.getShortestPath());
        }
    }

    public static void main(String[] args)
    {
        if (args.length == 0)
        {
            System.out.print("Maze file (for example, data/maze_s.txt): ");
            Scanner input = new Scanner(System.in);
            if (!input.hasNextLine())
            {
                return;
            }
            args = new String[1];
            args[0] = input.nextLine().trim();
        }

        boolean failed = false;
        for (int i = 0; i < args.length; i++)
        {
            File file = new File(args[i]);
            try
            {
                solve(file);
                System.out.println();
            }
            catch (FileNotFoundException exception)
            {
                System.err.println("Cannot solve " + file + ". " + exception.getMessage());
                failed = true;
            }
            catch (IllegalArgumentException exception)
            {
                System.err.println("Cannot solve " + file + ". " + exception.getMessage());
                failed = true;
            }
        }
        if (failed)
        {
            System.exit(1);
        }
    }
}
