package com.nexus.graph;

import com.nexus.model.enums.District;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public final class Dijkstra {
    private Dijkstra() {
    }

    public static PathResult shortestPath(CityGraph graph, District start, District goal) {
        Map<District, Integer> dist = new EnumMap<>(District.class);
        Map<District, District> prev = new EnumMap<>(District.class);
        PriorityQueue<District> queue = new PriorityQueue<>(Comparator.comparingInt(dist::get));

        for (District d : District.values()) {
            dist.put(d, Integer.MAX_VALUE);
        }
        dist.put(start, 0);
        queue.add(start);

        while (!queue.isEmpty()) {
            District current = queue.poll();
            if (current == goal) {
                break;
            }
            if (dist.get(current) == Integer.MAX_VALUE) {
                continue;
            }
            for (Map.Entry<District, Integer> entry : graph.neighbors(current).entrySet()) {
                District neighbor = entry.getKey();
                int alt = dist.get(current) + entry.getValue();
                if (alt < dist.get(neighbor)) {
                    dist.put(neighbor, alt);
                    prev.put(neighbor, current);
                    queue.remove(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        if (!dist.containsKey(goal) || dist.get(goal) == Integer.MAX_VALUE) {
            return new PathResult(Collections.emptyList(), Integer.MAX_VALUE);
        }

        List<District> path = new ArrayList<>();
        for (District at = goal; at != null; at = prev.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return new PathResult(path, dist.get(goal));
    }

    public static final class PathResult {
        private final List<District> path;
        private final int totalMinutes;

        public PathResult(List<District> path, int totalMinutes) {
            this.path = path;
            this.totalMinutes = totalMinutes;
        }

        public List<District> getPath() {
            return path;
        }

        public int getTotalMinutes() {
            return totalMinutes;
        }

        public boolean isReachable() {
            return totalMinutes != Integer.MAX_VALUE && !path.isEmpty();
        }
    }
}
