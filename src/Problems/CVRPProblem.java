package Problems;
import Chromosomes.PermutationChromosome;
import Core.Problem;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;



public class CVRPProblem implements Problem<PermutationChromosome> {
    private static final int DEPOT = 0;   // node id of the depot in the instance file
    
    private int capacity;
    private int dimension;
    private String edgeType = "EUC_2D";
    private double[][] coords;             // coords[id] = {x, y}, ids 1..dimension
    private int[] demands;                 // demands[id]
    private double[][] distanceMatrix;     // rounded to the nearest integer, like TSPLIB
    private double overloadPenalty;
    private final Random rng;
    int maxVehicles = -1;
    private int firstId = -1; 

    public CVRPProblem(String filePath) {
        this(filePath, new Random());
    }

    public CVRPProblem(String filePath, Random rng) {
        this.rng = rng;
        parseInstance(filePath);
        buildDistanceMatrix();
    }

    private static int lastInt(String line) {
        String[] parts = line.split("[:\\s]+");
        return Integer.parseInt(parts[parts.length - 1]);
    }

    private void parseInstance(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            String section = "" ;
           
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.equals("EOF")) continue;
                if (line.startsWith("NODE_COORD_SECTION")) { section = "COORD"; continue; }
                if (line.startsWith("DEMAND_SECTION")) { section = "DEMAND"; continue; }
                if (line.startsWith("DEPOT_SECTION")) { section = "DEPOT"; continue; }
                if (section.equals("DEPOT")) continue;
                boolean data = Character.isDigit(line.charAt(0));
                if (data && (section.equals("COORD") || section.equals("DEMAND"))) {
                    if (coords == null)
                        throw new IllegalArgumentException("DIMENSION must come before the data sections");
                    String[] p = line.split("\\s+");
                    //int id = Integer.parseInt(p[0]);
                    int rawId = Integer.parseInt(p[0]);
                    if (section.equals("COORD")) {
                        if (firstId < 0) firstId = rawId;
                        coords[rawId - firstId] = new double[]{Double.parseDouble(p[1]), Double.parseDouble(p[2])};
                    } else {
                        if (firstId < 0)
                            throw new IllegalArgumentException("DEMAND_SECTION must come after NODE_COORD_SECTION");
                        demands[rawId - firstId] = Integer.parseInt(p[1]);
                    }
                } else if (line.startsWith("CAPACITY")) {
                    capacity = lastInt(line);
                } else if (line.startsWith("DIMENSION")) {
                    dimension = lastInt(line);
                    coords = new double[dimension ][];
                    demands = new int[dimension];
                } else if (line.startsWith("EDGE_WEIGHT_TYPE")) {
                    String[] p = line.split("[:\\s]+");
                    edgeType = p[p.length - 1];
                 } else if (line.startsWith("N_VEHICLES")) {
                        maxVehicles = lastInt(line);
                    }
                 else if (line.startsWith("COMMENT")) {
                        // Matcher m = VEHICLES.matcher(line);
                        // if (m.find()) maxVehicles = Integer.parseInt(m.group(1));
                    }
                }
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read instance file: " + filePath, e);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Malformed instance file " + filePath + ": " + e, e);
        }
 
        if (capacity <= 0) throw new IllegalArgumentException("Instance file " + filePath + " has no CAPACITY");
        if (dimension < 2) throw new IllegalArgumentException("Instance file " + filePath + " has no DIMENSION");
        if (!edgeType.equals("EUC_2D") && !edgeType.equals("MAN_2D"))
            throw new IllegalArgumentException("Unsupported EDGE_WEIGHT_TYPE: " + edgeType);
        for (int id = 0; id < dimension; id++){
            if (coords[id] == null){
                throw new IllegalArgumentException("Instance file " + filePath + " has no coordinates for node " + id);
            }
        }
    }


    private void buildDistanceMatrix() {
        distanceMatrix = new double[dimension][dimension];
        double maxDistance = 0;
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                double dx = Math.abs(coords[i][0] - coords[j][0]);
                double dy = Math.abs(coords[i][1] - coords[j][1]);
                double d = edgeType.equals("MAN_2D") ? dx + dy : Math.sqrt(dx * dx + dy * dy);
                distanceMatrix[i][j] = Math.round(d);
                maxDistance = Math.max(maxDistance, distanceMatrix[i][j]);
            }
        }
        overloadPenalty = 10 * Math.max(1, maxDistance);
    }

    @Override
    public PermutationChromosome createChromosome() {
        return PermutationChromosome.random(DEPOT+1, dimension - 1, rng);
    }

    public List<List<Integer>> decode(PermutationChromosome chromosome) {
        List<List<Integer>> routes = new ArrayList<>();
        List<Integer> current = new ArrayList<>();
        int load = 0;
        for (int customer : chromosome.getChromArray()) {
            boolean doesNotFit = load + demands[customer] > capacity;
            boolean mayOpenAnother = maxVehicles < 0 || routes.size() + 1 < maxVehicles;
            if (doesNotFit && !current.isEmpty() && mayOpenAnother) {
                routes.add(current);
                current = new ArrayList<>();
                load = 0;
            }
            current.add(customer);
            load += demands[customer];
        }
        if (!current.isEmpty()) routes.add(current);
        return routes;
    }

    private int routeLoad(List<Integer> route) {
        int load = 0;
        for (int customer : route) load += demands[customer];
        return load;
    }
 
    private int totalOverload(List<List<Integer>> routes) {
        int overload = 0;
        for (List<Integer> route : routes) overload += Math.max(0, routeLoad(route) - capacity);
        return overload;
    }
 
    private double routeDistance(List<Integer> route) {
        if (route.isEmpty()) return 0;
        double d = distanceMatrix[DEPOT][route.get(0)];
        for (int i = 0; i < route.size() - 1; i++) d += distanceMatrix[route.get(i)][route.get(i + 1)];
        return d + distanceMatrix[route.get(route.size() - 1)][DEPOT];
    }

    @Override
    public boolean isFeasible(PermutationChromosome chromosome) {
        List<List<Integer>> routes = decode(chromosome);
        if (maxVehicles >= 0 && routes.size() > maxVehicles) return false;
        int visited = 0;
        for (List<Integer> route : routes) visited += route.size();
        if (visited != dimension - 1) return false;       // every customer exactly once
        return totalOverload(routes) == 0;                // no vehicle over capacity
    }

    @Override
    public double evaluate(PermutationChromosome chromosome) {
         List<List<Integer>> routes = decode(chromosome);
        double distance = 0;
        for (List<Integer> route : routes) distance += routeDistance(route);
        return distance + overloadPenalty * totalOverload(routes);
    }

        
    public void printSolution(PermutationChromosome chromosome) {
        List<List<Integer>> routes = decode(chromosome);
        int count = Math.max(maxVehicles, routes.size());   // unused vehicles are shown as empty routes
        StringBuilder out = new StringBuilder();
        long totalDistance = 0, totalLoad = 0;
        for (int v = 0; v < count; v++) {
            List<Integer> route = v < routes.size() ? routes.get(v) : new ArrayList<Integer>();
            StringBuilder line = new StringBuilder(" 0 Load(0)");
            int load = 0;
            for (int customer : route) {
                line.append(" ->  ").append(customer).append(" Load(").append(load).append(")");
                load += demands[customer];
            }
            line.append(" ->  0 Load(").append(load).append(")");
            long distance = (long) routeDistance(route);
            out.append("Route for vehicle ").append(v).append(":\n").append(line).append("\n");
            out.append("Distance of the route: ").append(distance).append("m\n");
            out.append("Load of the route: ").append(load).append("\n\n");
            totalDistance += distance;
            totalLoad += load;
        }
        System.out.print("Objective: " + totalDistance + "\n" + out);
        System.out.println("Total Distance of all routes: " + totalDistance + "m");
        System.out.println("Total Load of all routes: " + totalLoad);
    }
 
    public int getMaxVehicles() { return maxVehicles; }
}