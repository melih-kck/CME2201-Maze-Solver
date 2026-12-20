import java.util.ArrayList;

public class Vertex
{
    private final int row;
    private final int column;
    private final int cost;
    private final ArrayList<Vertex> neighbors = new ArrayList<>();
    private boolean visited;
    private Vertex predecessor;
    private int distance;

    public Vertex(int row, int column, int cost)
    {
        this.row = row;
        this.column = column;
        this.cost = cost;
    }

    public String getName()
    {
        return (row + 1) + "-" + (column + 1);
    }

    public int getRow()
    {
        return row;
    }

    public int getColumn()
    {
        return column;
    }

    public int getCost()
    {
        return cost;
    }

    public void addNeighbor(Vertex neighbor)
    {
        neighbors.add(neighbor);
    }

    public int getNeighborCount()
    {
        return neighbors.size();
    }

    public Vertex getNeighbor(int index)
    {
        return neighbors.get(index);
    }

    public Vertex getUnvisitedNeighbor()
    {
        for (int i = 0; i < neighbors.size(); i++)
        {
            Vertex neighbor = neighbors.get(i);
            if (!neighbor.isVisited())
            {
                return neighbor;
            }
        }
        return null;
    }

    public void visit(Vertex previous)
    {
        visited = true;
        predecessor = previous;
        distance = previous == null ? 0 : previous.getDistance() + 1;
    }

    public boolean isVisited()
    {
        return visited;
    }

    public Vertex getPredecessor()
    {
        return predecessor;
    }

    public int getDistance()
    {
        return distance;
    }

    public void reset()
    {
        visited = false;
        predecessor = null;
        distance = 0;
    }
}
