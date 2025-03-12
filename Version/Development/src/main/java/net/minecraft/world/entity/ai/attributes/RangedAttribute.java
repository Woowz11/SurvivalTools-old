package net.minecraft.world.entity.ai.attributes;

import net.minecraft.util.Mth;

public class RangedAttribute extends Attribute {
   private final double minValue;
   private final double maxValue;

   public RangedAttribute(String Description, double DefaultValue, double MinValue, double MaxValue) {
      super(Description, DefaultValue);
      this.minValue = MinValue;
      this.maxValue = MaxValue;
      if (MinValue > MaxValue) {
         throw new IllegalArgumentException("Минимальное число не может быть больше максимального!");
      } else if (DefaultValue < MinValue) {
         throw new IllegalArgumentException("Дефолтное число не может быть меньше минимального!");
      } else if (DefaultValue > MaxValue) {
         throw new IllegalArgumentException("Дефолтное число не может быть больше максимального!");
      }
   }

   public double getMinValue() { return this.minValue; }
   public double getMaxValue() { return this.maxValue; }

   public double sanitizeValue(double Value) {
      return Double.isNaN(Value) ? this.minValue : Mth.clamp(Value, this.minValue, this.maxValue);
   }
}