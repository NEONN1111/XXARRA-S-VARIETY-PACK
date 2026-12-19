package neon.nsp.data.scripts.weapons;

import org.lwjgl.util.vector.Vector2f;

public class NSP_PhaserBeamUtil
{
    // idk why this doesn't have an overload for floats
    public static float toRad(float degrees)
    {
        return degrees * 0.017453292519943295f;
    }

    // linear interpolation, useful for a wide variety of things
    public static float lerp(float from, float to, float amount)
    {
        return from * (1f-amount) + to * amount;
    }

    // linear interpolation, for vectors. useful for getting a point somewhere on a line
    public static Vector2f lerp(Vector2f from, Vector2f to, float amount)
    {
        return new Vector2f(
                lerp(from.x, to.x, amount),
                lerp(from.y, to.y, amount)
        );
    }
}
