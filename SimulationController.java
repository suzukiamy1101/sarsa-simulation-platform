package com.example.sarsasimulationplatform.controller;

import com.example.sarsasimulationplatform.utils.SimulationRunner;
import com.example.sarsasimulationplatform.utils.SimulationSeries;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class SimulationController {

    @GetMapping("/api/run")
    public Map<String, Object> runSimulation(
            @RequestParam(defaultValue = "50") int L,
            @RequestParam(defaultValue = "1") int stateMode,
            @RequestParam(defaultValue = "0.30") float d0,
            @RequestParam(defaultValue = "1.40") float b,
            @RequestParam(defaultValue = "0.25") float pi,
            @RequestParam(defaultValue = "1000") int maxMcs,
            @RequestParam(defaultValue = "10") int sampleEveryMcs,
            @RequestParam(defaultValue = "10") int repeats,
            @RequestParam(defaultValue = "10") int tailWindow
    ) {
        Map<String, Object> response = new HashMap<>();

        String validationError = validateParams(L, stateMode, d0, b, pi, maxMcs, sampleEveryMcs, repeats, tailWindow);
        if (validationError != null) {
            response.put("status", "error");
            response.put("message", validationError);
            return response;
        }

        try {
            SimulationSeries series = SimulationRunner.runSeries(
                    L,
                    stateMode,
                    d0,
                    b,
                    pi,
                    maxMcs,
                    sampleEveryMcs,
                    repeats,
                    tailWindow,
                    0
            );

            response.put("status", "success");
            response.put(
                    "message",
                    String.format(
                            "Simulation finished: stateMode=%d, d0=%.2f, b=%.2f, pi=%.2f, maxMcs=%d, repeats=%d",
                            stateMode,
                            d0,
                            b,
                            pi,
                            maxMcs,
                            repeats
                    )
            );
            response.put("series", series);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("status", "error");
            response.put("message", "Simulation failed: " + e.getMessage());
        }

        return response;
    }

    private String validateParams(
            int length,
            int stateMode,
            float density,
            float b,
            float pi,
            int maxMcs,
            int sampleEveryMcs,
            int repeats,
            int tailWindow
    ) {
        if (length <= 0) {
            return "L must be greater than 0";
        }
        if (stateMode < 0 || stateMode > 6) {
            return "stateMode must be between 0 and 6";
        }
        if (density < 0 || density > 1) {
            return "d0 must be between 0 and 1";
        }
        if (b < 1 || b > 2) {
            return "b must be between 1 and 2";
        }
        if (pi < 0 || pi > 1) {
            return "pi must be between 0 and 1";
        }
        if (maxMcs <= 0) {
            return "maxMcs must be greater than 0";
        }
        if (sampleEveryMcs <= 0 || sampleEveryMcs > maxMcs) {
            return "sampleEveryMcs must be between 1 and maxMcs";
        }
        if (repeats <= 0) {
            return "repeats must be greater than 0";
        }
        if (tailWindow <= 0) {
            return "tailWindow must be greater than 0";
        }
        return null;
    }
}
