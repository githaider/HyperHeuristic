package com.aim.project.obr.solution;

import com.aim.project.obr.interfaces.SolutionRepresentationInterface;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class SolutionRepresentation implements SolutionRepresentationInterface {

    int[] representation;

	public SolutionRepresentation(int[] aiRepresentation) {

        // TODO
        if (aiRepresentation != null) {
            this.representation = aiRepresentation.clone();
        }

	}

	@Override
	public int[] getSolutionRepresentation() {

        // TODO
        return this.representation;
	}

	@Override
	public void setSolutionRepresentation(int[] aiSolutionRepresentation) {

        // TODO
        if  (aiSolutionRepresentation != null) {
            this.representation = aiSolutionRepresentation.clone();
        }
	}

	@Override
	public int getTotalNumberOfLocations() {

        // TODO
        return this.representation != null ? this.representation.length : 0;
	}

	@Override
	public SolutionRepresentationInterface clone() {

        // TODO
        return new SolutionRepresentation(this.representation);
	}
}
