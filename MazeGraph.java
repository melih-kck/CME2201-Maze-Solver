import java.util.ArrayList;
import java.util.PriorityQueue;

public class MazeGraph implements GraphAlgorithms
{
    private final ArrayList<Vertex> vertices = new ArrayList<>();
    private int edgeCount;

    public MazeGraph(Maze maze)
    {
        // Only the row above and the cell on the left can already exist.
        Vertex[] above = new Vertex[maze.getWidth()];
        for (int row = 0; row < maze.getHeight(); row++)
        {
            Vertex left = null;
            for (int column = 0; column < maze.getWidth(); column++)
            {
                char cell = maze.getCell(row, column);
                Vertex current = null;
                if (cell != '#')
                {
                    int cost = 1;
                    if (maze.isWeighted())
                    {
                        cost = Integer.parseInt("" + cell);
                    }
                    current = new Vertex(row, column, cost);
                    vertices.add(current);
                    if (above[column] != null)
                    {
                        addEdge(above[column], current);
                    }
                    if (left != null)
                    {
                        addEdge(left, current);
                    }
                }
                above[column] = current;
                left = current;
            }
        }
    }

    private void addEdge(Vertex first, Vertex second)
    {
        // Store both directions but count the edge once.
        first.addNeighbor(second);
        second.addNeighbor(first);
        edgeCount++;
    }

    public Vertex getEntrance()
    {
        return vertices.get(0);
    }

    public Vertex getExit()
    {
        return vertices.get(vertices.size() - 1);
    }

    public int getVertexCount()
    {
        return vertices.size();
    }

    public int getEdgeCount()
    {
        return edgeCount;
    }

    private void resetVertices()
    {
        for (int i = 0; i < vertices.size(); i++)
        {
            vertices.get(i).reset();
        }
    }

    // A vertex enters the stack or queue only once per search.
    private static class VertexStack
    {
        private final Vertex[] elements;
        private int top = -1;

        public VertexStack(int capacity)
        {
            elements = new Vertex[capacity];
        }

        public boolean isEmpty()
        {
            return top == -1;
        }

        public void push(Vertex vertex)
        {
            top++;
            elements[top] = vertex;
        }

        public Vertex peek()
        {
            return elements[top];
        }

        public void pop()
        {
            elements[top] = null;
            top--;
        }
    }

    private static class VertexQueue
    {
        private final Vertex[] elements;
        private int front = 0;
        private int rear = 0;

        public VertexQueue(int capacity)
        {
            elements = new Vertex[capacity];
        }

        public boolean isEmpty()
        {
            return front == rear;
        }

        public void enqueue(Vertex vertex)
        {
            elements[rear] = vertex;
            rear++;
        }

        public Vertex dequeue()
        {
            Vertex first = elements[front];
            elements[front] = null;
            front++;
            return first;
        }
    }

    @Override
    public PathResult depthFirstSearch()
    {
        resetVertices();
        VertexStack stack = new VertexStack(getVertexCount());
        Vertex start = getEntrance();
        start.visit(null);
        int visitedCount = 1;
        stack.push(start);

        while (!stack.isEmpty() && stack.peek() != getExit())
        {
            Vertex current = stack.peek();
            Vertex next = current.getUnvisitedNeighbor();
            if (next == null)
            {
                // Go back to the previous cell at a dead end.
                stack.pop();
            }
            else
            {
                next.visit(current);
                visitedCount++;
                stack.push(next);
            }
        }
        return new PathResult(getExit(), visitedCount);
    }

    @Override
    public PathResult breadthFirstSearch()
    {
        resetVertices();
        VertexQueue queue = new VertexQueue(getVertexCount());
        Vertex start = getEntrance();
        start.visit(null);
        int visitedCount = 1;
        queue.enqueue(start);

        while (!queue.isEmpty())
        {
            Vertex current = queue.dequeue();
            // BFS stops when the exit leaves the queue.
            if (current == getExit())
            {
                break;
            }
            for (int i = 0; i < current.getNeighborCount(); i++)
            {
                Vertex next = current.getNeighbor(i);
                if (!next.isVisited())
                {
                    next.visit(current);
                    visitedCount++;
                    queue.enqueue(next);
                }
            }
        }
        return new PathResult(getExit(), visitedCount);
    }

    @Override
    public PathResult getShortestPath()
    {
        resetVertices();
        VertexQueue queue = new VertexQueue(getVertexCount());
        Vertex start = getEntrance();
        Vertex exit = getExit();
        start.visit(null);
        int visitedCount = 1;
        queue.enqueue(start);

        while (!queue.isEmpty() && !exit.isVisited())
        {
            Vertex current = queue.dequeue();
            for (int i = 0; i < current.getNeighborCount(); i++)
            {
                Vertex next = current.getNeighbor(i);
                if (!next.isVisited())
                {
                    next.visit(current);
                    visitedCount++;
                    queue.enqueue(next);
                    // The first visit gives the minimum number of moves.
                    if (next == exit)
                    {
                        break;
                    }
                }
            }
        }
        return new PathResult(exit, visitedCount);
    }

    private static class QueueEntry implements Comparable<QueueEntry>
    {
        private final Vertex vertex;
        private final Vertex previous;
        private final long cost;

        public QueueEntry(Vertex vertex, Vertex previous, long cost)
        {
            this.vertex = vertex;
            this.previous = previous;
            this.cost = cost;
        }

        @Override
        public int compareTo(QueueEntry other)
        {
            if (cost < other.cost)
            {
                return -1;
            }
            else if (cost > other.cost)
            {
                return 1;
            }
            else
            {
                return 0;
            }
        }
    }

    @Override
    public PathResult getCheapestPath()
    {
        resetVertices();
        PriorityQueue<QueueEntry> queue = new PriorityQueue<>();
        Vertex start = getEntrance();
        // The entrance also has a cost in a weighted maze.
        queue.add(new QueueEntry(start, null, start.getCost()));
        int visitedCount = 0;

        while (!queue.isEmpty())
        {
            QueueEntry entry = queue.remove();
            Vertex current = entry.vertex;
            if (current.isVisited())
            {
                continue;
            }

            // The cheapest route to this vertex is now known.
            current.visit(entry.previous);
            visitedCount++;
            if (current == getExit())
            {
                break;
            }
            for (int i = 0; i < current.getNeighborCount(); i++)
            {
                Vertex next = current.getNeighbor(i);
                if (!next.isVisited())
                {
                    long cost = entry.cost + next.getCost();
                    queue.add(new QueueEntry(next, current, cost));
                }
            }
        }
        return new PathResult(getExit(), visitedCount);
    }
}
