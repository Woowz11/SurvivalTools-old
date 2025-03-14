package net.minecraft.util;

public class FastColor {
   public static class ABGR32 {
      public static int alpha(int a) { return a >>> 24; }
      public static int red(int r) { return r & 255; }
      public static int green(int g) { return g >> 8 & 255; }
      public static int blue(int b) { return b >> 16 & 255; }

      public static int transparent(int p_267248_) {
         return p_267248_ & 16777215;
      }

      public static int opaque(int p_268288_) {
         return p_268288_ | -16777216;
      }

      public static int color(int a, int b, int g, int r) {
         return a << 24 | b << 16 | g << 8 | r;
      }

      public static int color(int p_267230_, int p_266708_) {
         return p_267230_ << 24 | p_266708_ & 16777215;
      }
   }

   public static class ARGB32 {
      public static int alpha(int a) { return a >>> 24; }
      public static int red(int r) { return r >> 16 & 255; }
      public static int green(int g) { return g >> 8 & 255; }
      public static int blue(int b) { return b & 255; }

      public static int color(int a, int r, int g, int b) {
         return a << 24 | r << 16 | g << 8 | b;
      }

      public static int multiply(int p_13658_, int p_13659_) {
         return color(alpha(p_13658_) * alpha(p_13659_) / 255, red(p_13658_) * red(p_13659_) / 255, green(p_13658_) * green(p_13659_) / 255, blue(p_13658_) * blue(p_13659_) / 255);
      }

      public static int lerp(float p_270972_, int p_270081_, int p_270150_) {
         int i = Mth.lerpInt(p_270972_, alpha(p_270081_), alpha(p_270150_));
         int j = Mth.lerpInt(p_270972_, red(p_270081_), red(p_270150_));
         int k = Mth.lerpInt(p_270972_, green(p_270081_), green(p_270150_));
         int l = Mth.lerpInt(p_270972_, blue(p_270081_), blue(p_270150_));
         return color(i, j, k, l);
      }
   }
}