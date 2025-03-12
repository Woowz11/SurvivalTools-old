package net.minecraft.client.resources.model;

import net.math.Transformation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface ModelState {
   default Transformation getRotation() {
      return Transformation.identity();
   }

   default boolean isUvLocked() {
      return false;
   }
}