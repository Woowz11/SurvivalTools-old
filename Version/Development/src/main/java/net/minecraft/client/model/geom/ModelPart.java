package net.minecraft.client.model.geom;

import com.mojang.logging.LogUtils;
import net.minecraft.world.phys.Vec3;
import net.mojang.blaze3d.vertex.PoseStack;
import net.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@OnlyIn(Dist.CLIENT)
public final class ModelPart {
   public static final float DEFAULT_SCALE = 1;
   public String name = "Not setted!";
   public float x;
   public float y;
   public float z;
   public float xRot;
   public float yRot;
   public float zRot;
   public float xScale = DEFAULT_SCALE;
   public float yScale = DEFAULT_SCALE;
   public float zScale = DEFAULT_SCALE;
   public boolean visible = true;
   public boolean skipDraw;
   private final List<ModelPart.Cube> cubes;
   private final Map<String, ModelPart> children;
   private PartPose initialPose = PartPose.ZERO;

   public ModelPart(List<ModelPart.Cube> p_171306_, Map<String, ModelPart> p_171307_) {
      this.cubes = p_171306_;
      this.children = p_171307_;
   }

   public String toString(){
      return "ModelPart[name:(" + name + "),x:" + x + ",y:" + y + ",z:" + z + ",xRot:" + xRot + ",yRot:" + yRot + ",zRot:" + zRot + ",xScale:" + xScale + ",yScale:" + yScale + ",zScale:" + zScale + ",visible:" + visible + ",skipDraw:" + skipDraw + ",initialPose:" + initialPose.toString() + "]";
   }

   public Vec3 getFinalPosition(Vec3 EntityPosition){
      Vec3 Result = EntityPosition;
      Result = Result.add(this.getPosition());
      //Result = Result.multiply(-1,-1,1);
      //Result = Result.add(0,1.501,0);
      //Result = Result.add(EntityPosition);
      return Result;
   }

   public Vec3 getPosition(){
      Vec3 Result = Vec3.ZERO;
      if(!cubes.isEmpty()){
         ModelPart.Cube C = cubes.get(0);
         ModelPart.Polygon[] P = C.polygons;
         if(P.length > 0){
            for(ModelPart.Polygon p : P){
               ModelPart.Vertex[] V = p.vertices;
               if(V.length > 0){
                  for(ModelPart.Vertex v : V){
                     LogUtils.getLogger().info(v.pos.toString());
                  }
               }
            }
         }
      }
      //ModelPart.Cube C = cubes.get(0);
      //this.initialPose.getPosition();//new Vec3(C.minX + C.maxX, C.minY + C.maxY, C.minZ + C.maxZ).multiply(0.5);
      //LogUtils.getLogger().info(this.initialPose.getPosition().toString());
      //Result =
      //Result = Result.add(this.x, this.y, this.z);
      return Result;
   }

   public PartPose storePose() {
      return PartPose.offsetAndRotation(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot);
   }

   public PartPose getInitialPose() { return this.initialPose; }
   public void setInitialPose(PartPose p_233561_) { this.initialPose = p_233561_; }
   public void resetPose() { this.loadPose(this.initialPose); }

   public void loadPose(PartPose PP) {
      this.x = PP.x;
      this.y = PP.y;
      this.z = PP.z;
      this.xRot = PP.xRot;
      this.yRot = PP.yRot;
      this.zRot = PP.zRot;
      this.xScale = DEFAULT_SCALE;
      this.yScale = DEFAULT_SCALE;
      this.zScale = DEFAULT_SCALE;
   }

   public void copyFrom(ModelPart pp) {
      this.xScale = pp.xScale;
      this.yScale = pp.yScale;
      this.zScale = pp.zScale;
      this.xRot = pp.xRot;
      this.yRot = pp.yRot;
      this.zRot = pp.zRot;
      this.x = pp.x;
      this.y = pp.y;
      this.z = pp.z;
   }

   public boolean hasChild(String Name) { return this.children.containsKey(Name); }

   public ModelPart getChild(String Name) {
      ModelPart modelpart = this.children.get(Name);
      if (modelpart == null) {
         throw new NoSuchElementException("Не получается найти часть тела " + Name);
      } else {
         return modelpart;
      }
   }

   public void setPos(float x, float y, float z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public void setRotation(float xr, float yr, float zr) {
      this.xRot = xr;
      this.yRot = yr;
      this.zRot = zr;
   }

   public void render(PoseStack PS, VertexConsumer p_104303_, int p_104304_, int p_104305_) {
      this.render(PS, p_104303_, p_104304_, p_104305_, 1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void render(PoseStack PS, VertexConsumer p_104308_, int PackedLightCoords, int p_104310_, float p_104311_, float p_104312_, float p_104313_, float p_104314_) {
      if (this.visible) {
         if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
            PS.pushPose();
            this.translateAndRotate(PS);
            if (!this.skipDraw) {
               this.compile(PS.last(), p_104308_, PackedLightCoords, p_104310_, p_104311_, p_104312_, p_104313_, p_104314_);
            }

            for(ModelPart Model_Child : this.children.values()) {
               Model_Child.render(PS, p_104308_, PackedLightCoords, p_104310_, p_104311_, p_104312_, p_104313_, p_104314_);
            }

            PS.popPose();
         }
      }
   }

   public void visit(PoseStack p_171310_, ModelPart.Visitor p_171311_) { this.visit(p_171310_, p_171311_, ""); }

   private void visit(PoseStack p_171313_, ModelPart.Visitor p_171314_, String p_171315_) {
      if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
         p_171313_.pushPose();
         this.translateAndRotate(p_171313_);
         PoseStack.Pose posestack$pose = p_171313_.last();

         for(int i = 0; i < this.cubes.size(); ++i) {
            p_171314_.visit(posestack$pose, p_171315_, i, this.cubes.get(i));
         }

         String s = p_171315_ + "/";
         this.children.forEach((p_171320_, p_171321_) -> {
            p_171321_.visit(p_171313_, p_171314_, s + p_171320_);
         });
         p_171313_.popPose();
      }
   }

   public void translateAndRotate(PoseStack p_104300_) {
      p_104300_.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
      if (this.xRot != 0.0F || this.yRot != 0.0F || this.zRot != 0.0F) {
         p_104300_.mulPose((new Quaternionf()).rotationZYX(this.zRot, this.yRot, this.xRot));
      }

      if (this.xScale != DEFAULT_SCALE || this.yScale != DEFAULT_SCALE || this.zScale != DEFAULT_SCALE) {
         p_104300_.scale(this.xScale, this.yScale, this.zScale);
      }
   }

   private void compile(PoseStack.Pose p_104291_, VertexConsumer p_104292_, int p_104293_, int p_104294_, float p_104295_, float p_104296_, float p_104297_, float p_104298_) {
      for(ModelPart.Cube modelpart$cube : this.cubes) {
         modelpart$cube.compile(p_104291_, p_104292_, p_104293_, p_104294_, p_104295_, p_104296_, p_104297_, p_104298_);
      }
   }

   public ModelPart.Cube getRandomCube(RandomSource Rand) {
      return this.cubes.get(Rand.nextInt(this.cubes.size()));
   }

   public boolean isEmpty() { return this.cubes.isEmpty(); }

   public void offsetPos(Vector3f p_253873_) {
      this.x += p_253873_.x();
      this.y += p_253873_.y();
      this.z += p_253873_.z();
   }

   public void offsetRotation(Vector3f Add) {
      this.xRot += Add.x();
      this.yRot += Add.y();
      this.zRot += Add.z();
   }

   public void offsetScale(Vector3f Add) {
      this.xScale += Add.x();
      this.yScale += Add.y();
      this.zScale += Add.z();
   }

   public Stream<ModelPart> getAllParts() { return Stream.concat(Stream.of(this), this.children.values().stream().flatMap(ModelPart::getAllParts)); }

   @OnlyIn(Dist.CLIENT)
   public static class Cube {
      private final ModelPart.Polygon[] polygons;
      public final float minX;
      public final float minY;
      public final float minZ;
      public final float maxX;
      public final float maxY;
      public final float maxZ;

      public Cube(int p_273701_, int p_273034_, float x, float y, float z, float sx, float sy, float sz, float p_272945_, float p_272790_, float p_272870_, boolean p_273589_, float p_273591_, float p_273313_, Set<Direction> p_273291_) {
         this.minX = x;
         this.minY = y;
         this.minZ = z;
         this.maxX = x + sx;
         this.maxY = y + sy;
         this.maxZ = z + sz;
         this.polygons = new ModelPart.Polygon[p_273291_.size()];
         float f = x + sx;
         float f1 = y + sy;
         float f2 = z + sz;
         x -= p_272945_;
         y -= p_272790_;
         z -= p_272870_;
         f += p_272945_;
         f1 += p_272790_;
         f2 += p_272870_;
         if (p_273589_) {
            float f3 = f;
            f = x;
            x = f3;
         }

         ModelPart.Vertex modelpart$vertex7 = new ModelPart.Vertex(x, y, z, 0.0F, 0.0F);
         ModelPart.Vertex modelpart$vertex  = new ModelPart.Vertex(f, y, z, 0.0F, 8.0F);
         ModelPart.Vertex modelpart$vertex1 = new ModelPart.Vertex(f, f1, z, 8.0F, 8.0F);
         ModelPart.Vertex modelpart$vertex2 = new ModelPart.Vertex(x, f1, z, 8.0F, 0.0F);
         ModelPart.Vertex modelpart$vertex3 = new ModelPart.Vertex(x, y, f2, 0.0F, 0.0F);
         ModelPart.Vertex modelpart$vertex4 = new ModelPart.Vertex(f, y, f2, 0.0F, 8.0F);
         ModelPart.Vertex modelpart$vertex5 = new ModelPart.Vertex(f, f1, f2, 8.0F, 8.0F);
         ModelPart.Vertex modelpart$vertex6 = new ModelPart.Vertex(x, f1, f2, 8.0F, 0.0F);
         float f4 = (float)p_273701_;
         float f5 = (float)p_273701_ + sz;
         float f6 = (float)p_273701_ + sz + sx;
         float f7 = (float)p_273701_ + sz + sx + sx;
         float f8 = (float)p_273701_ + sz + sx + sz;
         float f9 = (float)p_273701_ + sz + sx + sz + sx;
         float f10 = (float)p_273034_;
         float f11 = (float)p_273034_ + sz;
         float f12 = (float)p_273034_ + sz + sy;
         int i = 0;
         if (p_273291_.contains(Direction.DOWN)) {
            this.polygons[i++] = new ModelPart.Polygon(new ModelPart.Vertex[]{modelpart$vertex4, modelpart$vertex3, modelpart$vertex7, modelpart$vertex}, f5, f10, f6, f11, p_273591_, p_273313_, p_273589_, Direction.DOWN);
         }

         if (p_273291_.contains(Direction.UP)) {
            this.polygons[i++] = new ModelPart.Polygon(new ModelPart.Vertex[]{modelpart$vertex1, modelpart$vertex2, modelpart$vertex6, modelpart$vertex5}, f6, f11, f7, f10, p_273591_, p_273313_, p_273589_, Direction.UP);
         }

         if (p_273291_.contains(Direction.WEST)) {
            this.polygons[i++] = new ModelPart.Polygon(new ModelPart.Vertex[]{modelpart$vertex7, modelpart$vertex3, modelpart$vertex6, modelpart$vertex2}, f4, f11, f5, f12, p_273591_, p_273313_, p_273589_, Direction.WEST);
         }

         if (p_273291_.contains(Direction.NORTH)) {
            this.polygons[i++] = new ModelPart.Polygon(new ModelPart.Vertex[]{modelpart$vertex, modelpart$vertex7, modelpart$vertex2, modelpart$vertex1}, f5, f11, f6, f12, p_273591_, p_273313_, p_273589_, Direction.NORTH);
         }

         if (p_273291_.contains(Direction.EAST)) {
            this.polygons[i++] = new ModelPart.Polygon(new ModelPart.Vertex[]{modelpart$vertex4, modelpart$vertex, modelpart$vertex1, modelpart$vertex5}, f6, f11, f8, f12, p_273591_, p_273313_, p_273589_, Direction.EAST);
         }

         if (p_273291_.contains(Direction.SOUTH)) {
            this.polygons[i] = new ModelPart.Polygon(new ModelPart.Vertex[]{modelpart$vertex3, modelpart$vertex4, modelpart$vertex5, modelpart$vertex6}, f8, f11, f9, f12, p_273591_, p_273313_, p_273589_, Direction.SOUTH);
         }
      }

      public void compile(PoseStack.Pose Pose, VertexConsumer VC, int UV2, int OverlayCoords, float r, float g, float b, float a) {
         Matrix4f PosePose   = Pose.pose();
         Matrix3f PoseNormal = Pose.normal();

         for(ModelPart.Polygon ModelPolygon : this.polygons) {
            Vector3f Normal = PoseNormal.transform(new Vector3f((Vector3fc)ModelPolygon.normal));
            float nx = Normal.x();
            float ny = Normal.y();
            float nz = Normal.z();

            for(ModelPart.Vertex ModelVertex : ModelPolygon.vertices) {
               float x = ModelVertex.pos.x() / 16.0F;
               float y = ModelVertex.pos.y() / 16.0F;
               float z = ModelVertex.pos.z() / 16.0F;
               Vector4f Pos = PosePose.transform(new Vector4f(x, y, z, 1.0F));
               VC.vertex(Pos.x(), Pos.y(), Pos.z(), r, g, b, a, ModelVertex.u, ModelVertex.v, OverlayCoords, UV2, nx, ny, nz);
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Polygon {
      public final ModelPart.Vertex[] vertices;
      public final Vector3f normal;

      public Polygon(ModelPart.Vertex[] p_104362_, float p_104363_, float p_104364_, float p_104365_, float p_104366_, float p_104367_, float p_104368_, boolean p_104369_, Direction p_104370_) {
         this.vertices = p_104362_;
         float f  = 0.0F / p_104367_;
         float f1 = 0.0F / p_104368_;
         p_104362_[0] = p_104362_[0].remap(p_104365_ / p_104367_ - f, p_104364_ / p_104368_ + f1);
         p_104362_[1] = p_104362_[1].remap(p_104363_ / p_104367_ + f, p_104364_ / p_104368_ + f1);
         p_104362_[2] = p_104362_[2].remap(p_104363_ / p_104367_ + f, p_104366_ / p_104368_ - f1);
         p_104362_[3] = p_104362_[3].remap(p_104365_ / p_104367_ - f, p_104366_ / p_104368_ - f1);
         if (p_104369_) {
            int i = p_104362_.length;

            for(int j = 0; j < i / 2; ++j) {
               ModelPart.Vertex ModelVertex = p_104362_[j];
               p_104362_[j] = p_104362_[i - 1 - j];
               p_104362_[i - 1 - j] = ModelVertex;
            }
         }

         this.normal = p_104370_.step();
         if (p_104369_) {
            this.normal.mul(-1.0F, 1.0F, 1.0F);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class Vertex {
      public final Vector3f pos;
      public final float u;
      public final float v;

      public Vertex(float p_104375_, float p_104376_, float p_104377_, float p_104378_, float p_104379_) {
         this(new Vector3f(p_104375_, p_104376_, p_104377_), p_104378_, p_104379_);
      }

      public ModelPart.Vertex remap(float p_104385_, float p_104386_) {
         return new ModelPart.Vertex(this.pos, p_104385_, p_104386_);
      }

      public Vertex(Vector3f pos_, float u_, float v_) { this.pos = pos_; this.u = u_; this.v = v_; }
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface Visitor { void visit(PoseStack.Pose p_171342_, String p_171343_, int p_171344_, ModelPart.Cube p_171345_); }
}