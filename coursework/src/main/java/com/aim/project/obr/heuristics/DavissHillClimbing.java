package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;


/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class DavissHillClimbing extends HeuristicOperators implements HeuristicInterface {

	public DavissHillClimbing(Random oRandom) {
	
		super(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        int n = route.length;
        if (n < 2) return oSolution.getNumberOfLocations();

        int currentscore = oSolution.getObjectiveFunctionValue();

        //dos mapping
        int maxPasses = 1;
        if (dDepthOfSearch < 0.2);
        else if (dDepthOfSearch < 0.4) maxPasses = 2;
        else if (dDepthOfSearch < 0.6) maxPasses = 3;
        else if (dDepthOfSearch < 0.8) maxPasses = 4;
        else maxPasses = 5;

        //loop hill climbing
        for (int pass = 0; pass < maxPasses; pass++) {

            //create and shuffle checklist
            int[] checklist = new int[n - 1];
            for (int i = 0; i < checklist.length; i++) checklist[i] = i;

            for (int i = 0; i < checklist.length; i++) {
                int swapIdx = i + this.m_oRandom.nextInt(checklist.length - i);
                int temp = checklist[i];
                checklist[i] = checklist[swapIdx];
                checklist[swapIdx] = temp;
            }

            //go through checklist
            for (int i = 0; i < checklist.length; i++) {
                int targetIndex = checklist[i];

                int prev = (targetIndex == 0) ? -1 : route[targetIndex - 1];
                int u = route[targetIndex];
                int v = route[targetIndex + 1];
                int next = (targetIndex + 1 == n - 1) ? -1 : route[targetIndex + 2];

                int oldCost = getEdgeCost(prev, u) + getEdgeCost(u, v) + getEdgeCost(v, next);
                int newCost = getEdgeCost(prev, v) + getEdgeCost(v, u) + getEdgeCost(u, next);

                if (currentscore - oldCost + newCost < currentscore) {
                    route[targetIndex] = v;
                    route[targetIndex + 1] = u;
                    currentscore = currentscore - oldCost + newCost;
                }
            }
        }

        oSolution.setObjectiveFunctionValue(currentscore);
        return currentscore;
    }

    //helper
    private int getEdgeCost(int from, int to) {
        if (from == -1) return m_oObjectiveFunction.getDistanceBetweenBusDepotAndPoI(to);
        if (to == -1) return m_oObjectiveFunction.getDistanceBetweenBusDepotAndPoI(from);
        return m_oObjectiveFunction.getCost(from, to);
    }

	@Override
	public boolean isCrossover() {

		// TODO
		return false;
	}

	@Override
	public boolean usesIntensityOfMutation() {

		// TODO
		return false;
	}

	@Override
	public boolean usesDepthOfSearch() {

		// TODO
		return true;
	}
}
