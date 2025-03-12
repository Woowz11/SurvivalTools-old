package net.minecraft.client.model.geom.builders;

import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public final class CubeDefinition {
   @Nullable
   private final String comment;
   private final Vector3f origin;
   private final Vector3f dimensions;
   private final CubeDeformation grow;
   private final boolean mirror;
   private final UVPair texCoord;
   private final UVPair texScale;
   private final Set<Direction> visibleFaces;

   protected CubeDefinition(@Nullable String CubeName, float TexCoords_x, float TexCoords_y, float Position_x, float Position_y, float Position_z, float Size_x, float Size_y, float Size_z, CubeDeformation p_272818_, boolean p_273585_, float p_272829_, float p_273119_, Set<Direction> p_273201_) {
      this.comment = CubeName;
      this.texCoord = new UVPair(TexCoords_x, TexCoords_y);
      this.origin = new Vector3f(Position_x, Position_y, Position_z);
      this.dimensions = new Vector3f(Size_x, Size_y, Size_z);
      this.grow = p_272818_;
      this.mirror = p_273585_;
      this.texScale = new UVPair(p_272829_, p_273119_);
      this.visibleFaces = p_273201_;
   }

   public ModelPart.Cube bake(int p_171456_, int p_171457_) {
      return new ModelPart.Cube((int)this.texCoord.u(), (int)this.texCoord.v(), this.origin.x(), this.origin.y(), this.origin.z(), this.dimensions.x(), this.dimensions.y(), this.dimensions.z(), this.grow.growX, this.grow.growY, this.grow.growZ, this.mirror, (float)p_171456_ * this.texScale.u(), (float)p_171457_ * this.texScale.v(), this.visibleFaces);
   }
}