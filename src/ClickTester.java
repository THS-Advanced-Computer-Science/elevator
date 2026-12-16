/**
 * Test BuildingView.handleClick without touching the mouse: pretend clicks
 * at chosen (x, y) points and see which buttons they pressed.
 * Uses the default layout (call buttons at x = 1.4, shafts starting at x = 2.2,
 * each 1.5 wide). If you change the layout, change the points below to match.
 * (Provided by the teacher.)
 */
public class ClickTester
{
    public static void main(String[] args)
    {
        Building b = new Building(10, 2);
        BuildingView view = new BuildingView(b);

        view.handleClick(BuildingView.BUTTON_X, 5.7);   // up button on floor 5
        view.handleClick(BuildingView.BUTTON_X, 8.3);   // down button on floor 8
        view.handleClick(BuildingView.BUTTON_X, 9.7);   // up button on the TOP floor -- should be ignored
        view.handleClick(BuildingView.LEFT_PANEL_X, 3.5);
        view.handleClick(BuildingView.RIGHT_PANEL_X, 6.5);
        view.handleClick(BuildingView.LEFT_SHAFT_X, 2.5);

        System.out.println("Floor 5 up lit?   " + b.getFloors()[5].isUpLit() + "   (expected true)");
        System.out.println("Floor 8 down lit? " + b.getFloors()[8].isDownLit() + "   (expected true)");
        System.out.println("Floor 9 up lit?   " + b.getFloors()[9].isUpLit() + "   (expected false)");
        System.out.println("E1 stops: " + b.getElevators().get(0).getStops() + "   (expected [3])");
        System.out.println("E2 stops: " + b.getElevators().get(1).getStops() + "   (expected [6])");
        view.draw();
    }
}