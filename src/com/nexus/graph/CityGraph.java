package com.nexus.graph;

import com.nexus.model.enums.District;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class CityGraph {
    private final Map<District, Map<District, Integer>> adjacency = new EnumMap<>(District.class);

    public CityGraph() {
        for (District d : District.values()) {
            adjacency.put(d, new EnumMap<>(District.class));
        }
    }

    public void addEdge(District a, District b, int minutes) {
        adjacency.get(a).put(b, minutes);
        adjacency.get(b).put(a, minutes);
    }

    public Map<District, Integer> neighbors(District from) {
        return adjacency.get(from);
    }

    public static CityGraph fromEdgeList(List<String[]> edges) {
        CityGraph graph = new CityGraph();
        for (String[] edge : edges) {
            District a = District.valueOf(edge[0].trim().toUpperCase());
            District b = District.valueOf(edge[1].trim().toUpperCase());
            int weight = Integer.parseInt(edge[2].trim());
            graph.addEdge(a, b, weight);
        }
        return graph;
    }

    public static CityGraph fromJsonEdges(List<List<Object>> rawEdges) {
        CityGraph graph = new CityGraph();
        for (List<Object> row : rawEdges) {
            District a = District.valueOf(row.get(0).toString().toUpperCase());
            District b = District.valueOf(row.get(1).toString().toUpperCase());
            int weight = ((Number) row.get(2)).intValue();
            graph.addEdge(a, b, weight);
        }
        return graph;
    }
}
