package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public final class GeneratePresetImpl implements GeneratePreset {
    /**
     * Генерация пресета армии компьютера
     */
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        // Координаты матрицы для резмещения юнитов компьютера
        final int rows = 21;
        final int cols = 3;
        // Максимальное число юнитов одного типа
        final int MAX_UNIT_KIND = 11;

        var random = new Random();
        var unitTypes = new ArrayList<>(unitList);
        var units = new ArrayList<Unit>();

        // Множество занятых позиций (чтобы не попали два юнита в одну ячейку)
        // Теперь у юнита есть координаты
        boolean[][] occupied = new boolean[rows][cols];
        int row, col;
        for (var prototype : unitTypes) {
            for (var i = 0; i < MAX_UNIT_KIND; i++) {
                do {
                    row = random.nextInt(rows);
                    col = random.nextInt(cols);
                } while (occupied[row][col]);

                // Пометил, что теперь поле с данными координатами занято (записывать в него другого юнита нельзя)
                occupied[row][col] = true;

                Unit unit = createUnitFromPrototype(prototype, col, row, i);
                units.add(unit);
            }
        }

        // Намеренно перемешиваю сформированные юниты, чтобы дальнейший отбор был более заметным
        Collections.shuffle(units);

        // Сортировка
        units.sort(GeneratePresetImpl::effectiveUnits);

        // Выбираем "лучших", пока не исчерпаем maxPoints (1500)
        int availablePoints = maxPoints;
        // Считаем cost, чтобы это значение добавить в Army
        int totalPoints = 0;
        var armyUnit = new ArrayList<Unit>();
        for (var u : units) {
            availablePoints -= u.getCost();
            if (availablePoints <= 0)
                break;
            totalPoints += u.getCost();
            armyUnit.add(u);
        }

        var army = new Army(armyUnit);
        army.setPoints(totalPoints);
        return army;
    }

    /**
     *
     * @param prototype - Юнит, на основе которого формируется новый
     * @param x, y - Координаты юнита
     * @param n - номер юнита, уникальный в пределах группы
     */
    private static Unit createUnitFromPrototype(Unit prototype, int x, int y, int n) {
        return new Unit(
                String.format("%s %d", prototype.getName(), n),
                prototype.getUnitType(),
                prototype.getHealth(),
                prototype.getBaseAttack(),
                prototype.getCost(),
                prototype.getAttackType(),
                Map.copyOf(prototype.getAttackBonuses()),
                Map.copyOf(prototype.getDefenceBonuses()),
                x, y
        );
    }

    private static int effectiveUnits(Unit unit2, Unit unit1) {
        // Сначала сортируем, опираясь на значения атаки и стоимости
        int attack = Long.compare((long) unit1.getBaseAttack() * unit1.getCost(), (long) unit2.getBaseAttack() * unit2.getCost());
        if (attack != 0)
            return attack;

        // Если по атаке одинаковые, то сортируем, опираясь на значения здоровья и стоимости
        return Long.compare((long) unit1.getHealth() * unit1.getCost(), (long) unit2.getHealth() * unit2.getCost());
    }
}
