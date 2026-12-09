/**
 * One floor of the building: an up call button and a down call button.
 * A floor knows nothing about people -- only about its buttons.
 *
 * Team: Floors
 * Do NOT change the method headers -- other students' code depends on them.
 */
public class Floor
{
    private int number;
    private CallButton upButton;
    private CallButton downButton;

    public Floor(int number)
    {
        this.number = number;
        upButton = new CallButton();
        downButton = new CallButton();
    }

    /** @return this floor's number (0 is the lobby) */
    public int getNumber()
    {
        return number;
    }

    public void pressUp()
    {
        upButton.press();
    }

    public void pressDown()
    {
        downButton.press();
    }

    /** @return true if the up button is lit */
    public boolean isUpLit()
    {
        return upButton.isLit();
    }

    /** @return true if the down button is lit */
    public boolean isDownLit()
    {
        return downButton.isLit();
    }

    /** @return true if either button is lit */
    public boolean hasCall()
    {
        return isUpLit() || isDownLit();
    }

    /** An elevator opened its doors here: turn both buttons off. */
    public void clearButtons()
    {
        upButton.clear();
        downButton.clear();
    }
}
