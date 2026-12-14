/**
 * A single call button (either the "up" or the "down" button on a floor).
 * A button is lit after someone presses it, and goes dark when an
 * elevator arrives and opens its doors.
 *
 * Team: Floors
 * Do NOT change the method headers -- other students' code depends on them.
 */
public class CallButton
{
    private boolean lit;

    public CallButton()
    {
        lit = false;
    }

    /** Light the button. Pressing a button that is already lit does nothing new. */
    public void press()
    {
        lit = true;
    }

    /** Turn the light off. */
    public void clear()
    {
        lit = false;
    }

    /** @return true if the button is lit */
    public boolean isLit()
    {
        return lit;
    }
}
