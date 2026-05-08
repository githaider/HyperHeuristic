package com.aim.project.obr.hyperheuristics;


import com.aim.project.obr.OBRDomain;
import com.aim.project.obr.SolutionPrinter;
import com.aim.project.obr.interfaces.OBRSolutionInterface;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;

import java.util.Arrays;

/**
 * This class extends the HyperHeuristic framework and implements a specific type of hyper-heuristic (SR_IE_HH).
 * The goal of this hyper-heuristic is to iteratively explore the solution space by applying random heuristic operators
 * and employing an improving-or-equal move acceptance criterion. This is a very basic learning hyper-heuristic.
 *
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class SR_IE_HH extends HyperHeuristic {

	private static final int SECOND_PARENT_INDEX = 2;

	private static final int BEST_ACCEPTED_INDEX = 3;

	public SR_IE_HH(long lSeed) {
		
		super(lSeed);
	}

	@Override
	protected void solve(ProblemDomain oProblem) {

		oProblem.setMemorySize(4);

		int iCurrentSolutionIndex = 0;
		int iCandidateSolutionIndex = 1;
		oProblem.initialiseSolution(iCurrentSolutionIndex);
        hasTimeExpired();

		oProblem.copySolution(iCurrentSolutionIndex, BEST_ACCEPTED_INDEX);

		double dCurrentCost = oProblem.getFunctionValue(iCurrentSolutionIndex);

        //delete after
        System.out.println("STARTING ROUTE COST: " + dCurrentCost);

        int iNumberOfHeuristics = oProblem.getNumberOfHeuristics();

		// cache indices of crossover heuristics
		boolean[] abIsCrossover = new boolean[iNumberOfHeuristics];
		Arrays.fill(abIsCrossover, false);

		for(int i : oProblem.getHeuristicsOfType(ProblemDomain.HeuristicType.CROSSOVER)) {

			abIsCrossover[i] = true;
		}

        //track scores of heuristics for selection
        int[] heuristicScores = new int[iNumberOfHeuristics];
        Arrays.fill(heuristicScores, 5); //all starts at a score of 5

		// main search loop
		double dCandidateCost;
		while(!hasTimeExpired()) {//with termination condition

            //4 roulette wheel selection
            int totalScore = 0;
            for (int score : heuristicScores) {
                totalScore += score;
            }

            //spinning the wheel and picking a random number
            int randomRoll = rng.nextInt(totalScore);

            //finding the random one
            int iHeuristicId = 0;
            int runningSum = 0;
            for (int i = 0; i < heuristicScores.length; i++) {
                runningSum += heuristicScores[i];
                if (randomRoll < runningSum) {
                    iHeuristicId = i;
                    break;
                }
            }

            //apply
			if(abIsCrossover[iHeuristicId]) {
				if(rng.nextBoolean()) {
					// randomly choose between crossover with a newly initialised solution
					oProblem.initialiseSolution(SECOND_PARENT_INDEX);
					dCandidateCost = oProblem.applyHeuristic(iHeuristicId, iCurrentSolutionIndex, SECOND_PARENT_INDEX, iCandidateSolutionIndex);
				} else {
					// or with the best solution accepted so far
					dCandidateCost = oProblem.applyHeuristic(iHeuristicId, iCurrentSolutionIndex, BEST_ACCEPTED_INDEX, iCandidateSolutionIndex);
				}
			} else {
				dCandidateCost = oProblem.applyHeuristic(iHeuristicId, iCurrentSolutionIndex, iCandidateSolutionIndex);
			}

			//best solution
			if(dCandidateCost < dCurrentCost) {
				oProblem.copySolution(iCandidateSolutionIndex, BEST_ACCEPTED_INDEX);
			}

			// accept candidate solutions using the improving or equal move acceptance method
			if(dCandidateCost <= dCurrentCost) {

                // REWARD: If improvement or stay the same +1 limit:10
                heuristicScores[iHeuristicId] = Math.min(50, heuristicScores[iHeuristicId] + 5);

                // ACCEPT keep new solution
                dCurrentCost = dCandidateCost;

                iCurrentSolutionIndex = 1 - iCurrentSolutionIndex;
                iCandidateSolutionIndex = 1 - iCandidateSolutionIndex;
            } else {
                // PUNISHMENt IT got worse -1 score floored at 1
                heuristicScores[iHeuristicId] = Math.max(1, heuristicScores[iHeuristicId] - 1);

                // REJECT MOVE indices dont move so bad is gone by next loop
            }
		}


		OBRSolutionInterface oSolution = ((OBRDomain) oProblem).getBestSolution();
		SolutionPrinter oSolutionPrinter = new SolutionPrinter("sr-ie-hh-out.csv");
		oSolutionPrinter.printSolution( ((OBRDomain) oProblem).getLoadedInstance().getSolutionAsListOfLocations(oSolution));
	}

	@Override
	public String toString() {

		return "SR_IE_HH";
	}
}
