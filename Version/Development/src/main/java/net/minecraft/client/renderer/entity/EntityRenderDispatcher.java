package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import woowz.st.SurvivalTools;

@OnlyIn(Dist.CLIENT)
public class EntityRenderDispatcher implements ResourceManagerReloadListener {
   private Map<EntityType<?>, EntityRenderer<?>> renderers = ImmutableMap.of();
   private Map<PlayerSkin.Model, EntityRenderer<? extends Player>> playerRenderers = Map.of();
   public final TextureManager textureManager;
   private Level level;
   public Camera camera;
   private Quaternionf cameraOrientation;
   public Entity crosshairPickEntity;
   private final ItemRenderer itemRenderer;
   private final BlockRenderDispatcher blockRenderDispatcher;
   private final ItemInHandRenderer itemInHandRenderer;
   private final Font font;
   public final Options options;
   private final EntityModelSet entityModels;
   private boolean shouldRenderShadow = true;
   private boolean renderHitBoxes;
   private static Minecraft minecraft = Minecraft.getInstance();

   public <E extends Entity> int getPackedLightCoords(E p_114395_, float p_114396_) {
      return this.getRenderer(p_114395_).getPackedLightCoords(p_114395_, p_114396_);
   }

   public EntityRenderDispatcher(Minecraft p_234579_, TextureManager p_234580_, ItemRenderer p_234581_, BlockRenderDispatcher p_234582_, Font p_234583_, Options p_234584_, EntityModelSet p_234585_) {
      this.textureManager = p_234580_;
      this.itemRenderer = p_234581_;
      this.itemInHandRenderer = new ItemInHandRenderer(p_234579_, this, p_234581_);
      this.blockRenderDispatcher = p_234582_;
      this.font = p_234583_;
      this.options = p_234584_;
      this.entityModels = p_234585_;
   }

   public <T extends Entity> EntityRenderer<? super T> getRenderer(T p_114383_) {
      if (p_114383_ instanceof AbstractClientPlayer abstractclientplayer) {
         PlayerSkin.Model playerskin$model = abstractclientplayer.getSkin().model();
         EntityRenderer<? extends Player> TargetRender = this.playerRenderers.get(playerskin$model);
         return TargetRender != null ? (EntityRenderer<? super T>)TargetRender : (EntityRenderer<? super T>)this.playerRenderers.get(PlayerSkin.Model.WIDE);
      } else {
         return (EntityRenderer<? super T>)this.renderers.get(p_114383_.getType());
      }
   }

   public void prepare(Level p_114409_, Camera p_114410_, Entity p_114411_) {
      this.level = p_114409_;
      this.camera = p_114410_;
      this.cameraOrientation = p_114410_.rotation();
      this.crosshairPickEntity = p_114411_;
   }

   public void overrideCameraOrientation(Quaternionf p_254264_) {
      this.cameraOrientation = p_254264_;
   }

   public void setRenderShadow(boolean p_114469_) {
      this.shouldRenderShadow = p_114469_;
   }

   public void setRenderHitBoxes(boolean p_114474_) {
      this.renderHitBoxes = p_114474_;
   }

   public boolean shouldRenderHitBoxes() {
      return this.renderHitBoxes;
   }

   public <E extends Entity> boolean shouldRender(E p_114398_, Frustum p_114399_, double p_114400_, double p_114401_, double p_114402_) {
      EntityRenderer<? super E> TargetRender = this.getRenderer(p_114398_);
      return TargetRender.shouldRender(p_114398_, p_114399_, p_114400_, p_114401_, p_114402_);
   }

   public <E extends Entity> void render(E Target, double x, double y, double z, float r, float d, PoseStack Pose, MultiBufferSource MBuffer, int p_114393_) {
      EntityRenderer<? super E> TargetRender = this.getRenderer(Target);

      try {
         Vec3 vec3 = TargetRender.getRenderOffset(Target, d);
         double x_ = x + vec3.x();
         double y_ = y + vec3.y();
         double z_ = z + vec3.z();
         Pose.pushPose();
         Pose.translate(x_, y_, z_);
         TargetRender.render(Target, r, d, Pose, MBuffer, p_114393_);
         if (Target.displayFireAnimation()) {
            this.renderFlame(Pose, MBuffer, Target);
         }

         Pose.translate(-vec3.x(), -vec3.y(), -vec3.z());
         if (this.renderHitBoxes && SurvivalTools.DebugVersion) {
            renderHitbox(Pose, MBuffer, Target, d, p_114393_);
         }

         Pose.popPose();
      } catch (Throwable throwable) {
         CrashReport crashreport = CrashReport.forThrowable(throwable, "Рендер сущности в мире");
         CrashReportCategory crashreportcategory = crashreport.addCategory("Сущность была зарендерена");
         Target.fillCrashReportCategory(crashreportcategory);
         CrashReportCategory crashreportcategory1 = crashreport.addCategory("Информация об рендере");
         crashreportcategory1.setDetail("Рендер", TargetRender);
         crashreportcategory1.setDetail("Позиция", CrashReportCategory.formatLocation(this.level, x, y, z));
         crashreportcategory1.setDetail("Поворот", r);
         crashreportcategory1.setDetail("Дельта", d);
         throw new ReportedException(crashreport);
      }
   }

   private static <E extends Entity> void renderString(E Target, PoseStack Pose, MultiBufferSource MBuffer, int p_114502_){


      double d0 = minecraft.getEntityRenderDispatcher().distanceToSqr(Target);
      if (!(d0 > 4096.0D)) {
         //EntityRenderer<? super E> TargetRender = minecraft.getEntityRenderDispatcher().getRenderer(Target);

         Pose.pushPose();
         minecraft.font.drawInBatch("popo-gaga", 0, 0, -1, false, Pose.last().pose(), MBuffer, Font.DisplayMode.NORMAL, 0, p_114502_);
         Pose.popPose();
      }

      /*double Distance = minecraft.getEntityRenderDispatcher().distanceToSqr(Target);
      if (!(Distance > 4096.0D)) {
         float f = 0;//Target.getNameTagOffsetY();
         int i = 0;
         Pose.pushPose();
         Pose.translate(0.0F, f, 0.0F);
         Pose.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
         Pose.scale(-0.025F, -0.025F, 0.025F);
         Matrix4f matrix4f = Pose.last().pose();
         float f1 = minecraft.options.getBackgroundOpacity(0.25F);
         int j = (int)(f1 * 255.0F) << 24;
         Font font = minecraft.font;
         float f2 = (float)(-font.width(Text) / 2);
         //font.drawInBatch(Text, f2, (float)i, 0x000000, false, matrix4f, p_114501_, Font.DisplayMode.NORMAL, j, p_114502_);
         //font.drawInBatch(Text, f2, (float)i, -1, false, matrix4f, p_114501_, Font.DisplayMode.NORMAL, 0, p_114502_);

         //LevelRenderer.renderLineBox(Pose, p_114501_.getBuffer(RenderType.lines()), Target.getBoundingBox(), 1, 0.5f, 0, 1);

         font.drawInBatch(Text, f2, (float)i, -1, false, matrix4f, p_114501_, Font.DisplayMode.NORMAL, 0, p_114502_);

         Pose.popPose();
      }*/
   }
   
   private static void renderHitbox(PoseStack Pose, MultiBufferSource MBuffer, Entity Target, float p_114445_, int p_114393_) {
      VertexConsumer LinesBuffer = MBuffer.getBuffer(RenderType.lines());
      AABB BodyBox = Target.getBoundingBox().move(-Target.getX(), -Target.getY(), -Target.getZ());
      float R = 1; float G = 1; float B = 1;
      if (Target instanceof Player){
         R = 0; B = 0;
      }
      LevelRenderer.renderLineBox(Pose, LinesBuffer, BodyBox, R, G, B, 1.0F);
      
      //renderString(Target,Pose, MBuffer, p_114393_);

      if (Target instanceof LivingEntity) {
         float f1 = 0.01F;
         LevelRenderer.renderLineBox(Pose, LinesBuffer, BodyBox.minX, (double)(Target.getEyeHeight() - 0.01F), BodyBox.minZ, BodyBox.maxX, (double)(Target.getEyeHeight() + 0.01F), BodyBox.maxZ, 1.0F, 0.0F, 0.0F, 1.0F);
      }

      Entity entity = Target.getVehicle();
      if (entity != null) {
         float f = Math.min(entity.getBbWidth(), Target.getBbWidth()) / 2.0F;
         float f2 = 0.0625F;
         Vec3 vec3 = entity.getPassengerRidingPosition(Target).subtract(Target.position());
         LevelRenderer.renderLineBox(Pose, LinesBuffer, vec3.x - (double)f, vec3.y, vec3.z - (double)f, vec3.x + (double)f, vec3.y + 0.0625D, vec3.z + (double)f, 1.0F, 1.0F, 0.0F, 1.0F);
      }

      Vec3 vec31 = Target.getViewVector(p_114445_);
      Matrix4f matrix4f = Pose.last().pose();
      Matrix3f matrix3f = Pose.last().normal();
      LinesBuffer.vertex(matrix4f, 0.0F, Target.getEyeHeight(), 0.0F).color(0, 0, 255, 255).normal(matrix3f, (float)vec31.x, (float)vec31.y, (float)vec31.z).endVertex();
      LinesBuffer.vertex(matrix4f, (float)(vec31.x * 2.0D), (float)((double)Target.getEyeHeight() + vec31.y * 2.0D), (float)(vec31.z * 2.0D)).color(0, 0, 255, 255).normal(matrix3f, (float)vec31.x, (float)vec31.y, (float)vec31.z).endVertex();
   }

   private void renderFlame(PoseStack p_114454_, MultiBufferSource p_114455_, Entity p_114456_) {
      TextureAtlasSprite textureatlassprite = ModelBakery.FIRE_0.sprite();
      TextureAtlasSprite textureatlassprite1 = ModelBakery.FIRE_1.sprite();
      p_114454_.pushPose();
      float f = p_114456_.getBbWidth() * 1.4F;
      p_114454_.scale(f, f, f);
      float f1 = 0.5F;
      float f2 = 0.0F;
      float f3 = p_114456_.getBbHeight() / f;
      float f4 = 0.0F;
      p_114454_.mulPose(Axis.YP.rotationDegrees(-this.camera.getYRot()));
      p_114454_.translate(0.0F, 0.0F, -0.3F + (float)((int)f3) * 0.02F);
      float f5 = 0.0F;
      int i = 0;
      VertexConsumer vertexconsumer = p_114455_.getBuffer(Sheets.cutoutBlockSheet());

      for(PoseStack.Pose posestack$pose = p_114454_.last(); f3 > 0.0F; ++i) {
         TextureAtlasSprite textureatlassprite2 = i % 2 == 0 ? textureatlassprite : textureatlassprite1;
         float f6 = textureatlassprite2.getU0();
         float f7 = textureatlassprite2.getV0();
         float f8 = textureatlassprite2.getU1();
         float f9 = textureatlassprite2.getV1();
         if (i / 2 % 2 == 0) {
            float f10 = f8;
            f8 = f6;
            f6 = f10;
         }

         fireVertex(posestack$pose, vertexconsumer, f1 - 0.0F, 0.0F - f4, f5, f8, f9);
         fireVertex(posestack$pose, vertexconsumer, -f1 - 0.0F, 0.0F - f4, f5, f6, f9);
         fireVertex(posestack$pose, vertexconsumer, -f1 - 0.0F, 1.4F - f4, f5, f6, f7);
         fireVertex(posestack$pose, vertexconsumer, f1 - 0.0F, 1.4F - f4, f5, f8, f7);
         f3 -= 0.45F;
         f4 -= 0.45F;
         f1 *= 0.9F;
         f5 += 0.03F;
      }

      p_114454_.popPose();
   }

   private static void fireVertex(PoseStack.Pose p_114415_, VertexConsumer p_114416_, float p_114417_, float p_114418_, float p_114419_, float p_114420_, float p_114421_) {
      p_114416_.vertex(p_114415_.pose(), p_114417_, p_114418_, p_114419_).color(255, 255, 255, 255).uv(p_114420_, p_114421_).overlayCoords(0, 10).uv2(240).normal(p_114415_.normal(), 0.0F, 1.0F, 0.0F).endVertex();
   }

   public void setLevel(@Nullable Level p_114407_) {
      this.level = p_114407_;
      if (p_114407_ == null) {
         this.camera = null;
      }

   }

   public double distanceToSqr(Entity p_114472_) {
      return this.camera.getPosition().distanceToSqr(p_114472_.position());
   }

   public double distanceToSqr(double p_114379_, double p_114380_, double p_114381_) {
      return this.camera.getPosition().distanceToSqr(p_114379_, p_114380_, p_114381_);
   }

   public Quaternionf cameraOrientation() {
      return this.cameraOrientation;
   }

   public ItemInHandRenderer getItemInHandRenderer() {
      return this.itemInHandRenderer;
   }

   public void onResourceManagerReload(ResourceManager p_174004_) {
      EntityRendererProvider.Context entityrendererprovider$context = new EntityRendererProvider.Context(this, this.itemRenderer, this.blockRenderDispatcher, this.itemInHandRenderer, p_174004_, this.entityModels, this.font);
      this.renderers = EntityRenderers.createEntityRenderers(entityrendererprovider$context);
      this.playerRenderers = EntityRenderers.createPlayerRenderers(entityrendererprovider$context);
   }
}
