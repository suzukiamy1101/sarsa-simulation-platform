package com.example.sarsasimulationplatform.rule;

import com.example.sarsasimulationplatform.entity.Evoluteble;

/**
 * Created by hyx on 2015/6/7.
 */
public enum EvolutionPattern {
    /**
     * ��ѡ��Ǩ��λ�ã��ٽ��в��Ը��� ��
     */
    CDO {
        @Override
        public int evolute(Evoluteble world,
                             float pi, float qi,
                             LearningPattern learningPattern, MigrationPattern migrationPattern) {
            int change = 0;
            world.learning(pi, learningPattern);
            world.migrate( migrationPattern);
            change = world.updateIndividualStrategy();

            return change;
        }
    },
    /**
     * ���в��Ը��£���ѡ��Ǩ��λ�� ��
     */
    COD {
        @Override
        public int evolute(Evoluteble world, float pi, float qi, LearningPattern learningPattern, MigrationPattern migrationPattern) {
            int change = 0;
            world.learning(pi, learningPattern);   //ÿ����������Լ�Ҫ�ı�Ĳ���
            change = world.updateIndividualStrategy();//ÿ�����嶼�ı�
            world.migrate( migrationPattern);   //ÿ�����嶼�ƶ�

            return change;
        }
    };

    /**Эͬ�ݻ�
     * @return �����ݻ��ı���Եĸ�����Ŀ*/
    abstract public int evolute(Evoluteble world, float pi, float qi, LearningPattern learningPattern,
                                  MigrationPattern migrationPattern);


}
