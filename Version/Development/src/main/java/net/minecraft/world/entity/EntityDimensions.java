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
      float w = this.width / 2.0F;
      float h = this.height;
      return new AABB(p_20385_ - (double)w, p_20386_, p_20387_ - (double)w, p_20385_ + (double)w, p_20386_ + (double)h, p_20387_ + (double)w);
   }

   public EntityDimensions scale(float Scale) { return this.scale(Scale, Scale); }
   public EntityDimensions scale(float ScaleX, float ScaleY) {
      return !this.fixed && (ScaleX != 1 || ScaleY != 1) ? scalable(this.width * ScaleX, this.height * ScaleY) : this;
   }

   public static EntityDimensions scalable(float w, float h) { return new EntityDimensions(w, h, false); }
   public static EntityDimensions fixed(float w, float h) { return new EntityDimensions(w, h, true); }
   public String toString() { return "EntityDimensions w=" + this.width + ", h=" + this.height + ", fixed=" + this.fixed; }
}