package com.example.sarsasimulationplatform.utils;

import com.example.sarsasimulationplatform.entity.SpatialPDGame;
import com.example.sarsasimulationplatform.entity.World;
import com.example.sarsasimulationplatform.rule.LearningPattern;
import com.example.sarsasimulationplatform.rule.MigrationPattern;
import com.example.sarsasimulationplatform.rule.NeighbourCoverage;
import com.example.sarsasimulationplatform.rule.StrategyPattern;
import com.example.sarsasimulationplatform.test.Test;

import java.util.ArrayList;
import java.util.List;

public final class SimulationRunner {

    private SimulationRunner() {
    }

    public static SimulationSeries runSeries(
            int length,
            int stateMode,
            float density,
            float b,
            float pi,
            int maxMcs,
            int sampleEveryMcs,
            int repeats,
            int tailWindow,
            int model
    ) {
        Aggregation aggregation = new Aggregation(maxMcs, sampleEveryMcs);
        int updatesPerMcs = 0;

        for (int repeatIndex = 0; repeatIndex < repeats; repeatIndex++) {
            RunResult runResult = runSingleSeries(
                    length,
                    stateMode,
                    density,
                    b,
                    pi,
                    maxMcs,
                    sampleEveryMcs,
                    model
            );
            aggregation.add(runResult.sampledRates);
            updatesPerMcs = runResult.updatesPerMcs;
        }

        List<Double> averagedRates = aggregation.average(repeats);
        List<Integer> sampledMcs = aggregation.sampledMcs();
        double minValue = averagedRates.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double maxValue = averagedRates.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        double finalValue = averagedRates.get(averagedRates.size() - 1);
        double tailAverage = calculateTailAverage(averagedRates, tailWindow);

        return new SimulationSeries(
                sampledMcs,
                averagedRates,
                minValue,
                maxValue,
                finalValue,
                tailAverage,
                stateMode,
                density,
                b,
                pi,
                maxMcs,
                sampleEveryMcs,
                repeats,
                tailWindow,
                updatesPerMcs
        );
    }

    private static RunResult runSingleSeries(
            int length,
            int stateMode,
            float density,
            float b,
            float pi,
            int maxMcs,
            int sampleEveryMcs,
            int model
    ) {
        Test.stateMode = stateMode;
        float internalR = b - 1.0f;

        SpatialPDGame game = new SpatialPDGame(false);
        game.initSpatialPDGame(
                length,
                density,
                internalR,
                pi,
                LearningPattern.MAXPAYOFF,
                MigrationPattern.RANDOM,
                StrategyPattern.TWO,
                NeighbourCoverage.Von,
                1,
                model
        );

        World world = game.getWorld();
        int updatesPerMcs = Math.max(1, world.getIndividualList().size());
        List<Double> sampledRates = new ArrayList<>();
        double latestRate = world.getGlobalCooperationLevel();
        sampledRates.add(latestRate);

        for (int mcs = 1; mcs <= maxMcs; mcs++) {
            game.run(updatesPerMcs);
            latestRate = world.getGlobalCooperationLevel();

            if (mcs % sampleEveryMcs == 0) {
                sampledRates.add(latestRate);
            }
        }

        int targetSize = maxMcs / sampleEveryMcs + 1;
        while (sampledRates.size() < targetSize) {
            sampledRates.add(latestRate);
        }

        return new RunResult(sampledRates, updatesPerMcs);
    }

    private static double calculateTailAverage(List<Double> averagedRates, int tailWindow) {
        int startIndex = Math.max(0, averagedRates.size() - tailWindow);
        double sum = 0.0;
        for (int i = startIndex; i < averagedRates.size(); i++) {
            sum += averagedRates.get(i);
        }
        return sum / (averagedRates.size() - startIndex);
    }

    private record RunResult(List<Double> sampledRates, int updatesPerMcs) {
    }

    private static final class Aggregation {
        private final int sampleEveryMcs;
        private final List<Double> sums;

        private Aggregation(int maxMcs, int sampleEveryMcs) {
            this.sampleEveryMcs = sampleEveryMcs;
            this.sums = new ArrayList<>();
            int sampleCount = maxMcs / sampleEveryMcs + 1;
            for (int i = 0; i < sampleCount; i++) {
                sums.add(0.0);
            }
        }

        private void add(List<Double> values) {
            for (int i = 0; i < sums.size(); i++) {
                sums.set(i, sums.get(i) + values.get(i));
            }
        }

        private List<Double> average(int repeats) {
            List<Double> averages = new ArrayList<>(sums.size());
            for (double sum : sums) {
                averages.add(sum / repeats);
            }
            return averages;
        }

        private List<Integer> sampledMcs() {
            List<Integer> sampledMcs = new ArrayList<>(sums.size());
            for (int i = 0; i < sums.size(); i++) {
                sampledMcs.add(i * sampleEveryMcs);
            }
            return sampledMcs;
        }
    }
}
