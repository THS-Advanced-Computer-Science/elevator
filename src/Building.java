import java.util.ArrayList;

/**
 * The building and the simulation clock (provided by the teacher -- do not
 * change).
 *
 * The building knows only about BUTTONS. Something outside presses them:
 * pressHallButton(floor, direction) -- someone on a floor presses up or down
 * pressCarButton(elevatorIndex, floor) -- someone inside an elevator presses a
 * floor
 * That "something" is chosen by MODE:
 * "SCRIPT" a short fixed list of button presses (text only, same output every
 * run)
 * "MOUSE" you click the buttons in the graphics window
 * "RANDOM" RiderScenario: riders appear anywhere, going anywhere
 * "OFFICE" RiderScenario: a workday -- morning arrivals, lunch, evening
 * departures
 *
 * Each tick: 1. the controller assigns elevators to lit hall buttons
 * 2. each elevator takes one step; if it opened its doors, that floor's
 * hall buttons go dark
 */
public class Building {
    // ---- Settings ----
    // public static final String MODE = "SCRIPT";
    public static final String MODE = "MOUSE";

    public static final int NUM_FLOORS = 10;
    public static final int NUM_ELEVATORS = 2;
    public static final int NUM_TICKS = 2000; // for RANDOM and OFFICE
    public static final boolean SHOW_GRAPHICS = false; // RANDOM/OFFICE: also animate (MOUSE always does)
    public static final int TICK_MS = 300; // milliseconds per tick when animating

    private Floor[] floors;
    private ArrayList<Elevator> elevators;
    private Controller controller;
    private int tick;

    public Building(int numFloors, int numElevators) {
        floors = new Floor[numFloors];
        for (int i = 0; i < numFloors; i++) {
            floors[i] = new Floor(i);
        }
        elevators = new ArrayList<Elevator>();
        for (int i = 0; i < numElevators; i++) {
            elevators.add(new Elevator(i + 1, 0)); // every elevator starts in the lobby
        }
        controller = new Controller();
        tick = 0;
    }

    public Floor[] getFloors() {
        return floors;
    }

    public ArrayList<Elevator> getElevators() {
        return elevators;
    }

    public int getNumFloors() {
        return floors.length;
    }

    public int getTick() {
        return tick;
    }

    /**
     * Someone on a floor presses up (Elevator.UP) or down (Elevator.DOWN).
     * Presses that make no sense (up on the top floor, a floor that doesn't exist)
     * are ignored.
     */
    public void pressHallButton(int floor, int direction) {
        if (floor < 0 || floor >= floors.length) {
            return;
        }
        if (direction == Elevator.UP && floor < floors.length - 1) {
            floors[floor].pressUp();
        } else if (direction == Elevator.DOWN && floor > 0) {
            floors[floor].pressDown();
        }
    }

    /**
     * Someone inside elevator number elevatorIndex (0, 1, ...) presses a floor
     * button.
     */
    public void pressCarButton(int elevatorIndex, int floor) {
        if (elevatorIndex < 0 || elevatorIndex >= elevators.size() || floor < 0 || floor >= floors.length) {
            return;
        }
        elevators.get(elevatorIndex).addStop(floor);
    }

    /** Run one tick. */
    public void step() {
        controller.assignCalls(floors, elevators);
        for (Elevator e : elevators) {
            String action = e.step();
            if (action.equals("OPEN")) {
                floors[e.getCurrentFloor()].clearButtons();
            }
        }
        tick++;
    }

    /**
     * One line describing the building, e.g.
     * Tick 14 | E1: 3 ^ OPEN stops[5, 7] | E2: 7 - WAIT stops[] | calls: 2^ 5v
     */
    public String toString() {
        String s = String.format("Tick %3d", tick);
        for (Elevator e : elevators) {
            String arrow = "-";
            if (e.getDirection() == Elevator.UP) {
                arrow = "^";
            } else if (e.getDirection() == Elevator.DOWN) {
                arrow = "v";
            }
            s += String.format(" | E%d: %2d %s %-5s stops%s",
                    e.getId(), e.getCurrentFloor(), arrow, e.getLastAction(), e.getStops());
        }
        s += " | calls:";
        for (Floor f : floors) {
            if (f.isUpLit()) {
                s += " " + f.getNumber() + "^";
            }
            if (f.isDownLit()) {
                s += " " + f.getNumber() + "v";
            }
        }
        return s;
    }

    // =====================================================================

    public static void main(String[] args) {
        Building b = new Building(NUM_FLOORS, NUM_ELEVATORS);
        if (MODE.equals("SCRIPT")) {
            runScript(b);
        } else if (MODE.equals("MOUSE")) {
            runMouse(b);
        } else {
            runScenario(b, new RiderScenario(MODE.toLowerCase()));
        }
    }

    /**
     * A fixed list of presses. The output is the same every run, so you can
     * compare it line by line with the teacher's key.
     * Presses listed for time t happen just before tick t runs, so their
     * effect first shows up on the line printed as "Tick t".
     */
    private static void runScript(Building b) {
        for (int t = 1; t <= 40; t++) {
            if (t == 1) {
                b.pressHallButton(6, Elevator.DOWN);
            } // someone on 6 wants to go down
            if (t == 3) {
                b.pressHallButton(3, Elevator.UP);
            } // someone on 3 wants to go up
            if (t == 5) {
                b.pressCarButton(0, 5);
            } // the rider who got on E1 at 3 presses 5
            if (t == 7) {
                b.pressCarButton(1, 8);
            } // someone steps into E2 in the lobby and presses 8
            if (t == 13) {
                b.pressHallButton(0, Elevator.UP);
            } // someone in the lobby wants to go up
            if (t == 14) {
                b.pressCarButton(0, 1);
            } // the rider who got on E1 at 6 presses 1
            b.step();
            System.out.println(b);
        }
    }

    /**
     * Click hall buttons and inside the shafts. Runs until you close the window.
     */
    private static void runMouse(Building b) {
        BuildingView view = new BuildingView(b);
        while (true) {
            b.step();
            view.draw();
            view.listen(TICK_MS); // watch for clicks until the next tick
        }
    }

    /** Riders come from a RiderScenario. Prints a report at the end. */
    private static void runScenario(Building b, RiderScenario scenario) {
        BuildingView view = null;
        if (SHOW_GRAPHICS) {
            view = new BuildingView(b);
        }
        for (int t = 0; t < NUM_TICKS; t++) {
            b.step();
            scenario.step(b);
            if (SHOW_GRAPHICS) {
                view.draw();
                view.listen(TICK_MS);
            }
        }
        scenario.printReport();
    }
}
