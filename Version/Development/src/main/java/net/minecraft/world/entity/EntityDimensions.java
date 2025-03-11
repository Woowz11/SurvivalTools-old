package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityDimensions {
   public final float width;
   public final float height;
   public final boolean fixed;

   public EntityDimensions(float w, float h, boolean Fixed) {
      this.width = w;
      this.height = h;
      this.fixed = Fixed;
   }

   public AABB makeBoundingBox(Vec3 p_20394_) {
      return this.makeBoundingBox(p_20394_.x, p_20394_.y, p_20394_.z);
   }

   public AABB makeBoundingBox(double p_20385_, double p_20386_, double p_20387_) {
      float f = this.width / 2.0F;
      float f1 = this.height;
      return new AABB(p_20385_ - (double)f, p_20386_, p_20387_ - (double)f, p_20385_ + (double)f, p_20386_ + (double)f1, p_20387_ + (double)f);
   }

   public EntityDimensions scale(float p_20389_) {
      return this.scale(p_20389_, p_20389_);
   }

   public EntityDimensions scale(float p_20391_, float p_20392_) {
      return !this.fixed && (p_20391_ != 1.0F || p_20392_ != 1.0F) ? scalable(this.width * p_20391_, this.height * p_20392_) : this;
   }

   public static EntityDimensions scalable(float w, float h) {
      return new EntityDimensions(w, h, false);
   }

   public static EntityDimensions fixed(float w, float h) {
      return new EntityDimensions(w, h, true);
   }

   public String toString() {
      return "EntityDimensions w=" + this.width + ", h=" + this.height + ", fixed=" + this.fixed;
   }
}