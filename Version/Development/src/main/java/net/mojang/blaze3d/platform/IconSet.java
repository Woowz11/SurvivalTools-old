package net.mojang.blaze3d.platform;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.ArrayUtils;

@OnlyIn(Dist.CLIENT)
public enum IconSet {
   RELEASE("icons"),
   SNAPSHOT("icons", "snapshot");

   private final String[] path;
   private IconSet(String... IconPath) { this.path = IconPath; }

   public List<IoSupplier<InputStream>> getStandardIcons(PackResources VanillaResourcePack) throws IOException {
      return List.of(this.getFile(VanillaResourcePack, "icon_16x16.png"), this.getFile(VanillaResourcePack, "icon_32x32.png"), this.getFile(VanillaResourcePack, "icon_48x48.png"), this.getFile(VanillaResourcePack, "icon_128x128.png"), this.getFile(VanillaResourcePack, "icon_256x256.png"));
   }

   public IoSupplier<InputStream> getMacIcon(PackResources VanillaResourcePack) throws IOException {
      return this.getFile(VanillaResourcePack, "minecraft.icns");
   }

   private IoSupplier<InputStream> getFile(PackResources VanillaResourcePack, String IconPath) throws IOException {
      String[] FullIconPath = ArrayUtils.add(this.path, IconPath);
      IoSupplier<InputStream> IconImage = VanillaResourcePack.getResource(PackType.CLIENT_RESOURCES, new ResourceLocation("icons",IconPath));
      if (IconImage == null) {
         throw new FileNotFoundException(String.join("/", FullIconPath));
      } else {
         return IconImage;
      }
   }
}