package com.example.sarsasimulationplatform.entity;

import com.example.sarsasimulationplatform.rule.LearningPattern;
import com.example.sarsasimulationplatform.rule.MigrationPattern;

/**
 * Created by hyx on 2015/6/7.
 */
public interface Evoluteble {
    void learning(float pi, LearningPattern learningPattern);

    void migrate(MigrationPattern migrationPattern);

    int updateIndividualStrategy();
}
