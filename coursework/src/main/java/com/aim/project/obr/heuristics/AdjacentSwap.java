package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class AdjacentSwap extends HeuristicOperators implements HeuristicInterface {

	public AdjacentSwap(Random oRandom) {

		super(oRandom);
	}

    /**
     * TODO - delta evaluation
     *
     * @param oSolution The solution to which the heuristic is applied. This solution may be modified during the method execution.
     * @param dDepthOfSearch The parameter controlling the extent or depth of exploration performed during the heuristic's application.
     * @param dIntensityOfMutation The parameter controlling the extent or intensity of changes introduced by the heuristic.
     * @return
     */
	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
        //get bus stops from solution
        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        int n = route.length;

        if (n < 2) return oSolution.getObjectiveFunctionValue();
        int currentscore = oSolution.getObjectiveFunctionValue();

        // iom mapping
        int maxSwaps = 1;
        if (dIntensityOfMutation < 0.2);
        else if (dIntensityOfMutation < 0.4) maxSwaps = 2;
        else if (dIntensityOfMutation < 0.6) maxSwaps = 4;
        else if (dIntensityOfMutation < 0.8) maxSwaps = 8;
        else if (dIntensityOfMutation < 1.0) maxSwaps = 16;
        else maxSwaps = 32;

        //swap loop
        for (int pass = 0; pass < maxSwaps; pass++) {
            //randomise selection
            int i = this.m_oRandom.nextInt(n - 1);

            int prev = (i == 0) ? -1 : route[i - 1];
            int u = route[i];
            int v = route[i + 1];
            int next = (i + 1 == n - 1) ? -1 : route[i + 2];

            int oldCost = getEdgeCost(prev, u) + getEdgeCost(u, v) + getEdgeCost(v, next);
            int newCost = getEdgeCost(prev, v) + getEdgeCost(v, u) + getEdgeCost(u, next);

            route[i] = v;
            route[i + 1] = u;
            currentscore = currentscore - oldCost + newCost;
        }

        oSolution.setObjectiveFunctionValue(currentscore);

        return currentscore;
	}

    private int getEdgeCost(int from, int to) {
        // to poi
        if (from == -1) {
            return m_oObjectiveFunction.getDistanceBetweenBusDepotAndPoI(to);
        }
        // to depot
        else if (to == -1) {
            return m_oObjectiveFunction.getDistanceBetweenBusDepotAndPoI(from);
        }
        // If it's just a normal drive between two PoIs
        else {
            return m_oObjectiveFunction.getCost(from, to);
        }
    }

	@Override
	public boolean isCrossover() {

		// TODO
		return false;
	}

	@Override
	public boolean usesIntensityOfMutation() {

		// TODO
		return true;
	}

	@Override
	public boolean usesDepthOfSearch() {

		// TODO
		return false;
	}

}
