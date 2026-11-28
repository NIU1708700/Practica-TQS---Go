package com.go.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

// Base class of the scoring systems. Each subclass decides what counts as points;
// the territory calculation is shared by all of them.
public abstract class Scoring {
    // Points given to White to compensate for Black playing first
    private double komi;

    public Scoring(double komi) {
        assert komi >= 0;

        this.komi = komi;
    }

    protected double getKomi() {
        return komi;
    }

    // Returns the points of each color for the given board
    public abstract Map<Color, Double> calculate(Board board);

    // Each empty region belongs to a color only if every stone around it is of that color
    // Goes through the board; every empty, not yet visited intersection starts a new region,
    // which is explored with a BFS that counts its size and the colors on its border.
    protected Map<Color, Integer> countTerritory(Board board) {
        Map<Color, Integer> territory = new EnumMap<>(Color.class);
        for (Color color : Color.values()) {
            territory.put(color, 0);
        }

        Set<Position> visited = new HashSet<>();
        int size = board.getSize();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Position start = new Position(col, row);
                // Stones and intersections of an already counted region are skipped
                if (board.get(start).isPresent() || visited.contains(start)) continue;

                int regionSize = 0;
                Set<Color> borders = EnumSet.noneOf(Color.class);
                Deque<Position> pending = new ArrayDeque<>();
                pending.add(start);
                visited.add(start);

                // BFS over the empty region: stones found around it are its border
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

                // Touching both colors (or none) = neutral, it counts for nobody
                if (borders.size() == 1) {
                    territory.merge(borders.iterator().next(), regionSize, Integer::sum);
                }
            }
        }
        return territory;
    }
}
