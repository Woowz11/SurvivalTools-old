package com.mojang.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Vec3i;
import net.minecraft.util.FastColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

@OnlyIn(Dist.CLIENT)
public interface VertexConsumer {
   VertexConsumer vertex(double x, double y, double z);

   VertexConsumer color(int r, int g, int b, int a);

   VertexConsumer uv(float x, float y);

   VertexConsumer overlayCoords(int x, int y);

   VertexConsumer uv2(int x, int y);

   VertexConsumer normal(float x, float y, float z);

   void endVertex();

   default void vertex(float x, float y, float z, float r, float g, float b, float a, float uvx, float uvy, int OverlayCoords, int UV2, float nx, float ny, float nz) {
      this.vertex((double)x, (double)y, (double)z);
      this.color(r, g, b, a);
      this.uv(uvx, uvy);
      this.overlayCoords(OverlayCoords);
      this.uv2(UV2);
      this.normal(nx, ny, nz);
      this.endVertex();
   }

   void defaultColor(int r, int g, int b, int a);

   void unsetDefaultColor();

   default VertexConsumer color(float r, float g, float b, float a) {
      return this.color((int)(r * 255), (int)(g * 255), (int)(b * 255), (int)(a * 255));
   }

   default VertexConsumer color(int Color) {
      return this.color(FastColor.ARGB32.red(Color), FastColor.ARGB32.green(Color), FastColor.ARGB32.blue(Color), FastColor.ARGB32.alpha(Color));
   }

   default VertexConsumer uv2(int p_85970_) {
      return this.uv2(p_85970_ & '\uffff', p_85970_ >> 16 & '\uffff');
   }

   default VertexConsumer overlayCoords(int p_86009_) {
      return this.overlayCoords(p_86009_ & '\uffff', p_86009_ >> 16 & '\uffff');
   }

   default void putBulkData(PoseStack.Pose p_85988_, BakedQuad p_85989_, float p_85990_, float p_85991_, float p_85992_, int p_85993_, int p_85994_) {
      this.putBulkData(p_85988_, p_85989_, new float[]{1.0F, 1.0F, 1.0F, 1.0F}, p_85990_, p_85991_, p_85992_, new int[]{p_85993_, p_85993_, p_85993_, p_85993_}, p_85994_, false);
   }

   default void putBulkData(PoseStack.Pose p_85996_, BakedQuad p_85997_, float[] p_85998_, float p_85999_, float p_86000_, float p_86001_, int[] p_86002_, int p_86003_, boolean p_86004_) {
      float[] afloat = new float[]{p_85998_[0], p_85998_[1], p_85998_[2], p_85998_[3]};
      int[] aint = new int[]{p_86002_[0], p_86002_[1], p_86002_[2], p_86002_[3]};
      int[] aint1 = p_85997_.getVertices();
      Vec3i vec3i = p_85997_.getDirection().getNormal();
      Matrix4f matrix4f = p_85996_.pose();
      Vector3f vector3f = p_85996_.normal().transform(new Vector3f((float)vec3i.getX(), (float)vec3i.getY(), (float)vec3i.getZ()));
      int i = 8;
      int j = aint1.length / 8;

      try (MemoryStack memorystack = MemoryStack.stackPush()) {
         ByteBuffer bytebuffer = memorystack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
         IntBuffer intbuffer = bytebuffer.asIntBuffer();

         for(int k = 0; k < j; ++k) {
            intbuffer.clear();
            intbuffer.put(aint1, k * 8, 8);
            float f = bytebuffer.getFloat(0);
            float f1 = bytebuffer.getFloat(4);
            float f2 = bytebuffer.getFloat(8);
            float f3;
            float f4;
            float f5;
            if (p_86004_) {
               float f6 = (float)(bytebuffer.get(12) & 255) / 255.0F;
               float f7 = (float)(bytebuffer.get(13) & 255) / 255.0F;
               float f8 = (float)(bytebuffer.get(14) & 255) / 255.0F;
               f3 = f6 * afloat[k] * p_85999_;
               f4 = f7 * afloat[k] * p_86000_;
               f5 = f8 * afloat[k] * p_86001_;
            } else {
               f3 = afloat[k] * p_85999_;
               f4 = afloat[k] * p_86000_;
               f5 = afloat[k] * p_86001_;
            }

            int l = aint[k];
            float f9 = bytebuffer.getFloat(16);
            float f10 = bytebuffer.getFloat(20);
            Vector4f vector4f = matrix4f.transform(new Vector4f(f, f1, f2, 1.0F));
            this.vertex(vector4f.x(), vector4f.y(), vector4f.z(), f3, f4, f5, 1.0F, f9, f10, p_86003_, l, vector3f.x(), vector3f.y(), vector3f.z());
         }
      }

   }

   default VertexConsumer vertex(Matrix4f Mat, float x, float y, float z) {
      Vector4f vector4f = Mat.transform(new Vector4f(x, y, z, 1.0F));
      return this.vertex((double)vector4f.x(), (double)vector4f.y(), (double)vector4f.z());
   }

   default VertexConsumer normal(Matrix3f Mat, float x, float y, float z) {
      Vector3f vector3f = Mat.transform(new Vector3f(x, y, z));
      return this.normal(vector3f.x(), vector3f.y(), vector3f.z());
   }
}