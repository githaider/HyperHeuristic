package com.aim.project.obr;

import com.aim.project.obr.instance.InitialisationMode;
import com.aim.project.obr.instance.Location;
import com.aim.project.obr.instance.reader.OBRInstanceReader;
import com.aim.project.obr.interfaces.*;
import com.aim.project.obr.heuristics.*;

import AbstractClasses.ProblemDomain;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */

public class OBRDomain extends ProblemDomain implements Visualisable, InLabPracticalExamInterface {

    //holds sol population
    private OBRSolutionInterface[] memory;

    //remember best
    private OBRSolutionInterface bestSolution;

    private OBRSolutionInterface initialSolution;

    //holds inst
    private OBRInstanceInterface instance;

    //for heuristics
    private HeuristicInterface[] heuristics;

    public OBRDomain(long lSeed) {

        super(lSeed);

        // Instantiate the heuristics
        this.heuristics = new HeuristicInterface[8];
        this.heuristics[0] = new AdjacentSwap(this.rng);
        this.heuristics[1] = new Reinsertion(this.rng);
        this.heuristics[2] = new NextDescent(this.rng);
        this.heuristics[3] = new DavissHillClimbing(this.rng);
        this.heuristics[4] = new PartiallyMappedCrossover(this.rng);
        this.heuristics[5] = new OrderCrossover(this.rng);
        this.heuristics[6] = new TwoOptSwap(this.rng);
        this.heuristics[7] = new TwoOptDescent(this.rng);
    }

    @Override
    public double applyHeuristic(int iHeuristicIndex, int iCurrentSolutionIndex, int iCandidateSolutionIndex) {
        //save current
        copySolution(iCurrentSolutionIndex, iCandidateSolutionIndex);

        //apply heuristic
        double newScore = this.heuristics[iHeuristicIndex].apply(
                this.memory[iCandidateSolutionIndex],
                this.depthOfSearch,       // Provided by the parent ProblemDomain
                this.intensityOfMutation  // Provided by the parent ProblemDomain
        );

        // compare
        updateBestSolution(iCandidateSolutionIndex);

        return newScore;
    }

    @Override
    public double applyHeuristic(int iHeuristicIndex, int iParent1Index, int iParent2Index, int iCandidateIndex) {
        //needs child to write in, if null give shell route
        if (this.memory[iCandidateIndex] == null) {
            initialiseSolution(iCandidateIndex);
        }

        //apply pmx
        double newScore = ((CrossoverHeuristicInterface) this.heuristics[iHeuristicIndex]).apply(
                this.memory[iParent1Index],
                this.memory[iParent2Index],
                this.memory[iCandidateIndex],
                this.depthOfSearch,
                this.intensityOfMutation
        );

        updateBestSolution(iCandidateIndex);

        return newScore;
    }

    @Override
    public String bestSolutionToString() {

        // TODO
        if (this.bestSolution == null) return null;

        return this.instance.getSolutionAsListOfLocations(this.bestSolution).stream()
                .map(loc -> "(" + loc.x() + "," + loc.y() + ")")
                .collect(java.util.stream.Collectors.joining(" - "));
    }

    @Override
    public boolean compareSolutions(int iSolutionIndexA, int iSolutionIndexB) {

        // TODO
        if (this.memory == null || this.memory[iSolutionIndexA] == null || this.memory[iSolutionIndexB] == null) {
            return false;
        }

        double scoreA = this.memory[iSolutionIndexA].getObjectiveFunctionValue();
        double scoreB = this.memory[iSolutionIndexB].getObjectiveFunctionValue();

        return scoreA == scoreB;
    }

    @Override
    public void copySolution(int iSolutionIndexFrom, int iSolutionIndexTo) {

        // TODO
        //  this should create a deep copy of the solution
        if (this.memory == null || this.memory[iSolutionIndexFrom] == null) {
            System.err.println("Cannot copy solution is null");
            return;
        }
        this.memory[iSolutionIndexTo] = this.memory[iSolutionIndexFrom].clone();
    }

    @Override
    public double getBestSolutionValue() {

        // TODO
        if (this.bestSolution == null) return -1.0;
        return this.bestSolution.getObjectiveFunctionValue();
    }

    @Override
    public double getFunctionValue(int iSolutionIndex) {

        // TODO
        if (this.memory == null || this.memory[iSolutionIndex] == null) return -1.0;
        return this.memory[iSolutionIndex].getObjectiveFunctionValue();
    }

    @Override
    public int[] getHeuristicsOfType(HeuristicType oHeuristicType) {
        if (oHeuristicType == HeuristicType.MUTATION) {
            return new int[]{0, 1, 6}; //adjacent reinsertion
        } else if (oHeuristicType == HeuristicType.LOCAL_SEARCH) {
            return new int[]{2, 3, 7}; //next descent, hill climbing
        } else if (oHeuristicType == HeuristicType.CROSSOVER) {
            return new int[]{4, 5}; // PMX
        }
        return new int[0];
    }

    @Override
    public int[] getHeuristicsThatUseDepthOfSearch() {
        return new int[]{2, 3, 7}; //local search
    }

    @Override
    public int[] getHeuristicsThatUseIntensityOfMutation() {
        return new int[]{0, 1, 6}; //mutation
    }

    @Override
    public int getNumberOfHeuristics() {

        // TODO
        //  Note needs hard coding due to the design of HyFlex.
        //  The ProblemDomain class calls this method upon initialisation.
        return 8;
    }

    @Override
    public int getNumberOfInstances() {

        return 7;
    }

    @Override
    public void initialiseSolution(int iSolutionIndex) {

        OBRSolutionInterface newSolution = this.instance.createSolution(InitialisationMode.RANDOM);
        this.memory[iSolutionIndex] = newSolution;

        //added to save very first solution
        if (this.initialSolution == null) {
            this.initialSolution = newSolution.clone();
        }
        updateBestSolution(iSolutionIndex);
    }

    @Override
    public void loadInstance(int iInstanceId) {

        // TODO
        //  I recommend using <code>public URL getResource(String name)</code> and tag the folder with the
        //  instance files as a resource to help with project portability.

        String[] instanceFiles = {
                "square.obr",                  // ID 0
                "libraries-15.obr",            // ID 1
                "carparks-40.obr",             // ID 2
                "tramstops-85.obr",            // ID 3
                "grid.obr",                    // ID 4
                "clustered-pois.obr",          // ID 5
                "chatgpt-instance-100-PoIs.obr" // ID 6
        };

        //error catch
        if (iInstanceId < 0 || iInstanceId >= instanceFiles.length) {
            System.err.println("Invalid instance ID");
            return;
        }

        try {
            java.net.URL resourceUrl = getClass().getResource("/instances/obr/" + instanceFiles[iInstanceId]);

            //error handling in case the file is missing or folder structure is wrong
            if (resourceUrl == null) {
                System.err.println("Error: Could not locate file");
                return;
            }

            //url ->path
            Path path = Paths.get(resourceUrl.toURI());

            //read file and build instance
            OBRInstanceReader reader = new OBRInstanceReader();
            this.instance = reader.readOBRInstanceFile(path, this.rng);

            //help with delta eval
            if (this.heuristics != null) {
                for (HeuristicInterface h : this.heuristics) {
                    h.setObjectiveFunction(this.instance.getOBRObjectiveFunction());
                }
            }


        } catch (java.net.URISyntaxException e) {
            System.err.println("Path syntax error for instance");
        }
    }

    @Override
    public void setMemorySize(int iNewMemorySize) {

        // TODO
        OBRSolutionInterface[] newMemory = new OBRSolutionInterface[iNewMemorySize];

        if (this.memory != null) {
            int copyLength = Math.min(this.memory.length, iNewMemorySize);
            System.arraycopy(this.memory, 0, newMemory, 0, copyLength);
        }

        this.memory = newMemory;
    }

    @Override
    public String solutionToString(int iSolutionIndex) {

        // TODO
        if (this.memory == null || this.memory[iSolutionIndex] == null) return null;

        return this.instance.getSolutionAsListOfLocations(this.memory[iSolutionIndex]).stream()
                .map(loc -> "(" + loc.x() + "," + loc.y() + ")")
                .collect(java.util.stream.Collectors.joining(" - "));
    }

    @Override
    public String toString() {

        return "Open-top Bus Routing";
    }

    private void updateBestSolution(int iSolutionIndex) {

        // TODO
        //  be careful that the reference is not saved otherwise we may modify it accidentally elsewhere in the code.

        OBRSolutionInterface candidate = this.memory[iSolutionIndex];

        if (this.bestSolution == null ||
                candidate.getObjectiveFunctionValue() < this.bestSolution.getObjectiveFunctionValue()) {

            // Deep copy using the clone method
            this.bestSolution = candidate.clone();
        }
    }

    @Override
    public OBRInstanceInterface getLoadedInstance() {

        // TODO
        return this.instance;
    }

    /**
     * @return The integer array representing the ordering of the best solution.
     */
    @Override
    public int[] getBestSolutionRepresentation() {

        // TODO
        if (this.bestSolution == null) return null;
        //I HATE UNWRAPPING
        return this.bestSolution.getSolutionRepresentation().getSolutionRepresentation();
    }

    @Override
    public Location[] getRouteOrderedByPoIs() {

        // TODO
        if (this.bestSolution == null || this.instance == null) return null;

        java.util.ArrayList<Location> journey = this.instance.getSolutionAsListOfLocations(this.bestSolution);

        return journey.toArray(new Location[0]);
    }

    public OBRSolutionInterface getBestSolution() {

        // TODO
        return this.bestSolution;
    }

    /**
     * Should print the best solution found in the form:
     * (d_x,d_y) - (l_x0,l_y0) - ... - (l_x{n-1},l_y{n-1}) - (d_x,d_y)
     * where:
     * `d` is the (bus) depot
     * `l_xi` is the x-coordinate of the location in the i^th index in the solution.
     * `l_yi` is the y-coordinate of the location in the i^th index in the solution.
     * <p>
     * For example:
     * (0,0) - (1,1) - (2,2) - (3,3) - (4,4) - (0,0)
     */
    @Override
    public void printBestSolutionFound() {

        // TODO
        System.out.println(bestSolutionToString());
    }

    /**
     * Prints the objective value of the best solution found.
     */
    @Override
    public void printObjectiveValueOfTheBestSolutionFound() {

        // TODO
        System.out.println(getBestSolutionValue());
    }

    /**
     * Should print the initial solution:
     * (d_x,d_y) - (l_x0,l_y0) - ... - (l_x{n-1},l_y{n-1}) - (d_x,d_y)
     * where:
     * `d` is the (bus) depot
     * `l_xi` is the x-coordinate of the location in the i^th index in the solution.
     * `l_yi` is the y-coordinate of the location in the i^th index in the solution.
     * <p>
     * For example:
     * (0,0) - (2,2) - (1,1) - (3,3) - (4,4) - (0,0)
     */
    @Override
    public void printInitialSolution() {

        if (this.initialSolution == null) {
            System.out.println("No initial solution has been generated yet.");
            return;
        }

        String output = this.instance.getSolutionAsListOfLocations(this.initialSolution).stream()
                .map(loc -> "(" + loc.x() + "," + loc.y() + ")")
                .collect(java.util.stream.Collectors.joining(" - "));

        System.out.println(output);
    }
}
