package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

/**
 *2-Opt mutation heuristic.
 *Selects two non-adjacent indices in the route and completely reverses
 *the order of the stops between those two points.
 */
public class TwoOptSwap extends HeuristicOperators implements HeuristicInterface {

    public TwoOptSwap(Random oRandom) {
        super(oRandom);
    }

    @Override
    public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        //get bus stops array from the solution
        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        int n = route.length;

        //wont complete if its too small
        if (n < 3) return oSolution.getObjectiveFunctionValue();

        //mapping copied from adj swap
        int maxSwaps = 1;
        if (dIntensityOfMutation < 0.2) maxSwaps = 1;
        else if (dIntensityOfMutation < 0.4) maxSwaps = 2;
        else if (dIntensityOfMutation < 0.6) maxSwaps = 4;
        else if (dIntensityOfMutation < 0.8) maxSwaps = 8;
        else if (dIntensityOfMutation < 1.0) maxSwaps = 16;
        else maxSwaps = 32;

        //mutation
        for (int pass = 0; pass < maxSwaps; pass++) {

            //two random cuts
            int cut1 = this.m_oRandom.nextInt(n);
            int cut2 = this.m_oRandom.nextInt(n);

            // Ensure they are NOT adjacent and NOT the same point.
            //we dont want to do an adj swap on accident check for start and finish
            while (cut1 == cut2 || Math.abs(cut1 - cut2) <= 1 || Math.abs(cut1 - cut2) == n - 1) {
                cut1 = this.m_oRandom.nextInt(n);
                cut2 = this.m_oRandom.nextInt(n);
            }

            //makes it work properly
            if (cut1 > cut2) {
                int temp = cut1;
                cut1 = cut2;
                cut2 = temp;
            }

            //go left right swap and move inward
            int left = cut1;
            int right = cut2;

            while (left < right) {
                int tempStop = route[left];
                route[left] = route[right];
                route[right] = tempStop;

                left++;  // move inwards from left
                right--; // move inwards from right
            }
        }

        //final score calculation
        oSolution.getSolutionRepresentation().setSolutionRepresentation(route);
        int finalScore = m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
        oSolution.setObjectiveFunctionValue(finalScore);

        return finalScore;
    }

    @Override
    public boolean isCrossover() {
        return false; // This is a mutation
    }

    @Override
    public boolean usesIntensityOfMutation() {
        return true; // We use the IoM mapping to do multiple swaps!
    }

    @Override
    public boolean usesDepthOfSearch() {
        return false; // Only local search uses depth
    }
}