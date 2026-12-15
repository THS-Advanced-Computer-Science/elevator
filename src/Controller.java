import java.util.ArrayList;

/**
 * The "brain" of the building. Every tick, the controller looks for lit
 * call buttons that no elevator is coming to yet, and sends an elevator
 * (by calling addStop on it).
 *
 * Team: Controller
 * Do NOT change the header of assignCalls -- Building calls it every tick.
 * You may (and should) add private helper methods.
 *
 * Stage 3 rule (STAGE = 3):
 *   1. For each waiting call, send the elevator with the lowest cost, where
 *        cost = ticks until that elevator would open its doors at the floor
 *             + DELAY_WEIGHT * extra ticks it would add to the stops it already has.
 *      Both numbers come from playing the elevator's own rules forward on a copy,
 *      so the estimate accounts for its other stops and its direction.
 *   2. When nobody is waiting and every elevator is idle, spread them out so the next
 *      call is close to one of them. The waiting floors minimize the distance to the
 *      next call, weighted by how often each floor has called so far.
 */
public class Controller
{
    private static final int STAGE = 3;

    private static final double DELAY_WEIGHT = 0.5;

    private static final boolean PARK_IDLE_ELEVATORS = true;

    private static final int PARK_AFTER = 20;

    private int[] callCount;
    private boolean[] wasLit;
    private int[] idleTicks;

    public Controller()
    {
    }

    public void assignCalls(Floor[] floors, ArrayList<Elevator> elevators)
    {
        if (callCount == null)
        {
            callCount = new int[floors.length];
            wasLit = new boolean[floors.length];
            idleTicks = new int[elevators.size()];
        }
        countNewCalls(floors);
        countIdleTicks(elevators);

        for (Floor floor : floors)
        {
            int f = floor.getNumber();
            if (floor.hasCall() && !someoneStopsAt(f, elevators))
            {
                Elevator chosen;
                if (STAGE == 1)
                {
                    chosen = elevators.get(0);
                }
                else if (STAGE == 2)
                {
                    chosen = closest(f, elevators);
                }
                else
                {
                    chosen = cheapest(f, elevators, floors.length);
                }
                chosen.addStop(f);
            }
        }

        if (STAGE == 3 && PARK_IDLE_ELEVATORS)
        {
            parkIdleElevators(floors, elevators);
        }
    }

    private boolean someoneStopsAt(int f, ArrayList<Elevator> elevators)
    {
        for (Elevator e : elevators)
        {
            if (e.hasStop(f))
            {
                return true;
            }
        }
        return false;
    }

    private Elevator closest(int f, ArrayList<Elevator> elevators)
    {
        Elevator best = elevators.get(0);
        for (Elevator e : elevators)
        {
            if (Math.abs(e.getCurrentFloor() - f) < Math.abs(best.getCurrentFloor() - f))
            {
                best = e;
            }
        }
        return best;
    }

    private Elevator cheapest(int f, ArrayList<Elevator> elevators, int numFloors)
    {
        Elevator best = null;
        double bestCost = Double.MAX_VALUE;
        for (Elevator e : elevators)
        {
            int[] before = openTimes(new CarCopy(e), numFloors);
            CarCopy withStop = new CarCopy(e);
            withStop.stops.add(f);
            int[] after = openTimes(withStop, numFloors);

            int arrival = after[f];
            int delay = 0;
            for (int s = 0; s < numFloors; s++)
            {
                if (s != f && before[s] > 0 && after[s] > before[s])
                {
                    delay += after[s] - before[s];
                }
            }
            double cost = arrival + DELAY_WEIGHT * delay;
            if (cost < bestCost)
            {
                bestCost = cost;
                best = e;
            }
        }
        return best;
    }

    private int[] openTimes(CarCopy car, int numFloors)
    {
        int[] when = new int[numFloors];
        int limit = 10 * numFloors + 20;
        for (int t = 1; t <= limit && (!car.stops.isEmpty() || car.doorsOpen); t++)
        {
            String action = car.step();
            if (action.equals("OPEN") && when[car.floor] == 0)
            {
                when[car.floor] = t;
            }
        }
        return when;
    }

    private void countNewCalls(Floor[] floors)
    {
        for (Floor floor : floors)
        {
            int f = floor.getNumber();
            if (floor.hasCall() && !wasLit[f])
            {
                callCount[f]++;
            }
            wasLit[f] = floor.hasCall();
        }
    }

    private void countIdleTicks(ArrayList<Elevator> elevators)
    {
        for (int i = 0; i < elevators.size(); i++)
        {
            if (elevators.get(i).isIdle())
            {
                idleTicks[i]++;
            }
            else
            {
                idleTicks[i] = 0;
            }
        }
    }

    private void parkIdleElevators(Floor[] floors, ArrayList<Elevator> elevators)
    {
        for (Floor floor : floors)
        {
            if (floor.hasCall())
            {
                return;
            }
        }

        for (int i = 0; i < elevators.size(); i++)
        {
            if (!elevators.get(i).isIdle() || idleTicks[i] < PARK_AFTER)
            {
                return;
            }
        }
        ArrayList<Elevator> idle = new ArrayList<Elevator>(elevators);

        for (int i = 1; i < idle.size(); i++)
        {
            Elevator e = idle.get(i);
            int j = i - 1;
            while (j >= 0 && idle.get(j).getCurrentFloor() > e.getCurrentFloor())
            {
                idle.set(j + 1, idle.get(j));
                j--;
            }
            idle.set(j + 1, e);
        }

        int[] targets = bestWaitingFloors(idle.size(), floors.length);
        for (int i = 0; i < idle.size(); i++)
        {
            if (idle.get(i).getCurrentFloor() != targets[i])
            {
                idle.get(i).addStop(targets[i]);
            }
        }
    }

    private int[] bestWaitingFloors(int k, int numFloors)
    {
        k = Math.min(k, numFloors);
        int[] weight = new int[numFloors];
        for (int f = 0; f < numFloors; f++)
        {
            weight[f] = callCount[f] + 1;
        }

        long[][] blockCost = new long[numFloors][numFloors];
        int[][] blockFloor = new int[numFloors][numFloors];
        for (int i = 0; i < numFloors; i++)
        {
            for (int j = i; j < numFloors; j++)
            {
                blockCost[i][j] = Long.MAX_VALUE;
                for (int m = i; m <= j; m++)
                {
                    long cost = 0;
                    for (int f = i; f <= j; f++)
                    {
                        cost += (long) weight[f] * Math.abs(f - m);
                    }
                    if (cost < blockCost[i][j])
                    {
                        blockCost[i][j] = cost;
                        blockFloor[i][j] = m;
                    }
                }
            }
        }

        long[][] best = new long[k + 1][numFloors];
        int[][] start = new int[k + 1][numFloors];
        for (int j = 0; j < numFloors; j++)
        {
            best[1][j] = blockCost[0][j];
            start[1][j] = 0;
        }
        for (int c = 2; c <= k; c++)
        {
            for (int j = 0; j < numFloors; j++)
            {
                best[c][j] = Long.MAX_VALUE;
                for (int i = c - 1; i <= j; i++)
                {
                    long cost = best[c - 1][i - 1] + blockCost[i][j];
                    if (cost < best[c][j])
                    {
                        best[c][j] = cost;
                        start[c][j] = i;
                    }
                }
            }
        }

        int[] targets = new int[k];
        int j = numFloors - 1;
        for (int c = k; c >= 1; c--)
        {
            int i = start[c][j];
            targets[c - 1] = blockFloor[i][j];
            j = i - 1;
        }
        return targets;
    }

    private static class CarCopy
    {
        int floor;
        int direction;
        boolean doorsOpen;
        int doorTimer;
        ArrayList<Integer> stops;

        CarCopy(Elevator e)
        {
            floor = e.getCurrentFloor();
            direction = e.getDirection();
            doorsOpen = e.areDoorsOpen();
            if (doorsOpen && e.getLastAction().equals("OPEN"))
            {
                doorTimer = Elevator.DOOR_WAIT_TICKS;
            }
            else
            {
                doorTimer = 0;
            }
            stops = e.getStops();
        }

        String step()
        {
            if (doorsOpen)
            {
                if (doorTimer > 0)
                {
                    doorTimer--;
                    return "WAIT";
                }
                doorsOpen = false;
                return "CLOSE";
            }
            if (stops.contains(floor))
            {
                stops.remove(Integer.valueOf(floor));
                doorsOpen = true;
                doorTimer = Elevator.DOOR_WAIT_TICKS;
                return "OPEN";
            }
            if (stops.isEmpty())
            {
                direction = Elevator.IDLE;
                return "WAIT";
            }
            boolean above = false;
            boolean below = false;
            for (int s : stops)
            {
                if (s > floor) above = true;
                if (s < floor) below = true;
            }
            if (direction == Elevator.UP && !above)
            {
                direction = Elevator.DOWN;
            }
            else if (direction == Elevator.DOWN && !below)
            {
                direction = Elevator.UP;
            }
            else if (direction == Elevator.IDLE)
            {
                if (above) direction = Elevator.UP;
                else direction = Elevator.DOWN;
            }
            floor += direction;
            if (direction == Elevator.UP) return "UP";
            return "DOWN";
        }
    }
}