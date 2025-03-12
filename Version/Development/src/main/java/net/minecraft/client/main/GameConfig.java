package net.minecraft.client.main;

import com.mojang.authlib.properties.PropertyMap;
import net.mojang.blaze3d.platform.DisplayData;
import java.io.File;
import java.net.Proxy;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.User;
import net.minecraft.client.resources.IndexedAssetSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GameConfig {
   public final GameConfig.UserData user;
   public final DisplayData display;
   public final GameConfig.FolderData location;
   public final GameConfig.GameData game;
   public final GameConfig.QuickPlayData quickPlay;

   public GameConfig(GameConfig.UserData Usr, DisplayData DisplayInfo, GameConfig.FolderData GameDirInfo, GameConfig.GameData GameInfo, GameConfig.QuickPlayData QuickPlayInfo) {
      this.user      = Usr;
      this.display   = DisplayInfo;
      this.location  = GameDirInfo;
      this.game      = GameInfo;
      this.quickPlay = QuickPlayInfo;
   }

   @OnlyIn(Dist.CLIENT)
   public static class FolderData {
      public final File gameDirectory;
      public final File resourcePackDirectory;
      public final File assetDirectory;
      @Nullable
      public final String assetIndex;

      public FolderData(File GameDir, File ResPackDir, File AssetsDir, @Nullable String AssetsIndex) {
         this.gameDirectory         = GameDir;
         this.resourcePackDirectory = ResPackDir;
         this.assetDirectory        = AssetsDir;
         this.assetIndex            = AssetsIndex;
      }

      public Path getExternalAssetSource() {
         return this.assetIndex == null ? this.assetDirectory.toPath() : IndexedAssetSource.createIndexFs(this.assetDirectory.toPath(), this.assetIndex);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class GameData {
      public final boolean demo;
      public final String launchVersion;
      public final String versionType;
      public final boolean disableMultiplayer;
      public final boolean disableChat;

      public GameData(boolean Demo, String LVersion, String TVersion, boolean NoMultiplayer, boolean NoChat) {
         this.demo               = Demo;
         this.launchVersion      = LVersion;
         this.versionType        = TVersion;
         this.disableMultiplayer = NoMultiplayer;
         this.disableChat        = NoChat;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static record QuickPlayData(@Nullable String path, @Nullable String singleplayer, @Nullable String multiplayer, @Nullable String realms) {
      public boolean isEnabled() { return !Util.isBlank(this.singleplayer) || !Util.isBlank(this.multiplayer) || !Util.isBlank(this.realms); }
   }

   @OnlyIn(Dist.CLIENT)
   public static class UserData {
      public final User user;
      public final PropertyMap userProperties;
      public final PropertyMap profileProperties;
      public final Proxy proxy;

      public UserData(User Usr, PropertyMap UserInfo, PropertyMap ProfileInfo, Proxy Prox) {
         this.user              = Usr;
         this.userProperties    = UserInfo;
         this.profileProperties = ProfileInfo;
         this.proxy             = Prox;
      }
   }
}