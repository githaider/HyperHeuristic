package com.aim.project.obr;

import com.aim.project.obr.interfaces.ObjectiveFunctionInterface;
import com.aim.project.obr.interfaces.OBRInstanceInterface;
import com.aim.project.obr.interfaces.SolutionRepresentationInterface;
import com.aim.project.obr.instance.Location;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRObjectiveFunction implements ObjectiveFunctionInterface {

    private final OBRInstanceInterface m_oInstance;

	public OBRObjectiveFunction(OBRInstanceInterface oInstance) {

        this.m_oInstance = oInstance;
	}

	@Override
	public int getObjectiveFunctionValue(SolutionRepresentationInterface oSolution) {

        // TODO
        int[] route = oSolution.getSolutionRepresentation();
        int numLocations = oSolution.getTotalNumberOfLocations();

        if (route == null || numLocations == 0) return 0;

        int totalDistance = 0;

        //distance from the Bus Depot to the first Point of Interest
        totalDistance += getDistanceBetweenBusDepotAndPoI(route[0]);

        //distance between all next consecutive Points of Interest
        for (int i = 0; i < numLocations - 1; i++) {
            totalDistance += getCost(route[i], route[i + 1]);
        }

        //distance from the finalPoint of Interest back to the Bus Depot
        totalDistance += getDistanceBetweenBusDepotAndPoI(route[numLocations - 1]);

        return totalDistance;
	}

	@Override
	public int getCost(int iLocationA, int iLocationB) {

        // TODO
        Location locA = m_oInstance.getLocationForPoI(iLocationA);
        Location locB = m_oInstance.getLocationForPoI(iLocationB);

        return calculateCeilDistance(locA.x(), locA.y(), locB.x(), locB.y());
    }


	@Override
	public int getDistanceBetweenBusDepotAndPoI(int iLocation) {

        // TODO
        Location depot = m_oInstance.getLocationOfBusDepot();
        Location poi = m_oInstance.getLocationForPoI(iLocation);

        return calculateCeilDistance(depot.x(), depot.y(), poi.x(), poi.y());
    }

    private int calculateCeilDistance(double x1, double y1, double x2, double y2) {
        double distance = Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
        return (int) Math.ceil(distance);
    }
}
