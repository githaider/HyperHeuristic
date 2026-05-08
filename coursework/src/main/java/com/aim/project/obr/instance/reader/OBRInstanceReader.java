package com.aim.project.obr.instance.reader;

import java.nio.file.Path;
import java.util.Random;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;


import com.aim.project.obr.interfaces.OBRInstanceInterface;
import com.aim.project.obr.interfaces.OBRInstanceReaderInterface;
import com.aim.project.obr.instance.Location;
import com.aim.project.obr.instance.OpenTopBusRoutingInstance;

/**
 * @author Warren G Jackson
 * @since 1.0.0 (15/03/2026)
 */
public class OBRInstanceReader implements OBRInstanceReaderInterface {

	@Override
	public OBRInstanceInterface readOBRInstanceFile(Path oPath, Random oRandom) {

        // TODO
        String instanceName = "Unknown";

        Location busDepot = null;
        ArrayList<Location> pointsOfInterest = new ArrayList<>(); //list of all poi

        try (BufferedReader br = Files.newBufferedReader(oPath)) { //safe open close
            String line;
            boolean readingPoIs = false; //used to check when we are reading


            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue; // reading line by line

                //check instance name
                if (line.startsWith("NAME :")) { //reading obrinstance
                    instanceName = line.substring(line.indexOf(':') + 1).trim(); //saving name only
                }


                else if (line.equals("BUS_DEPOT_LOCATION")) { // bus depot
                    line = br.readLine().trim(); //co-ordinates
                    String[] coords = line.split("\\s+"); //splits string to array of words based on spaces
                    busDepot = new Location(Integer.parseInt(coords[0]), Integer.parseInt(coords[1])); //create integers
                }

                else if (line.equals("POINTS_OF_INTEREST")) {
                    readingPoIs = true; //flip state machine flag
                }

                else if (line.equals("EOF")) {
                    break; // stop reading entirely, last line
                }

                //same as before
                else if (readingPoIs) {
                    String[] coords = line.split("\\s+");
                    if (coords.length == 2) {
                        pointsOfInterest.add(new Location(Integer.parseInt(coords[0]), Integer.parseInt(coords[1])));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading the instance file: " + e.getMessage());
            return null; //error handler
        }

        //return the finla packaged instance
        Location[] poiArray = pointsOfInterest.toArray(new Location[0]);
        int totalLocations = poiArray.length + 1; //total loc = poiNO. + 1

        return new OpenTopBusRoutingInstance(totalLocations, poiArray, busDepot, oRandom);
    }
}
