package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import net.mojang.blaze3d.vertex.PoseStack;
import net.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PlayerModel<T extends LivingEntity> extends HumanoidModel<T> {
   private static final String CLOAK = "cloak";
   private static final String LEFT_SLEEVE = "left_sleeve";
   private static final String RIGHT_SLEEVE = "right_sleeve";
   private static final String LEFT_PANTS = "left_pants";
   private static final String RIGHT_PANTS = "right_pants";
   private static final String JACKET = "jacket";
   private static final String Nose = "nose";
   private final List<ModelPart> parts;
   public final ModelPart leftSleeve;
   public final ModelPart rightSleeve;
   public final ModelPart leftPants;
   public final ModelPart rightPants;
   public final ModelPart jacket;
   public final ModelPart cloak;

   public final ModelPart nose;

   public PlayerModel(ModelPart Model) {
      super(Model, RenderType::entityTranslucent);
      this.cloak       = Model.getChild(CLOAK);
      this.leftSleeve  = Model.getChild(LEFT_SLEEVE);
      this.rightSleeve = Model.getChild(RIGHT_SLEEVE);
      this.leftPants   = Model.getChild(LEFT_PANTS);
      this.rightPants  = Model.getChild(RIGHT_PANTS);
      this.jacket      = Model.getChild(JACKET);
      this.nose        = Model.getChild(Nose);
      this.parts       = Model.getAllParts().filter((M) -> {
         return !M.isEmpty();
      }).collect(ImmutableList.toImmutableList());
   }

   public static MeshDefinition createMesh(CubeDeformation CubeDef) {
      MeshDefinition meshdefinition = HumanoidModel.createMesh(CubeDef, 0.0F);
      PartDefinition Base = meshdefinition.getRoot();
      Base.addOrReplaceChild(CLOAK, CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F, CubeDef, 1.0F, 0.5F), PartPose.offset(0.0F, 0.0F, 0.0F));

      Base.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDef), PartPose.offset(5.0F, 2.0F, 0.0F));
      Base.addOrReplaceChild(LEFT_SLEEVE, CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDef.extend(0.25F)), PartPose.offset(5.0F, 2.0F, 0.0F));
      Base.addOrReplaceChild(RIGHT_SLEEVE, CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDef.extend(0.25F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

      Base.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDef), PartPose.offset(1.9F, 12.0F, 0.0F));
      Base.addOrReplaceChild(LEFT_PANTS, CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDef.extend(0.25F)), PartPose.offset(1.9F, 12.0F, 0.0F));
      Base.addOrReplaceChild(RIGHT_PANTS, CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDef.extend(0.25F)), PartPose.offset(-1.9F, 12.0F, 0.0F));
      Base.addOrReplaceChild(JACKET, CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, CubeDef.extend(0.25F)), PartPose.ZERO);
      
      Base.addOrReplaceChild(Nose, CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2.545F, -5.545F, 1.0F, 2.5F, 2.5F, CubeDef), PartPose.offsetAndRotation(0.0F, -8.0F, -8.0F, 0.9599F, 0.0F, 0.0F));

      return meshdefinition;
   }

   protected Iterable<ModelPart> bodyParts() {
      return Iterables.concat(super.bodyParts(), ImmutableList.of(this.leftPants, this.rightPants, this.leftSleeve, this.rightSleeve, this.jacket, this.nose));
   }

   public void renderCloak(PoseStack p_103412_, VertexConsumer p_103413_, int p_103414_, int p_103415_) {
      this.cloak.render(p_103412_, p_103413_, p_103414_, p_103415_);
   }

   public void setupAnim(T p_103395_, float p_103396_, float p_103397_, float p_103398_, float p_103399_, float p_103400_) {
      super.setupAnim(p_103395_, p_103396_, p_103397_, p_103398_, p_103399_, p_103400_);
      this.leftPants.copyFrom(this.leftLeg);
      this.rightPants.copyFrom(this.rightLeg);
      this.leftSleeve.copyFrom(this.leftArm);
      this.rightSleeve.copyFrom(this.rightArm);
      this.jacket.copyFrom(this.body);
      this.nose.copyFrom(this.head);
      this.nose.xRot = this.head.xRot + (float)Math.toRadians(-25.5);
      if (p_103395_.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
         if (p_103395_.isCrouching()) {
            this.cloak.z = 1.4F;
            this.cloak.y = 1.85F;
         } else {
            this.cloak.z = 0.0F;
            this.cloak.y = 0.0F;
         }
      } else if (p_103395_.isCrouching()) {
         this.cloak.z = 0.3F;
         this.cloak.y = 0.8F;
      } else {
         this.cloak.z = -1.1F;
         this.cloak.y = -0.85F;
      }

   }

   public void setAllVisible(boolean Visible) {
      super.setAllVisible(Visible);
      this.leftSleeve.visible = Visible;
      this.rightSleeve.visible = Visible;
      this.leftPants.visible = Visible;
      this.rightPants.visible = Visible;
      this.jacket.visible = Visible;
      this.cloak.visible = Visible;
      this.nose.visible = Visible;
   }

   public void translateToHand(HumanoidArm p_103392_, PoseStack p_103393_) {
      ModelPart modelpart = this.getArm(p_103392_);
      modelpart.translateAndRotate(p_103393_);

   }

   public ModelPart getRandomModelPart(RandomSource p_233439_) {
      return this.parts.get(p_233439_.nextInt(this.parts.size()));
   }
}