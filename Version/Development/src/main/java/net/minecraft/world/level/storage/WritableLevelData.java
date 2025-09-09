package net.minecraft.world.level.storage;

import net.minecraft.core.BlockPos;

public interface WritableLevelData extends LevelData {
   void setXSpawn(int NewSpawnPositionX);
   void setYSpawn(int NewSpawnPositionY);
   void setZSpawn(int NewSpawnPositionZ);
   void setSpawnAngle(float NewSpawnRotation);
   default void setSpawn(BlockPos NewSpawnPosition, float NewSpawnRotation) {
      this.setXSpawn(NewSpawnPosition.getX());
      this.setYSpawn(NewSpawnPosition.getY());
      this.setZSpawn(NewSpawnPosition.getZ());
      this.setSpawnAngle(NewSpawnRotation);
   }
}