package net.minecraft.world.entity.ai.attributes;

public class Attribute {
   public static final int MAX_NAME_LENGTH = 64;
   private final double defaultValue;
   private boolean syncable;
   private final String descriptionId;

   protected Attribute(String Description, double Value) {
      this.defaultValue = Value;
      this.descriptionId = Description;
   }

   public double getDefaultValue() {
      return this.defaultValue;
   }

   public boolean isClientSyncable() {
      return this.syncable;
   }

   public Attribute setSyncable(boolean p_22085_) {
      this.syncable = p_22085_;
      return this;
   }

   public double sanitizeValue(double p_22083_) {
      return p_22083_;
   }

   public String getDescriptionId() {
      return this.descriptionId;
   }
}