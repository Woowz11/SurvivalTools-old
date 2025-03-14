package net.minecraft.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum CameraType {
   FIRST_PERSON        (1, false),
   FIRST_PERSON_DEFAULT(2, false),
   THIRD_PERSON_BACK   (0, false),
   THIRD_PERSON_FRONT  (0, true);

   private static final CameraType[] VALUES = values();
   private final int firstPerson;
   private final boolean mirrored;

   private CameraType(int FirstPerson, boolean Mirrored) { this.firstPerson = FirstPerson; this.mirrored = Mirrored; }
   public boolean isFirstPerson() { return this.firstPerson > 0; }
   public boolean isFirstPersonWithBody() { return this.firstPerson == 1; }
   public boolean isFirstPersonDefault() { return this.firstPerson == 2; }
   public boolean isMirrored() { return this.mirrored; }
   public CameraType cycle() { return VALUES[(this.ordinal() + 1) % VALUES.length]; }
}