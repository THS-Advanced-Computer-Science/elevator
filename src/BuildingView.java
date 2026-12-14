import java.util.ArrayList;

/**
 * Draws the building with Princeton's StdDraw library and turns mouse
 * clicks into button presses. StdDraw.java must be in the project folder.
 *
 * Suggested coordinates (set them up in the constructor):
 *   x: 0 on the left, increasing to the right
 *   y: floor k is the band from y = k to y = k + 1; one extra band on top for the title
 * Suggested columns:  floor number | call buttons | shaft 1 | shaft 2 | ...
 * (ClickTester uses the layout constants below. If you change them, change ClickTester too.)
 *
 * Read the building ONLY through its getters (getFloors, getElevators,
 * getNumFloors, getTick) and the getters on Floor and Elevator.
 * Press buttons ONLY through building.pressHallButton and building.pressCarButton.
 *
 * Team: Graphics
 * Do NOT change the headers of the constructor, draw, listen or handleClick.
 */
public class BuildingView
{
    public static final double BUTTON_X = 1.4;     // x of the call buttons
    public static final double BUTTON_R = 0.18;    // their radius
    public static final double SHAFT_LEFT = 2.2;   // x where the first shaft starts
    public static final double SHAFT_WIDTH = 1.5;

    private Building building;
    private boolean mouseWasDown;

    public BuildingView(Building building)
    {
        this.building = building;
        mouseWasDown = false;
        int numFloors = building.getNumFloors();
        int numShafts = building.getElevators().size();
        double width = SHAFT_LEFT + numShafts * SHAFT_WIDTH + 0.2;
        double height = numFloors + 1;
        StdDraw.setCanvasSize((int) (width * 60), (int) (height * 60));
        StdDraw.setXscale(0, width);
        StdDraw.setYscale(0, height);
        StdDraw.enableDoubleBuffering();
    }

    /**
     * Draw one complete frame: clear; for each floor its line, number and
     * call buttons (orange when lit; no up button on the top floor, no down
     * button in the lobby); for each elevator its shaft, its stops, and the
     * car (open and closed must look different); the tick number on top;
     * then StdDraw.show().
     */
    public void draw()
    {
        StdDraw.clear(StdDraw.WHITE);

        int numFloors = building.getNumFloors();
        Floor[] floors = building.getFloors();
        ArrayList<Elevator> elevators = building.getElevators();
        double right = SHAFT_LEFT + elevators.size() * SHAFT_WIDTH;

        for (int k = 0; k < numFloors; k++)
        {
            StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
            StdDraw.line(0, k, right, k);
            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.text(0.5, k + 0.5, "" + k);

            Floor floor = floors[k];
            if (k < numFloors - 1)
            {
                drawButton(k + 0.7, true, floor.isUpLit());
            }
            if (k > 0)
            {
                drawButton(k + 0.3, false, floor.isDownLit());
            }
        }
        StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
        StdDraw.line(0, numFloors, right, numFloors);

        for (int i = 0; i < elevators.size(); i++)
        {
            Elevator e = elevators.get(i);
            double cx = SHAFT_LEFT + i * SHAFT_WIDTH + SHAFT_WIDTH / 2;

            StdDraw.setPenColor(StdDraw.GRAY);
            StdDraw.rectangle(cx, numFloors / 2.0, SHAFT_WIDTH / 2 - 0.05, numFloors / 2.0);

            StdDraw.setPenColor(StdDraw.ORANGE);
            for (int k = 0; k < numFloors; k++)
            {
                if (e.hasStop(k))
                {
                    StdDraw.filledCircle(cx + SHAFT_WIDTH / 2 - 0.15, k + 0.5, 0.08);
                }
            }

            drawCar(cx, e.getCurrentFloor() + 0.5, e.areDoorsOpen());

            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.text(cx, numFloors + 0.2, "E" + e.getId());
        }

        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.text(right / 2, numFloors + 0.65, "Tick " + building.getTick());

        StdDraw.show();
    }

    /**
     * Turn a click at (x, y) into a button press:
     *   on an up/down call button  -> building.pressHallButton(floor, Elevator.UP or Elevator.DOWN)
     *   inside shaft i at floor k  -> building.pressCarButton(i, k)
     * Anywhere else: do nothing.  Hint: (int) y is the floor that was clicked.
     */
    public void handleClick(double x, double y)
    {
        int numFloors = building.getNumFloors();
        if (y < 0 || y >= numFloors)
        {
            return;
        }
        int k = (int) y;

        if (Math.abs(x - BUTTON_X) <= BUTTON_R)
        {
            if (y - k >= 0.5)
            {
                building.pressHallButton(k, Elevator.UP);
            }
            else
            {
                building.pressHallButton(k, Elevator.DOWN);
            }
        }
        else if (x >= SHAFT_LEFT)
        {
            int i = (int) ((x - SHAFT_LEFT) / SHAFT_WIDTH);
            if (i < building.getElevators().size())
            {
                building.pressCarButton(i, k);
            }
        }
    }

    /**
     * PROVIDED -- you don't need to change this.
     * Waits about ms milliseconds, checking the mouse every 10 ms, and calls
     * handleClick once for each new click.
     */
    public void listen(int ms)
    {
        for (int waited = 0; waited < ms; waited += 10)
        {
            boolean down = StdDraw.isMousePressed();
            if (down && !mouseWasDown)
            {
                handleClick(StdDraw.mouseX(), StdDraw.mouseY());
                draw();   // show the lit button right away
            }
            mouseWasDown = down;
            StdDraw.pause(10);
        }
    }

    private void drawButton(double y, boolean up, boolean lit)
    {
        if (lit)
        {
            StdDraw.setPenColor(StdDraw.ORANGE);
        }
        else
        {
            StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
        }
        StdDraw.filledCircle(BUTTON_X, y, BUTTON_R);
        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.circle(BUTTON_X, y, BUTTON_R);

        double s = 0.1;
        if (up)
        {
            double[] xs = {BUTTON_X - s, BUTTON_X + s, BUTTON_X};
            double[] ys = {y - 0.06, y - 0.06, y + 0.08};
            StdDraw.filledPolygon(xs, ys);
        }
        else
        {
            double[] xs = {BUTTON_X - s, BUTTON_X + s, BUTTON_X};
            double[] ys = {y + 0.06, y + 0.06, y - 0.08};
            StdDraw.filledPolygon(xs, ys);
        }
    }

    private void drawCar(double cx, double cy, boolean open)
    {
        double hw = SHAFT_WIDTH / 2 - 0.3;
        double hh = 0.4;
        StdDraw.setPenColor(StdDraw.DARK_GRAY);
        if (open)
        {
            StdDraw.rectangle(cx, cy, hw, hh);
            StdDraw.filledRectangle(cx - hw + 0.08, cy, 0.08, hh);
            StdDraw.filledRectangle(cx + hw - 0.08, cy, 0.08, hh);
        }
        else
        {
            StdDraw.filledRectangle(cx, cy, hw, hh);
            StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
            StdDraw.line(cx, cy - hh, cx, cy + hh);
        }
    }
}