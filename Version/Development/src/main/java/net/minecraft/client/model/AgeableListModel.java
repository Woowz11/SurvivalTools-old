package net.minecraft.client.model;

import com.mojang.logging.LogUtils;
import net.mojang.blaze3d.vertex.PoseStack;
import net.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AgeableListModel<E extends Entity> extends EntityModel<E> {
   private final boolean scaleHead;
   private final float babyYHeadOffset;
   private final float babyZHeadOffset;
   private final float babyHeadScale;
   private final float babyBodyScale;
   private final float bodyYOffset;

   protected AgeableListModel(boolean p_102023_, float p_102024_, float p_102025_) {
      this(p_102023_, p_102024_, p_102025_, 2.0F, 2.0F, 24.0F);
   }

   protected AgeableListModel(boolean p_102027_, float p_102028_, float p_102029_, float p_102030_, float p_102031_, float p_102032_) {
      this(RenderType::entityCutoutNoCull, p_102027_, p_102028_, p_102029_, p_102030_, p_102031_, p_102032_);
   }

   protected AgeableListModel(Function<ResourceLocation, RenderType> p_102015_, boolean BabyScaleHead_, float p_102017_, float p_102018_, float p_102019_, float p_102020_, float p_102021_) {
      super(p_102015_);
      this.scaleHead = BabyScaleHead_;
      this.babyYHeadOffset = p_102017_;
      this.babyZHeadOffset = p_102018_;
      this.babyHeadScale = p_102019_;
      this.babyBodyScale = p_102020_;
      this.bodyYOffset = p_102021_;
   }

   protected AgeableListModel() { this(false, 5.0F, 2.0F); }

   public void renderToBuffer(PoseStack Pose, VertexConsumer VC, int PackedLightCoords, int p_1_, float p_2_, float p_102039_, float p_102040_, float p_102041_) {
      if(this.firstPerson){
         Pose.translate(0,0,0.25);
      }else{
         this.headParts().forEach((HeadPart) -> {
            //LogUtils.getLogger().info();
            HeadPart.render(Pose, VC, PackedLightCoords, p_1_, p_2_, p_102039_, p_102040_, p_102041_);
         });
      }
      this.bodyParts().forEach((BodyPart) -> {
         BodyPart.render(Pose, VC, PackedLightCoords, p_1_, p_2_, p_102039_, p_102040_, p_102041_);
      });
   }

   protected abstract Iterable<ModelPart> headParts();

   protected abstract Iterable<ModelPart> bodyParts();
}