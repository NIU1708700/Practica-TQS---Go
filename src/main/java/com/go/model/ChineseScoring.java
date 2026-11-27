package com.go.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ChineseScoring extends Scoring {
    public ChineseScoring(double komi) {
        super(komi);
    }

    @Override
    public Map<Color, Double> calculate(Board board) {
        assert board != null;

        Map<Color, Integer> territory = countTerritory(board);

        double black = board.count(Color.Black) + territory.get(Color.Black);
        double white = board.count(Color.White) + territory.get(Color.White) + getKomi();

        return Map.of(Color.Black, black, Color.White, white);
    }

    // Each empty region belongs to a color only if every stone around it is of that color
    private Map<Color, Integer> countTerritory(Board board) {
        Map<Color, Integer> territory = new EnumMap<>(Color.class);
        for (Color color : Color.values()) {
            territory.put(color, 0);
        }

        Set<Position> visited = new HashSet<>();
        int size = board.getSize();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Position start = new Position(col, row);
                if (board.get(start).isPresent() || visited.contains(start)) continue;

                int regionSize = 0;
                Set<Color> borders = EnumSet.noneOf(Color.class);
                Deque<Position> pending = new ArrayDeque<>();
                pending.add(start);
                visited.add(start);

                while (!pending.isEmpty()) {
                    Position current = pending.poll();
                    regionSize++;
                    for (Position neighbor : board.getNeighbors(current)) {
                        Optional<Color> stone = board.get(neighbor);
                        if (stone.isPresent()) {
                            borders.add(stone.get());
                        } else if (visited.add(neighbor)) {
                            pending.add(neighbor);
                        }
                    }
                }

                if (borders.size() == 1) {
                    territory.merge(borders.iterator().next(), regionSize, Integer::sum);
                }
            }
        }
        return territory;
    }
}
