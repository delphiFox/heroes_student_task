package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public final class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    private static final int VERTICAL_UNIT_SIZE = 21;
    private static final int HORIZONTAL_UNIT_SIZE = 3;

    /**
      - возвращает список юнитов, которые могут атаковать
      - юнит может быть атакован, только если он не закрыт
      - unitsByRow - юниты противника: 24..26 (атакует компьютер), 0..2 (атакует игрок). Т.е., в unitsByRow юниты того, кого атакуют
      - isLeftArmyTarget = true - атаке подвергается компьютер (left), иначе - игрок
      - цель: исключить ненужные попытки поиска кратчайшего пути между юнитами, которые не могут атаковать друг друга

        Требуется вернуть незакрытых юнитов из unitsByRow - это будут те юниты, которых можно атаковать
        По переписке в VK: Юнит защищен, когда за ним в соседней клетке стоит другой юнит. Если между юнитами пустая клетка, то юнит не защищен
        Простыми словами: юнита можно атаковать, если прямо перед ним никого нет
    */
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Создание перечня подходящих для атаки юнитов

        // Выбираем доступные юниты пользователя
        Unit[][] presenceUnitMatrix = new Unit[VERTICAL_UNIT_SIZE][HORIZONTAL_UNIT_SIZE];
        for (var verticalData : unitsByRow) {
            for (var unit : verticalData) {
                int x = isLeftArmyTarget ? unit.getxCoordinate() : unit.getxCoordinate() - 24;
                int y = unit.getyCoordinate();
                presenceUnitMatrix[y][x] = unit;
            }
        }

        var availableUnits = new ArrayList<Unit>();
        for (var u : presenceUnitMatrix) {
            if (isLeftArmyTarget) {
                // Юнит переднего плана всегда доступен для атаки
                if (nonNull(u[2]))
                    availableUnits.add(u[2]);

                // Средний юнит доступен для атаки, если отсутствует передний
                if (nonNull(u[1]) && isNull(u[2]))
                    availableUnits.add(u[1]);

                // Последний юнит доступен для атаки, если отсутствует средний
                if (nonNull(u[0]) && isNull(u[1]))
                    availableUnits.add(u[0]);
            } else {
                // Юнит переднего плана всегда доступен для атаки
                if (nonNull(u[0]) && u[0].isAlive())
                    availableUnits.add(u[0]);

                // Средний юнит доступен для атаки, если отсутствует передний
                if (nonNull(u[1]) && u[1].isAlive() && isNull(u[0]))
                    availableUnits.add(u[1]);

                // Последний юнит доступен для атаки, если отсутствует средний
                if (nonNull(u[2]) && u[2].isAlive() && isNull(u[1]))
                    availableUnits.add(u[2]);
            }
        }

        return availableUnits;
    }
}
