package net.minecraft.client.model.geom.builders;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CubeListBuilder {
   private static final Set<Direction> ALL_VISIBLE = EnumSet.allOf(Direction.class);
   private final List<CubeDefinition> cubes = Lists.newArrayList();
   private int xTexOffs;
   private int yTexOffs;
   private boolean mirror;

   public CubeListBuilder texOffs(int x, int y) {
      this.xTexOffs = x;
      this.yTexOffs = y;
      return this;
   }

   public CubeListBuilder mirror() { return this.mirror(true); }

   public CubeListBuilder mirror(boolean p_171556_) { this.mirror = p_171556_; return this; }

   public CubeListBuilder addBox(String p_171545_, float PosX, float PosY, float PosZ, int SizeX, int SizeY, int SizeZ, CubeDeformation p_171552_, int p_171553_, int p_171554_) {
      this.texOffs(p_171553_, p_171554_);
      this.cubes.add(new CubeDefinition(p_171545_, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, (float)SizeX, (float)SizeY, (float)SizeZ, p_171552_, this.mirror, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(String p_171535_, float PosX, float PosY, float PosZ, int SizeX, int SizeY, int SizeZ, int p_171542_, int p_171543_) {
      this.texOffs(p_171542_, p_171543_);
      this.cubes.add(new CubeDefinition(p_171535_, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, (float)SizeX, (float)SizeY, (float)SizeZ, CubeDeformation.NONE, this.mirror, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(float p_171482_, float PosX, float PosY, float PosZ, float SizeX, float SizeY) {
      this.cubes.add(new CubeDefinition((String)null, (float)this.xTexOffs, (float)this.yTexOffs, p_171482_, PosX, PosY, PosZ, SizeX, SizeY, CubeDeformation.NONE, this.mirror, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(float PosX, float PosY, float PosZ, float SizeX, float SizeY, float SizeZ, Set<Direction> p_273277_) {
      this.cubes.add(new CubeDefinition((String)null, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, SizeX, SizeY, SizeZ, CubeDeformation.NONE, this.mirror, 1.0F, 1.0F, p_273277_));
      return this;
   }

   public CubeListBuilder addBox(String p_171518_, float PosX, float PosY, float PosZ, float SizeX, float SizeY, float SizeZ) {
      this.cubes.add(new CubeDefinition(p_171518_, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, SizeX, SizeY, SizeZ, CubeDeformation.NONE, this.mirror, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(String p_171526_, float PosX, float PosY, float PosZ, float SizeX, float SizeY, float SizeZ, CubeDeformation p_171533_) {
      this.cubes.add(new CubeDefinition(p_171526_, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, SizeX, SizeY, SizeZ, p_171533_, this.mirror, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(float PosX, float PosY, float PosZ, float SizeX, float SizeY, float SizeZ, boolean p_171513_) {
      this.cubes.add(new CubeDefinition((String)null, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, SizeX, SizeY, SizeZ, CubeDeformation.NONE, p_171513_, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(float PosX, float PosY, float PosZ, float SizeX, float SizeY, float SizeZ, CubeDeformation p_171503_, float p_171504_, float p_171505_) {
      this.cubes.add(new CubeDefinition((String)null, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, SizeX, SizeY, SizeZ, p_171503_, this.mirror, p_171504_, p_171505_, ALL_VISIBLE));
      return this;
   }

   public CubeListBuilder addBox(float PosX, float PosY, float PosZ, float SizeX, float SizeY, float SizeZ, CubeDeformation CubeDef) {
      this.cubes.add(new CubeDefinition((String)null, (float)this.xTexOffs, (float)this.yTexOffs, PosX, PosY, PosZ, SizeX, SizeY, SizeZ, CubeDef, this.mirror, 1.0F, 1.0F, ALL_VISIBLE));
      return this;
   }

   public List<CubeDefinition> getCubes() { return ImmutableList.copyOf(this.cubes); }
   public static CubeListBuilder create() { return new CubeListBuilder(); }
}