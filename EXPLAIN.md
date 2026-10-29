NAME : CVRP-multi-vehicle     ignored, just a label
TYPE : CVRP                   ignored
DIMENSION : 17                number of nodes INCLUDING the depot (1 depot + 16 customers)
EDGE_WEIGHT_TYPE : EUC_2D     how distances are computed: EUC_2D (straight line) or MAN_2D (|dx|+|dy|)
CAPACITY : 15                 maximum load of one vehicle
N_VEHICLES : 4                number of vehicles 
NODE_COORD_SECTION            the lines below are: id x y
0 0 0                         the FIRST node is the depot
1 -2 4                        customer 1 at (-2, 4)
...
DEMAND_SECTION                the lines below are: id demand
0 0                           the depot has demand 0
1 1                           customer 1 needs 1 unit
...
DEPOT_SECTION                 ignored by the code
0
-1
EOF                           end marker, ignored