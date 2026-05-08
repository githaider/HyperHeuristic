package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

/**
 *2-Opt Descent heuristic.
 *iteratively attempts random 2-Opt swaps
 *if the solution improves its is kept
 *iterations controlled by dos parameter
 */
public class TwoOptDescent extends HeuristicOperators implements HeuristicInterface {

    public TwoOptDescent(Random oRandom) {
        super(oRandom);
    }

    @Override
    public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        int n = route.length;
        if (n < 3) return oSolution.getObjectiveFunctionValue();

        int currentScore = oSolution.getObjectiveFunctionValue();

        //iterations as per mapping
        int maxPasses = 1;
        if (dDepthOfSearch >= 0.0 && dDepthOfSearch < 0.2) maxPasses = 1;
        else if (dDepthOfSearch >= 0.2 && dDepthOfSearch < 0.4) maxPasses = 2;
        else if (dDepthOfSearch >= 0.4 && dDepthOfSearch < 0.6) maxPasses = 3;
        else if (dDepthOfSearch >= 0.6 && dDepthOfSearch < 0.8) maxPasses = 4;
        else if (dDepthOfSearch >= 0.8 && dDepthOfSearch <= 1.0) maxPasses = 5;

        //descent Loop
        for (int pass = 0; pass < maxPasses; pass++) {

            int cut1 = this.m_oRandom.nextInt(n);
            int cut2 = this.m_oRandom.nextInt(n);

            while (cut1 == cut2 || Math.abs(cut1 - cut2) <= 1 || Math.abs(cut1 - cut2) == n - 1) {
                cut1 = this.m_oRandom.nextInt(n);
                cut2 = this.m_oRandom.nextInt(n);
            }

            if (cut1 > cut2) {
                int temp = cut1;
                cut1 = cut2;
                cut2 = temp;
            }

            //apply reversal
            reverseSegment(route, cut1, cut2);

            //new score
            oSolution.getSolutionRepresentation().setSolutionRepresentation(route);
            int newScore = m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());

            //better or worse
            if (newScore < currentScore) {
                currentScore = newScore;
                oSolution.setObjectiveFunctionValue(currentScore);
            } else {
                reverseSegment(route, cut1, cut2);
                oSolution.getSolutionRepresentation().setSolutionRepresentation(route);
            }
        }

        return currentScore;
    }

    /**
     * Helper method to cleanly reverse a chunk of the array
     */
    private void reverseSegment(int[] route, int left, int right) {
        while (left < right) {
            int temp = route[left];
            route[left] = route[right];
            route[right] = temp;
            left++;
            right--;
        }
    }

    @Override
    public boolean isCrossover() {
        return false;
    }

    @Override
    public boolean usesIntensityOfMutation() {
        return false;
    }

    @Override
    public boolean usesDepthOfSearch() {
        return true;
    }
}