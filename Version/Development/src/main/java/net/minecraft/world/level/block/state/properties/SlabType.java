package net.minecraft.world.level.block.state.properties;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

public enum SlabType implements StringRepresentable {
   TOP   ("top"   ),
   BOTTOM("bottom"),
   RIGHT ("right" ),
   LEFT  ("left"  ),
   FRONT ("front" ),
   BACK  ("back"  );

   private final String name;
   private SlabType(String Name) { this.name = Name; }
   public String toString() { return this.name; }
   public String getSerializedName() { return this.name; }
   public static SlabType FromDirection(Direction Dir){
      switch (Dir){
         case DOWN:
            return SlabType.TOP;
         case UP:
            return SlabType.BOTTOM;
         case NORTH:
            return SlabType.BACK;
         case SOUTH:
            return SlabType.FRONT;
         case EAST:
            return SlabType.LEFT;
         case WEST:
            return SlabType.RIGHT;
      }
      return null;
   }
}