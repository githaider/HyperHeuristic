package com.aim.project.obr.heuristics;

import java.util.Random;

import com.aim.project.obr.interfaces.HeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class Reinsertion extends HeuristicOperators implements HeuristicInterface {


	public Reinsertion(Random oRandom) {

		super(oRandom);
	}

	@Override
	public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        // TODO
        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();
        int n = route.length;

        //need atleast 2 stops
        if (n < 2) return oSolution.getObjectiveFunctionValue();

        //iom mapping
        int maxReinsertions = 1;
        if (dIntensityOfMutation < 0.2) maxReinsertions = 1;
        else if (dIntensityOfMutation < 0.4) maxReinsertions = 2;
        else if (dIntensityOfMutation < 0.6) maxReinsertions = 3;
        else if (dIntensityOfMutation < 0.8) maxReinsertions = 4;
        else maxReinsertions = 5;

        //loop bulldoze logic
        for (int pass = 0; pass < maxReinsertions; pass++) {
            int i = m_oRandom.nextInt(n);
            int j = m_oRandom.nextInt(n);
            while (i == j) j = m_oRandom.nextInt(n);

            int u = route[i];

            if (i < j) {
                for (int k = i; k < j; k++) route[k] = route[k + 1];
            } else {
                for (int k = i; k > j; k--) route[k] = route[k - 1];
            }
            route[j] = u; //set change
        }

        // recalculating new
        int newScore = m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
        oSolution.setObjectiveFunctionValue(newScore);

        return newScore;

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
