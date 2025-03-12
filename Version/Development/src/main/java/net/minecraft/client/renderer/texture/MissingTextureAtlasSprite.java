package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableList;
import net.mojang.blaze3d.platform.NativeImage;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class MissingTextureAtlasSprite {
   private static final int MISSING_IMAGE_WIDTH = 4;
   private static final int MISSING_IMAGE_HEIGHT = 4;
   private static final String MISSING_TEXTURE_NAME = "missingno";
   private static final ResourceLocation MISSING_TEXTURE_LOCATION = new ResourceLocation(MISSING_TEXTURE_NAME);
   private static final ResourceMetadata SPRITE_METADATA = (new ResourceMetadata.Builder()).put(AnimationMetadataSection.SERIALIZER, new AnimationMetadataSection(ImmutableList.of(new AnimationFrame(0, -1)), 16, 16, 1, false)).build();
   @Nullable
   private static DynamicTexture missingTexture;

   private static NativeImage generateMissingImage() {
      NativeImage Result = new NativeImage(MISSING_IMAGE_WIDTH, MISSING_IMAGE_HEIGHT, false);
      int Color1 = 0xFF000000;
      int Color2 = 0xFF0000FF;

      for(int y_ = 0; y_ < MISSING_IMAGE_HEIGHT; y_++) {
         for(int x_ = 0; x_ < MISSING_IMAGE_WIDTH; x_++) {
            if ((x_ + y_) % 2 == 0) {
               Result.setPixelRGBA(x_, y_, Color1);
            } else {
               Result.setPixelRGBA(x_, y_, Color2);
            }
         }
      }

      return Result;
   }

   public static SpriteContents create() {
      NativeImage Result = generateMissingImage();
      return new SpriteContents(MISSING_TEXTURE_LOCATION, new FrameSize(MISSING_IMAGE_WIDTH, MISSING_IMAGE_HEIGHT), Result, SPRITE_METADATA);
   }

   public static ResourceLocation getLocation() {
      return MISSING_TEXTURE_LOCATION;
   }

   public static DynamicTexture getTexture() {
      if (missingTexture == null) {
         NativeImage Result = generateMissingImage();
         Result.untrack();
         missingTexture = new DynamicTexture(Result);
         Minecraft.getInstance().getTextureManager().register(MISSING_TEXTURE_LOCATION, missingTexture);
      }

      return missingTexture;
   }
}