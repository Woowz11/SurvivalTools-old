package net.minecraft.client.resources;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record PlayerSkin(ResourceLocation texture, @Nullable String textureUrl, @Nullable ResourceLocation capeTexture, @Nullable ResourceLocation elytraTexture, PlayerSkin.Model model, boolean secure) {
   @OnlyIn(Dist.CLIENT)
   public static enum Model {
      WIDE("default");

      private final String id;

      private Model(String p_300061_) { this.id = p_300061_; }

      public static PlayerSkin.Model byName(@Nullable String p_299354_) {
         return WIDE;
      }

      public String id() { return this.id; }
   }
}