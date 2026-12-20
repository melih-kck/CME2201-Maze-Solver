import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MazeGraphTest {
    @TempDir Path dir;

    private MazeGraph graph(String rows) throws IOException {
        Path input = Files.writeString(dir.resolve("maze.txt"), rows);
        return new MazeGraph(new Maze(input.toFile()));
    }

    @Test
    void longerDetourAvoidsTheExpensiveCell() throws IOException {
        var maze = graph("11111\n1###1\n19111\n##1##");
        var shortest = maze.getShortestPath();
        assertEquals(5, shortest.getLength());
        var cheapest = maze.getCheapestPath();
        assertTrue(cheapest.isFound());
        assertEquals(9, cheapest.getLength());
        assertEquals(10, cheapest.getTotalCost());
        assertEquals(10, cheapest.getCellCount());
        assertSame(maze.getEntrance(), cheapest.getVertex(0));
        assertSame(maze.getExit(), cheapest.getVertex(9));
        for (int i = 1; i < cheapest.getCellCount(); i++) {
            var a = cheapest.getVertex(i - 1);
            var b = cheapest.getVertex(i);
            assertEquals(1, Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getColumn() - b.getColumn()));
        }
        assertEquals(14, shortest.getTotalCost());
    }

    @Test
    void disconnectedExitStaysUnreachableAcrossSearches() throws IOException {
        var maze = graph("# ###\n#####\n### #");
        assertEquals(2, maze.getVertexCount());
        assertEquals(0, maze.getEdgeCount());
        for (var path : new PathResult[]{maze.depthFirstSearch(), maze.breadthFirstSearch(),
                maze.getShortestPath(), maze.getCheapestPath()}) {
            assertFalse(path.isFound());
            assertEquals(-1, path.getLength());
            assertEquals(0, path.getCellCount());
        }
    }

    @Test
    void entranceCostCountsEvenWithoutMoving() throws IOException {
        var path = graph("7").getCheapestPath();
        assertTrue(path.isFound());
        assertEquals(0, path.getLength());
        assertEquals(7, path.getTotalCost());
    }

    @Test
    void repeatedSearchesResetVisitedVertices() throws IOException {
        var maze = graph("# ##\n#  #\n## #");
        assertEquals(4, maze.getVertexCount());
        assertEquals(3, maze.getEdgeCount());
        assertEquals(3, maze.depthFirstSearch().getLength());
        assertEquals(3, maze.breadthFirstSearch().getLength());
        assertEquals(3, maze.getShortestPath().getLength());
        assertEquals(3, maze.breadthFirstSearch().getLength());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "###", "1 1", "##\n# #", "#0#", "#x#"})
    void malformedInputIsRejected(String input) {
        assertThrows(IllegalArgumentException.class, () -> graph(input));
    }
}
