package net.minecraft.world.entity.player;

import net.minecraft.world.phys.Vec2;

public class PlayerDimensions {
    public static final float EH_STANDING  = 1.75F;
    public static final float EH_CROUCHING = 1.375F;
    public static final float EH_SWIMMING  = 0.35F;

    public static final float FixMagicNumber = 0.01F;

    public static final Vec2 BB_STANDING  = new Vec2(0.4F      , 2F   - FixMagicNumber);
    public static final Vec2 BB_CROUCHING = new Vec2(BB_STANDING.x, 1.5F - FixMagicNumber);
    public static final Vec2 BB_SWIMMING  = new Vec2(0.6F      , 0.5F - FixMagicNumber);
    public static final Vec2 BB_SLEEPING  = new Vec2(0.2F      , 0.2F - FixMagicNumber);
}
