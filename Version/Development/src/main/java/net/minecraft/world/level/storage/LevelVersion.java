package net.minecraft.world.level.storage;

import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import net.minecraft.SharedConstants;

public class LevelVersion {
   private final int levelDataVersion;
   private final long lastPlayed;
   private final String minecraftVersionName;
   private final DataVersion minecraftVersion;
   private final boolean snapshot;

   private LevelVersion(int DataVersion, long LastPlayed, String VersionName, int Version, String Series, boolean ThatSnapshot) {
      this.levelDataVersion = DataVersion;
      this.lastPlayed = LastPlayed;
      this.minecraftVersionName = VersionName;
      this.minecraftVersion = new DataVersion(Version, Series);
      this.snapshot = ThatSnapshot;
   }

   public static LevelVersion parse(Dynamic<?> p_78391_) {
      int i = p_78391_.get("version").asInt(0);
      long j = p_78391_.get("LastPlayed").asLong(0L);
      OptionalDynamic<?> optionaldynamic = p_78391_.get("Version");
      return optionaldynamic.result().isPresent() ? new LevelVersion(i, j, optionaldynamic.get("Name").asString(SharedConstants.getCurrentVersion().getName()), optionaldynamic.get("Id").asInt(SharedConstants.getCurrentVersion().getDataVersion().getVersion()), optionaldynamic.get("Series").asString(DataVersion.MAIN_SERIES), optionaldynamic.get("Snapshot").asBoolean(!SharedConstants.getCurrentVersion().isStable())) : new LevelVersion(i, j, "", 0, DataVersion.MAIN_SERIES, false);
   }

   public int levelDataVersion() {
      return this.levelDataVersion;
   }

   public long lastPlayed() {
      return this.lastPlayed;
   }

   public String minecraftVersionName() {
      return this.minecraftVersionName;
   }

   public DataVersion minecraftVersion() {
      return this.minecraftVersion;
   }

   public boolean snapshot() {
      return this.snapshot;
   }
}