package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

public final class SimulateBattleImpl implements SimulateBattle {
    // Позволяет логировать. Использовать после каждой атаки юнита (метод printBattleLog, параметры: атакующий юнит и юнит-цель атаки)
    private PrintBattleLog printBattleLog;

    volatile boolean running = true;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (running) {
            long playerArmyUnitAlive = playerArmy.getUnits().stream().filter(Unit::isAlive).count();
            if (playerArmyUnitAlive <= 0) {
                running = false;
                break;
            }

            Unit unitPlayer = playerArmy.getUnits().stream().filter(Unit::isAlive).toList().getFirst();
            Unit targetUnitComputer = unitPlayer.getProgram().attack();
            printBattleLog.printBattleLog(unitPlayer, targetUnitComputer);


            long computerArmyUnitAlive = computerArmy.getUnits().stream().filter(Unit::isAlive).count();
            if (computerArmyUnitAlive <= 0) {
                running = false;
                break;
            }

            // Первым должен ходить самый сильный юнит - todo с армией компьютера этого делать нельзя, т.к. исчезает визуализация
            Unit unitComputer = computerArmy.getUnits().stream().filter(Unit::isAlive).toList().getFirst();
            Unit targetUnitPlayer = unitComputer.getProgram().attack();
            printBattleLog.printBattleLog(unitComputer, targetUnitPlayer);
        }
    }
}
