package net.minecraft.client.model.geom;

import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PartPose {
   public static final PartPose ZERO = offsetAndRotation(0,0,0,0,0,0);
   public final float x; public final float y; public final float z;
   public final float xRot; public final float yRot; public final float zRot;

   private PartPose(float x, float y, float z, float rx, float ry, float rz) {
      this.x = x; this.y = y; this.z = z;
      this.xRot = rx; this.yRot = ry; this.zRot = rz;
   }

   public Vec3 getPosition(){ return new Vec3(this.x,this.y,this.z); }

   public static PartPose offset(float x, float y, float z) { return offsetAndRotation(x, y, z, 0.0F, 0.0F, 0.0F); }
   public static PartPose rotation(float rx, float ry, float rz) { return offsetAndRotation(0.0F, 0.0F, 0.0F, rx, ry, rz); }
   public static PartPose offsetAndRotation(float x, float y, float z, float rx, float ry, float rz) { return new PartPose(x, y, z, rx, ry, rz); }
}