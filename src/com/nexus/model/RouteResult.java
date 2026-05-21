package com.nexus.model;

import com.nexus.model.enums.District;

import java.util.ArrayList;
import java.util.List;

public class RouteResult {
    private final EmergencyUnit unit;
    private final List<District> path;
    private final int totalMinutes;
    private final String routeText;

    public RouteResult(EmergencyUnit unit, List<District> path, int totalMinutes) {
        this.unit = unit;
        this.path = new ArrayList<>(path);
        this.totalMinutes = totalMinutes;
        this.routeText = buildRouteText(path);
    }

    private static String buildRouteText(List<District> path) {
        if (path == null || path.isEmpty()) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) {
                sb.append(" → ");
            }
            sb.append(path.get(i).getDisplayName());
        }
        return sb.toString();
    }

    public EmergencyUnit getUnit() {
        return unit;
    }

    public List<District> getPath() {
        return path;
    }

    public int getTotalMinutes() {
        return totalMinutes;
    }

    public String getRouteText() {
        return routeText;
    }
}
