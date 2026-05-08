package com.aim.project.obr.solution;

import com.aim.project.obr.interfaces.OBRSolutionInterface;
import com.aim.project.obr.interfaces.SolutionRepresentationInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRSolution implements OBRSolutionInterface {

    //these hold our route and the calculated distance
    SolutionRepresentationInterface representation;
    int objectiveFunctionValue;

	public OBRSolution(SolutionRepresentationInterface oRepresentation, int iObjectiveFunctionValue) {

        // TODO
        if (oRepresentation != null) {
            this.representation = oRepresentation.clone();
        }
        this.objectiveFunctionValue = iObjectiveFunctionValue;
        //already deep because .clone used on int[]
	}

	@Override
	public int getObjectiveFunctionValue() {

        // TODO
        return this.objectiveFunctionValue;
	}

	@Override
	public void setObjectiveFunctionValue(int iObjectiveFunctionValue) {

        // TODO
        this.objectiveFunctionValue = iObjectiveFunctionValue;
	}

	@Override
	public SolutionRepresentationInterface getSolutionRepresentation() {

        // TODO
        return this.representation;
	}
	
	@Override
	public OBRSolutionInterface clone() {

        // TODO
        return new OBRSolution(this.representation, this.objectiveFunctionValue);
	}

	@Override
	public int getNumberOfLocations() {

        // TODO
        if (this.representation != null) {
            return this.representation.getTotalNumberOfLocations();
        }
        return 0;
	}
}
