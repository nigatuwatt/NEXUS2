package com.nexus.service;

import com.nexus.model.Incident;
import com.nexus.model.enums.District;
import com.nexus.model.enums.IncidentType;
import com.nexus.model.enums.Priority;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FilterService {
    public List<Incident> filter(List<Incident> source,
                                 IncidentType typeFilter,
                                 Priority priorityFilter,
                                 District districtFilter) {
        Stream<Incident> stream = source.stream();
        if (typeFilter != null) {
            stream = stream.filter(i -> i.getRequiredTypes() != null
                    && i.getRequiredTypes().contains(typeFilter));
        }
        if (priorityFilter != null) {
            stream = stream.filter(i -> i.getPriority() == priorityFilter);
        }
        if (districtFilter != null) {
            stream = stream.filter(i -> i.getDistrict() == districtFilter);
        }
        return stream.collect(Collectors.toList());
    }
}
