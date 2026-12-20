import java.util.ArrayList;

public class PathResult
{
    private final ArrayList<Vertex> path = new ArrayList<>();
    private final int visitedCount;
    private final int length;
    private long totalCost;

    public PathResult(Vertex exit, int visitedCount)
    {
        this.visitedCount = visitedCount;
        length = exit.isVisited() ? exit.getDistance() : -1;
        if (exit.isVisited())
        {
            // Follow the path back from the exit before the next search resets it.
            Vertex current = exit;
            while (current != null)
            {
                path.add(current);
                totalCost += current.getCost();
                current = current.getPredecessor();
            }
        }
    }

    public boolean isFound()
    {
        return !path.isEmpty();
    }

    public int getLength()
    {
        return length;
    }

    public int getCellCount()
    {
        return path.size();
    }

    public Vertex getVertex(int index)
    {
        return path.get(path.size() - 1 - index);
    }

    public long getTotalCost()
    {
        return totalCost;
    }

    public int getVisitedCount()
    {
        return visitedCount;
    }
}
