/**
 * Graphics student, first assignment: practice StdDraw here BEFORE the rest
 * of the team's code works. Draw a building from made-up numbers, and learn
 * how the mouse works. (Needs StdDraw.java in this folder.)
 */
public class DrawingSandbox
{
    public static void main(String[] args)
    {
        int numFloors = 10;
        StdDraw.setCanvasSize(300, 660);
        StdDraw.setXscale(0, 5);
        StdDraw.setYscale(0, numFloors + 1);
        StdDraw.enableDoubleBuffering();

        boolean wasDown = false;
        boolean upLit = false;
        while (true)
        {
            StdDraw.clear(StdDraw.WHITE);

            // floor lines and numbers
            for (int k = 0; k < numFloors; k++)
            {
                StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
                StdDraw.line(0, k, 5, k);
                StdDraw.setPenColor(StdDraw.BLACK);
                StdDraw.text(0.5, k + 0.5, "" + k);
            }

            // a pretend elevator on floor 4 with its doors closed
            StdDraw.setPenColor(StdDraw.DARK_GRAY);
            StdDraw.filledRectangle(3.5, 4.5, 0.45, 0.4);   // center x, center y, half-width, half-height

            StdDraw.setPenColor(StdDraw.DARK_GRAY);
            StdDraw.rectangle(3.5, 2.5, 0.45, 0.4);
            StdDraw.filledRectangle(3.13, 2.5, 0.08, 0.4);
            StdDraw.filledRectangle(3.87, 2.5, 0.08, 0.4);

            if (upLit)
            {
                StdDraw.setPenColor(StdDraw.ORANGE);
            }
            else
            {
                StdDraw.setPenColor(StdDraw.LIGHT_GRAY);
            }
            StdDraw.filledCircle(1.4, 7.7, 0.18);
            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.circle(1.4, 7.7, 0.18);
            double[] ax = {1.3, 1.5, 1.4};
            double[] ay = {7.64, 7.64, 7.78};
            StdDraw.filledPolygon(ax, ay);

            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.text(2.5, numFloors + 0.5, "Sandbox -- click anywhere");
            StdDraw.show();

            // print where each click lands, in YOUR coordinates
            boolean down = StdDraw.isMousePressed();
            if (down && !wasDown)
            {
                double x = StdDraw.mouseX();
                double y = StdDraw.mouseY();
                System.out.println("click at x = " + x + ", y = " + y + "  -> floor " + (int) y);
                double dx = x - 1.4;
                double dy = y - 7.7;
                if (Math.sqrt(dx * dx + dy * dy) <= 0.18)
                {
                    upLit = !upLit;
                }
            }
            wasDown = down;
            StdDraw.pause(20);
        }
    }
}