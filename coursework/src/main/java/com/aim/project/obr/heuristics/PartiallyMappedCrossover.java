package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.interfaces.CrossoverHeuristicInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class PartiallyMappedCrossover implements CrossoverHeuristicInterface {

    private final Random m_oRandom;
    private ObjectiveFunctionInterface m_oObjectiveFunction;

    public PartiallyMappedCrossover(Random oRandom) {
        this.m_oRandom = oRandom;
    }

    //in the case of 1 parent
    @Override
    public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {
        //if called return unchanged score 2 parents required
        return oSolution.getObjectiveFunctionValue();
    }

    //pmx logic
    @Override
    public int apply(OBRSolutionInterface oParent1, OBRSolutionInterface oParent2, OBRSolutionInterface oChild, double dDepthOfSearch, double dIntensityOfMutation) {

        int[] p1 = oParent1.getSolutionRepresentation().getSolutionRepresentation();
        int[] p2 = oParent2.getSolutionRepresentation().getSolutionRepresentation();
        int[] child = oChild.getSolutionRepresentation().getSolutionRepresentation();
        int n = p1.length;

        //randomly deciding which parent the swath comes from
        if (this.m_oRandom.nextBoolean()) {
            int[] temp = p1;
            p1 = p2;
            p2 = temp;
        }

        //choosing start stop of substring
        int cut1 = m_oRandom.nextInt(n);
        int cut2 = m_oRandom.nextInt(n);

        //cut 1 has to be smaller for pmx to work
        if (cut1 > cut2) {
            int temp = cut1;
            cut1 = cut2;
            cut2 = temp;
        }

        boolean useP1AsBase = m_oRandom.nextBoolean();

        // copy swath from p1 to child
        for (int i = cut1; i <= cut2; i++) {
            child[i] = p1[i];
        }

        //fill in remaining area from p2
        for (int i = 0; i < n; i++) {

            //skip swath because its existing
            if (i >= cut1 && i <= cut2) continue;

            //track current index of p2
            int candidate = p2[i];

            // if number is in swath we have to map it to a new num using helper
            while (contains(child, cut1, cut2, candidate)) {
                candidate = getMappedValue(p1, p2, cut1, cut2, candidate);
            }

            //drop checked var into child
            child[i] = candidate;
        }

        //calc child objfuncval
        int newScore = m_oObjectiveFunction.getObjectiveFunctionValue(oChild.getSolutionRepresentation());
        oChild.setObjectiveFunctionValue(newScore);

        return newScore;
    }

    //helper to check for duplicates
    private boolean contains(int[] array, int start, int end, int value) {
        for (int i = start; i <= end; i++) {
            if (array[i] == value) return true;
        }
        return false;
    }

    //replacements found with p1 p2 mapping
    private int getMappedValue(int[] p1, int[] p2, int start, int end, int value) {
        for (int i = start; i <= end; i++) {
            if (p1[i] == value) {
                return p2[i];
            }
        }
        return value; //safety
    }

    @Override
    public void setObjectiveFunction(ObjectiveFunctionInterface oObjectiveFunction) {
        this.m_oObjectiveFunction = oObjectiveFunction;
    }

    @Override
    public boolean isCrossover() {
        return true;
    }

    @Override
    public boolean usesIntensityOfMutation() {
        return false;
    }

    @Override
    public boolean usesDepthOfSearch() {
        return false;
    }
}