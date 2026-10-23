import Chromosomes.PermutationChromosome;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class CVRPProblem implements Problem<PermutationChromosome> {
    private int capacity;
    private int dimension;
    private double[] depotCoord;
    private Map<Integer, double[]> customerCoords;
    private Map<Integer, Integer> customerDemands;
    private double[][] distanceMatrix;
    private Random rng;

    public CVRPProblem(String filePath) {
        this.customerCoords = new HashMap<>();
        this.customerDemands = new HashMap<>();
        this.rng = new Random();
        parseInstance(filePath);
        buildDistanceMatrix();
    }

    private void parseInstance(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean readingCoords = false;
            boolean readingDemands = false;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.equals("EOF")) continue;

                if (line.startsWith("CAPACITY")) {
                    String[] parts = line.split("[:\\s]+");
                    this.capacity = Integer.parseInt(parts[parts.length - 1]);
                } else if (line.startsWith("DIMENSION")) {
                    String[] parts = line.split("[:\\s]+");
                    this.dimension = Integer.parseInt(parts[parts.length - 1]);
                } else if (line.startsWith("NODE_COORD_SECTION")) {
                    readingCoords = true;
                    readingDemands = false;
                    continue;
                } else if (line.startsWith("DEMAND_SECTION")) {
                    readingCoords = false;
                    readingDemands = true;
                    continue;
                } else if (line.startsWith("DEPOT_SECTION")) {
                    readingCoords = false;
                    readingDemands = false;
                    continue;
                }

                if (readingCoords) {
                    String[] parts = line.split("\\s+");
                    int id = Integer.parseInt(parts[0]);
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);
                    if (id == 1) {
                        this.depotCoord = new double[]{x, y};
                    } else {
                        this.customerCoords.put(id, new double[]{x, y});
                    }
                } else if (readingDemands) {
                    String[] parts = line.split("\\s+");
                    int id = Integer.parseInt(parts[0]);
                    int demand = Integer.parseInt(parts[1]);
                    if (id != 1) {
                        this.customerDemands.put(id, demand);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void buildDistanceMatrix() {
        int maxId = dimension;
        distanceMatrix = new double[maxId + 1][maxId + 1];

        Map<Integer, double[]> allNodes = new HashMap<>();
        allNodes.put(1, depotCoord);
        allNodes.putAll(customerCoords);

        for (int i : allNodes.keySet()) {
            for (int j : allNodes.keySet()) {
                double[] p1 = allNodes.get(i);
                double[] p2 = allNodes.get(j);
                distanceMatrix[i][j] = Math.sqrt(Math.pow(p1[0] - p2[0], 2) + Math.pow(p1[1] - p2[1], 2));
            }
        }
    }

    @Override
    public PermutationChromosome createChromosome() {
        return PermutationChromosome.random(2, dimension, rng);
    }

    public List<List<Integer>> decode(PermutationChromosome chromosome) {
        List<List<Integer>> routes = new ArrayList<>();
        List<Integer> currentRoute = new ArrayList<>();
        int currentLoad = 0;

        List<Integer> genes = chromosome.getChromArray();
        for (int customerId : genes) {
            int demand = customerDemands.get(customerId);
            if (currentLoad + demand <= capacity) {
                currentRoute.add(customerId);
                currentLoad += demand;
            } else {
                if (!currentRoute.isEmpty()) {
                    routes.add(currentRoute);
                }
                currentRoute = new ArrayList<>();
                currentRoute.add(customerId);
                currentLoad = demand;
            }
        }
        if (!currentRoute.isEmpty()) {
            routes.add(currentRoute);
        }
        return routes;
    }

    @Override
    public boolean isFeasible(PermutationChromosome chromosome) {
        List<List<Integer>> routes = decode(chromosome);
        int maxVehicles = 5; // كحد أقصى لعدد العربيات في الملف A-n32-k5

        if (routes.size() > maxVehicles) {
            return false;
        }

        Set<Integer> visitedCustomers = new HashSet<>();
        for (List<Integer> route : routes) {
            int routeDemand = 0;
            for (int customerId : route) {
                if (!customerDemands.containsKey(customerId) || !visitedCustomers.add(customerId)) {
                    return false;
                }
                routeDemand += customerDemands.get(customerId);
            }
            if (routeDemand > capacity) {
                return false;
            }
        }
        return visitedCustomers.size() == customerDemands.size();
    }

    @Override
    public double evaluate(PermutationChromosome chromosome) {
        List<List<Integer>> routes = decode(chromosome);
        double totalDistance = 0.0;

        for (List<Integer> route : routes) {
            if (route.isEmpty()) continue;
            totalDistance += distanceMatrix[1][route.get(0)];
            for (int i = 0; i < route.size() - 1; i++) {
                totalDistance += distanceMatrix[route.get(i)][route.get(i + 1)];
            }
            totalDistance += distanceMatrix[route.get(route.size() - 1)][1];
        }
        return totalDistance;
    }

    public void printSolution(PermutationChromosome chromosome) {
        List<List<Integer>> routes = decode(chromosome);
        double totalCost = evaluate(chromosome);

        System.out.println("\n========================================");
        System.out.println("CVRP Solution Details:");
        System.out.println("========================================");
        for (int i = 0; i < routes.size(); i++) {
            List<Integer> route = routes.get(i);
            int routeDemand = route.stream().mapToInt(customerDemands::get).sum();
            System.out.println("Route #" + (i + 1) + ": Depot -> " + String.join(" -> ", route.stream().map(String::valueOf).toArray(String[]::new)) + " -> Depot | Load: " + routeDemand + "/" + capacity);
        }
        System.out.println("----------------------------------------");
        System.out.println("Total Distance (Cost): " + String.format("%.2f", totalCost));
        System.out.println("========================================");
    }
}