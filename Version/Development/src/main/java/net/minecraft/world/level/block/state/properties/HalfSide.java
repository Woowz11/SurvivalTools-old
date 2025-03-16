package net.minecraft.world.level.block.state.properties;

import net.minecraft.util.StringRepresentable;

public enum HalfSide implements StringRepresentable {
   TOP   ("top"   ),
   SIDE  ("side"  ),
   BOTTOM("bottom");

   private final String name;

   private HalfSide(String Name) { this.name = Name; }
   public String toString() { return this.name; }
   public String getSerializedName() { return this.name; }
}