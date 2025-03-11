package net.minecraft.client.resources;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DefaultPlayerSkin {
   private static final PlayerSkin[] DEFAULT_SKINS = new PlayerSkin[]{
           create("textures/entity/player/default.png", PlayerSkin.Model.WIDE)};

   public static ResourceLocation getDefaultTexture() { return DEFAULT_SKINS[0].texture(); }

   public static PlayerSkin get(UUID p_297375_) {
      return DEFAULT_SKINS[Math.floorMod(p_297375_.hashCode(), DEFAULT_SKINS.length)];
   }

   public static PlayerSkin get(GameProfile p_298897_) { return get(p_298897_.getId()); }

   private static PlayerSkin create(String p_298713_, PlayerSkin.Model p_297716_) {
      return new PlayerSkin(new ResourceLocation(p_298713_), (String)null, (ResourceLocation)null, (ResourceLocation)null, p_297716_, true);
   }
}