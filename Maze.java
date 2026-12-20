import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Maze
{
    private final char[][] cells;
    private final boolean weighted;

    public Maze(File file) throws FileNotFoundException
    {
        ArrayList<String> rows = new ArrayList<>();
        Scanner input = new Scanner(file, "UTF-8");
        while (input.hasNextLine())
        {
            // Leading and trailing spaces are open cells.
            rows.add(input.nextLine());
        }
        input.close();

        // Do not solve a partial maze if reading stopped early.
        if (input.ioException() != null)
        {
            throw new IllegalArgumentException("Cannot read the complete maze as UTF-8.");
        }
        if (rows.isEmpty())
        {
            throw new IllegalArgumentException("The maze has no open cells.");
        }

        int width = rows.get(0).length();
        for (int row = 0; row < rows.size(); row++)
        {
            if (width == 0 || rows.get(row).length() != width)
            {
                throw new IllegalArgumentException("Check the width of row " + (row + 1));
            }
        }

        cells = new char[rows.size()][width];
        boolean hasSpace = false;
        boolean hasDigit = false;
        for (int row = 0; row < rows.size(); row++)
        {
            String line = rows.get(row);
            for (int column = 0; column < width; column++)
            {
                char cell = line.charAt(column);
                cells[row][column] = cell;
                if (cell == ' ')
                {
                    hasSpace = true;
                }
                else if (cell >= '1' && cell <= '9')
                {
                    hasDigit = true;
                }
                else if (cell != '#')
                {
                    throw new IllegalArgumentException("Invalid cell at " + (row + 1) + "-" + (column + 1));
                }
            }
        }
        if (!hasSpace && !hasDigit)
        {
            throw new IllegalArgumentException("The maze has no open cells.");
        }
        if (hasSpace && hasDigit)
        {
            throw new IllegalArgumentException("Use either spaces or digits for all open cells.");
        }
        weighted = hasDigit;
    }

    public int getHeight()
    {
        return cells.length;
    }

    public int getWidth()
    {
        return cells[0].length;
    }

    public boolean isWeighted()
    {
        return weighted;
    }

    public char getCell(int row, int column)
    {
        return cells[row][column];
    }

    public void printPath(PathResult result)
    {
        boolean[][] onPath = new boolean[getHeight()][getWidth()];
        for (int i = 0; i < result.getCellCount(); i++)
        {
            Vertex vertex = result.getVertex(i);
            onPath[vertex.getRow()][vertex.getColumn()] = true;
        }
        for (int row = 0; row < getHeight(); row++)
        {
            char[] line = new char[getWidth()];
            for (int column = 0; column < line.length; column++)
            {
                if (cells[row][column] == '#')
                {
                    line[column] = '#';
                }
                else if (!onPath[row][column])
                {
                    line[column] = ' ';
                }
                else
                {
                    line[column] = weighted ? cells[row][column] : '.';
                }
            }
            System.out.println(line);
        }
    }
}
