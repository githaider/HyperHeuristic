package com.aim.project.obr.heuristics;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import com.aim.project.obr.interfaces.CrossoverHeuristicInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.solution.OBRSolution;

/**
 * This crossover type heuristic should take two parent solutions and create a single child
 * (chosen randomly) according to the explanation of OX from the lectures (see lecture 6).
 * When selecting the two cut points, you should ensure that it is not possible that all
 * sightseeing locations are within the segment to be copied. There is no requirement to
 * use either of the intensity of mutation or depth of search settings for this
 * implementation.
 *
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OrderCrossover implements CrossoverHeuristicInterface {

    private final Random m_oRandom;

    private ObjectiveFunctionInterface m_oObjectiveFunction;

    public OrderCrossover(Random oRandom) {

        this.m_oRandom = oRandom;
    }

    @Override
    public int apply(OBRSolutionInterface oSolution, double dDepthOfSearch, double dIntensityOfMutation) {

        //
        return m_oObjectiveFunction.getObjectiveFunctionValue(oSolution.getSolutionRepresentation());
    }

    @Override
    public int apply(OBRSolutionInterface oParent1, OBRSolutionInterface oParent2,
                     OBRSolutionInterface oChild, double dDepthOfSearch, double dIntensityOfMutation) {

        int[] parent1Route = oParent1.getSolutionRepresentation().getSolutionRepresentation();
        int[] parent2Route = oParent2.getSolutionRepresentation().getSolutionRepresentation();
        int numStops = parent1Route.length;

        //choose a single child randomly need a main parent and doner
        int[] donor = m_oRandom.nextBoolean() ? parent1Route : parent2Route;
        int[] filler = (donor == parent1Route) ? parent2Route : parent1Route;

        //select two distinct cut points.
        int cut1 = m_oRandom.nextInt(numStops);
        int cut2 = m_oRandom.nextInt(numStops);

        //ensures safety for cuts cannot equal each other or be the whole array
        while (cut1 == cut2 || Math.abs(cut1 - cut2) == numStops - 1) {
            cut2 = m_oRandom.nextInt(numStops);
        }

        //cut1 > cut2 works normally
        if (cut1 > cut2) {
            int temp = cut1;
            cut1 = cut2;
            cut2 = temp;
        }

        int[] childRoute = new int[numStops];
        Set<Integer> copiedStops = new HashSet<>();

        //copy from doner parent to child
        for (int i = cut1; i <= cut2; i++) {
            childRoute[i] = donor[i];
            copiedStops.add(donor[i]);
        }

        //fill slots from remaining parent
        //start filling after cut2
        int fillIndex = (cut2 + 1) % numStops;
        int fillerIndex = (cut2 + 1) % numStops;

        //loop until we reach cut1 start
        while (fillIndex != cut1) {
            int candidateStop = filler[fillerIndex];

            //only insert the stop if we haven't already copied it from the donor
            if (!copiedStops.contains(candidateStop)) {
                childRoute[fillIndex] = candidateStop;
                fillIndex = (fillIndex + 1) % numStops; // move to the next empty child slot
            }

            // Always move to the next filler slot to check the next candidate
            fillerIndex = (fillerIndex + 1) % numStops;
        }

        // 5. Update the child solution with our newly minted route
        oChild.getSolutionRepresentation().setSolutionRepresentation(childRoute);

        // 6. Return the new objective value
        return m_oObjectiveFunction.getObjectiveFunctionValue(oChild.getSolutionRepresentation());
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

    @Override
    public void setObjectiveFunction(ObjectiveFunctionInterface oObjectiveFunction) {
        this.m_oObjectiveFunction = oObjectiveFunction;
    }
}