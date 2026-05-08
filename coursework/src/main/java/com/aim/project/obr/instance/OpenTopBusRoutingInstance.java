package com.aim.project.obr.instance;


import java.util.ArrayList;
import java.util.Random;

import com.aim.project.obr.OBRObjectiveFunction;
import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.interfaces.OBRInstanceInterface;
import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.solution.OBRSolution;
import com.aim.project.obr.solution.SolutionRepresentation;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OpenTopBusRoutingInstance implements OBRInstanceInterface {

    private final int m_iNumberOfLocations;
    private final Location[] m_aoLocations;
    private final Location m_oBusDepotLocation;
    private final Random m_oRandom;
    private final ObjectiveFunctionInterface m_oObjectiveFunction;

    public OpenTopBusRoutingInstance(int iNumberOfLocations, Location[] aoLocations, Location oBusDepotLocation, Random oRandom) {

        this.m_iNumberOfLocations = iNumberOfLocations;
        this.m_aoLocations = aoLocations;
        this.m_oBusDepotLocation = oBusDepotLocation;
        this.m_oRandom = oRandom;
        this.m_oObjectiveFunction = new OBRObjectiveFunction(this);
    }

	@Override
	public OBRSolution createSolution(InitialisationMode oMode) {

        // TODO
        if (oMode == InitialisationMode.RANDOM) {
            return createRandomSolution();
        } else if (oMode == InitialisationMode.CONSTRUCTIVE) {
            return createConstructiveSolution();
        }
        return null;
    }
    private OBRSolution createRandomSolution() {
        int numPoIs = m_aoLocations.length;
        int[] route = new int[numPoIs];

        // Fill the array sequentially (0, 1, 2, ..., N-1)
        for (int i = 0; i < numPoIs; i++) {
            route[i] = i;
        }

        // Fisher-Yates shuffle
        for (int i = route.length - 1; i > 0; i--) {
            int index = m_oRandom.nextInt(i + 1);
            // Swap
            int temp = route[index];
            route[index] = route[i];
            route[i] = temp;
        }

        // Package the shuffled array into our representation
        SolutionRepresentation representation = new SolutionRepresentation(route);

        // Calculate the distance of this new random route
        int objectiveValue = m_oObjectiveFunction.getObjectiveFunctionValue(representation);

        // Return the fully formed solution
        return new OBRSolution(representation, objectiveValue);
    }

    private OBRSolution createConstructiveSolution() {
        int numPoIs = m_aoLocations.length;
        int[] route = new int[numPoIs];

        //tracking stops visited to avoid repeats
        boolean[] visited = new boolean[numPoIs];

        //using -1 to indicate we are at bus depot
        int currentPoiID = -1;

        for (int i = 0; i < numPoIs; i++) {
            int bestDistance = Integer.MAX_VALUE;
            ArrayList<Integer> bestCandidates = new ArrayList<>();

            //checking distance to all loc
            for (int j = 0; j < numPoIs; j++) {
                if (visited[j] == false) {
                    int distance;

                    //iff loc = depot
                    if (currentPoiID == -1) {
                        distance = m_oObjectiveFunction.getDistanceBetweenBusDepotAndPoI(j);
                    } else {
                        //from stop
                        distance = m_oObjectiveFunction.getCost(currentPoiID, j);
                    }

                    //greed
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        bestCandidates.clear(); // Erase the old, further stops
                        bestCandidates.add(j);  // Add our new closest stop
                    }
                    // Did we find a stop that is exactly tied for the closest distance?
                    else if (distance == bestDistance) {
                        bestCandidates.add(j);
                    }
                }
            }
            int chosenNextPoi = bestCandidates.get(m_oRandom.nextInt(bestCandidates.size()));

            route[i] = chosenNextPoi;
            visited[chosenNextPoi] = true;
            currentPoiID = chosenNextPoi;
        }
        SolutionRepresentation representation = new SolutionRepresentation(route);
        int objectiveValue = m_oObjectiveFunction.getObjectiveFunctionValue(representation);
        return new OBRSolution(representation, objectiveValue);
    }

    @Override
	public ObjectiveFunctionInterface getOBRObjectiveFunction() {

        // TODO
        return this.m_oObjectiveFunction;
	}

	@Override
	public int getNumberOfLocations() {

        // TODO
        return this.m_iNumberOfLocations;
	}

	@Override
	public Location getLocationForPoI(int iPointOfInterestId) {

        // TODO
        return this.m_aoLocations[iPointOfInterestId];
	}

	@Override
	public Location getLocationOfBusDepot() {

        // TODO
        return this.m_oBusDepotLocation;
	}

	@Override
	public ArrayList<Location> getSolutionAsListOfLocations(OBRSolutionInterface oSolution) {

        // TODO
        ArrayList<Location> journey = new ArrayList<>();
        int[] route = oSolution.getSolutionRepresentation().getSolutionRepresentation();

        journey.add(this.m_oBusDepotLocation);
        if (route != null) {
            for (int i = 0; i < route.length; i++) {
                int poiId = route[i];
                journey.add(this.m_aoLocations[poiId]);
            }
        }
        journey.add(this.m_oBusDepotLocation);
        return journey;
    }
}
