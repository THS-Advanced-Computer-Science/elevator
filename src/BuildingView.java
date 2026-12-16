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
    public static final double PANEL_WIDTH = 1.0;
    public static final double SHAFT_WIDTH = 1.5;
    public static final double BOX_WIDTH = 1.2;
    public static final double NUMBER_R = 0.3;
    public static final double BUTTON_R = 0.18;    // their radius

    public static final double LEFT_PANEL_X = PANEL_WIDTH / 2;
    public static final double LEFT_SHAFT_X = PANEL_WIDTH + SHAFT_WIDTH / 2;
    public static final double BUTTON_X = PANEL_WIDTH + SHAFT_WIDTH + BOX_WIDTH / 2;     // x of the call buttons
    public static final double RIGHT_SHAFT_X = PANEL_WIDTH + SHAFT_WIDTH + BOX_WIDTH + SHAFT_WIDTH / 2;
    public static final double RIGHT_PANEL_X = PANEL_WIDTH + 2 * SHAFT_WIDTH + BOX_WIDTH + PANEL_WIDTH / 2;
    public static final double WIDTH = 2 * PANEL_WIDTH + 2 * SHAFT_WIDTH + BOX_WIDTH;

    private Building building;
    private boolean mouseWasDown;

    public BuildingView(Building building)
    {
        this.building = building;
        mouseWasDown = false;
        int numFloors = building.getNumFloors();
        StdDraw.setCanvasSize((int) (WIDTH * 60), (numFloors + 1) * 60);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, numFloors + 1);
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

        for (int k = 0; k <= numFloors; k++)
        {
            StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
            StdDraw.line(0, k, WIDTH, k);
        }

        for (int k = 0; k < numFloors; k++)
        {
            if (k < numFloors - 1)
            {
                drawCallButton(k + 0.7, true, floors[k].isUpLit());
            }
            if (k > 0)
            {
                drawCallButton(k + 0.3, false, floors[k].isDownLit());
            }
        }

        for (int i = 0; i < elevators.size() && i < 2; i++)
        {
            Elevator e = elevators.get(i);
            double shaftX = shaftX(i);
            double panelX = panelX(i);

            StdDraw.setPenColor(StdDraw.GRAY);
            StdDraw.rectangle(shaftX, numFloors / 2.0, SHAFT_WIDTH / 2 - 0.05, numFloors / 2.0);

            for (int k = 0; k < numFloors; k++)
            {
                drawNumberButton(panelX, k, e.hasStop(k));
            }

            drawCar(shaftX, e.getCurrentFloor() + 0.5, e.areDoorsOpen());

            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.text((shaftX + panelX) / 2, numFloors + 0.5, "E" + e.getId());
        }

        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.text(BUTTON_X, numFloors + 0.5, "Tick " + building.getTick());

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

        if (isInside(x, y, BUTTON_X, k + 0.7, BUTTON_R))
        {
            building.pressHallButton(k, Elevator.UP);
        }
        else if (isInside(x, y, BUTTON_X, k + 0.3, BUTTON_R))
        {
            building.pressHallButton(k, Elevator.DOWN);
        }
        else
        {
            for (int i = 0; i < building.getElevators().size() && i < 2; i++)
            {
                if (isInside(x, y, panelX(i), k + 0.5, NUMBER_R))
                {
                    building.pressCarButton(i, k);
                }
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

    private double shaftX(int i)
    {
        if (i == 0)
        {
            return LEFT_SHAFT_X;
        }
        return RIGHT_SHAFT_X;
    }

    private double panelX(int i)
    {
        if (i == 0)
        {
            return LEFT_PANEL_X;
        }
        return RIGHT_PANEL_X;
    }

    private boolean isInside(double x, double y, double cx, double cy, double r)
    {
        double dx = x - cx;
        double dy = y - cy;
        return Math.sqrt(dx * dx + dy * dy) <= r;
    }

    private void drawNumberButton(double cx, int floor, boolean lit)
    {
        if (lit)
        {
            StdDraw.setPenColor(StdDraw.ORANGE);
        }
        else
        {
            StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
        }
        StdDraw.filledCircle(cx, floor + 0.5, NUMBER_R);
        StdDraw.setPenColor(StdDraw.BLACK);
        StdDraw.circle(cx, floor + 0.5, NUMBER_R);
        StdDraw.text(cx, floor + 0.5, "" + floor);
    }

    private void drawCallButton(double y, boolean up, boolean lit)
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