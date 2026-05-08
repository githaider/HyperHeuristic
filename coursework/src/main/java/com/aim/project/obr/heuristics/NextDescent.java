package com.aim.project.obr.heuristics;


import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;


/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class NextDescent extends HeuristicOperators implements HeuristicInterface {

	public NextDescent(Random oRandom) {
	
		super(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        int n = route.length;
        if (n < 2) return oSolution.getNumberOfLocations();

        int currentscore = oSolution.getObjectiveFunctionValue();

        //as per spec iterations only happens if:
        int maxPasses = 1;
        if (dDepthOfSearch >= 0.0 && dDepthOfSearch < 0.2) maxPasses = 1;
        else if (dDepthOfSearch >= 0.2 && dDepthOfSearch < 0.4) maxPasses = 2;
        else if (dDepthOfSearch >= 0.4 && dDepthOfSearch < 0.6) maxPasses = 3;
        else if (dDepthOfSearch >= 0.6 && dDepthOfSearch < 0.8) maxPasses = 4;
        else if (dDepthOfSearch >= 0.8 && dDepthOfSearch <= 1.0) maxPasses = 5;

        for (int i = 0; i < maxPasses; i++) {
            boolean improvement = true;

        //loop for improvement
            while (improvement) {
                improvement = false;

                //randomise starting position
                int startingIndex = this.m_oRandom.nextInt(n-1);

                for (int k = 0; k < n - 1; k++) {

                    //in case we are at index.MAX
                    int j = (startingIndex + k) % (n-1);

                    int prev = (j == 0) ? -1 : route[j - 1];
                    int u = route[j];
                    int v = route[j + 1];
                    int next = (j + 1 == n - 1) ? -1 : route[j + 2];

                    int oldCost = getEdgeCost(prev, u) + getEdgeCost(u, v) + getEdgeCost(v, next);
                    int newCost = getEdgeCost(prev, v) + getEdgeCost(v, u) + getEdgeCost(u, next);

                    //only swap if its better
                    if (currentscore - oldCost + newCost < currentscore) {

                        route[j] = v; //apply swap
                        route[j + 1] = u;

                        //update score in use
                        currentscore = currentscore - oldCost + newCost;

                        improvement = true; // restart while loop here
                        break;//end loop
                    }
                }
            }

        }
        oSolution.setObjectiveFunctionValue(currentscore);
        return currentscore;
	}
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
