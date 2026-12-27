package programs;

import com.battle.heroes.army.programs.Edge;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static java.util.Objects.nonNull;

public class PathFinder {
    /**
     * Смещения для шага в соседнюю клетку. Диагонали идут первыми
     */
    private static final int[][] MOVES = {
            {-1, -1}, {1, -1}, {-1, 1}, {1, 1},
            {-1,  0}, {1,  0}, {0, -1}, {0, 1}
    };

    private static final int width = 27;
    private static final int height = 21;

    private final Edge[][] cameFrom;      // «откуда пришли» — для восстановления пути

    public PathFinder() {
        this.cameFrom = new Edge[height][width];
    }

    /**
     * Определяем маршрут от атакующего к атакуемому юниту.
     * Возвращает список Edge от старта к цели. Если путь не найден — пустой список

     * Поиск кратчайшего маршрута через BFS (поиск в ширину) — для невзвешенного графа он даёт кратчайший путь за O(W·H).
     * BFS обходит поле «волнами» — первая клетка (вершина) цели, которую он достигнет, лежит на кратчайшем маршруте, потому что все шаги равнозначны по «стоимости».
     * При обходе каждая вершина посещается ровно один раз.
     * Восстановление пути идёт от цели назад по массиву cameFrom
     * Разрешенено ходить по диагонали
     */
    public List<Edge> shortestPath(int startX, int startY, int targetX, int targetY) {
        // Проверка, что находимся в пределах поля
        if (!inBounds(startX, startY) || !inBounds(targetX, targetY)) {
            return List.of();
        }

        for (Edge[] row : cameFrom)
            Arrays.fill(row, null);

        boolean[][] visited = new boolean[height][width];
        // Исходную точку помечаем как посещенную
        visited[startY][startX] = true;

        var queue = new ArrayDeque<Edge>();
        queue.addLast(new Edge(startX, startY));

        while (!queue.isEmpty()) {
            Edge current = queue.pollFirst();

            if (current.getX() == targetX && current.getY() == targetY)
                return buildPath(targetX, targetY);

            for (int[] move : MOVES) {
                int nx = current.getX() + move[0];
                int ny = current.getY() + move[1];
                if (!inBounds(nx, ny) || visited[ny][nx]) {
                    continue;
                }

                visited[ny][nx] = true;
                cameFrom[ny][nx] = current;
                queue.addLast(new Edge(nx, ny));
            }
        }

        return List.of(); // маршрута нет
    }

    /** Восстановление пути: идём от цели по ссылкам «откуда пришли» до старта */
    private List<Edge> buildPath(int targetX, int targetY) {
        var path = new LinkedList<Edge>();
        var e = new Edge(targetX, targetY);
        while (nonNull(e)) {
            path.addFirst(e);
            e = cameFrom[e.getY()][e.getX()];
        }
        return path;
    }

    /** Защита от выхода за пределы поля */
    private boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
