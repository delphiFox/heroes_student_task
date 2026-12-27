package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.List;

public final class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    PathFinder BFS = new PathFinder();

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        // Отвечает за поиск наикратчайшего пути между атакующим и атакуемым юнитом

        // Ширина 27, высота 21
        // Граф невзвешенный (значит каждое ребро имеет вес 1)
        // Задача: нахождение пути с минимальным количеством рёбер
        return BFS.shortestPath(attackUnit.getxCoordinate(), attackUnit.getyCoordinate(), targetUnit.getxCoordinate(), targetUnit.getyCoordinate());
    }
}
