package com.example.sarsasimulationplatform.utils;

import java.util.List;

public record SimulationSeries(
        List<Integer> steps,
        List<Double> cooperationRates,
        double minValue,
        double maxValue,
        double finalValue,
        double tailAverage,
        int stateMode,
        float d0,
        float b,
        float pi,
        int maxMcs,
        int sampleEveryMcs,
        int repeats,
        int tailWindow,
        int updatesPerMcs
) {
    public SimulationSeries {
        steps = List.copyOf(steps);
        cooperationRates = List.copyOf(cooperationRates);
    }
}
