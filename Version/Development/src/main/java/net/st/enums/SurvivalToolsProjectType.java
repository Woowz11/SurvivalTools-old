package net.st.enums;

import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

import javax.annotation.Nullable;
import java.util.function.IntFunction;

public enum SurvivalToolsProjectType implements StringRepresentable {
    NOTSELECTED   (0,"NotSelected"   ), /* Не выбрано */
    EXTRABACKROOMS(1,"ExtraBackrooms"), /* Выживание в Backrooms */
    WVIRUS        (2,"WVirus"        ); /* Выживание в мире зомби апокалепсиса */

    public static final StringRepresentable.EnumCodec<SurvivalToolsProjectType> CODEC = StringRepresentable.fromEnum(SurvivalToolsProjectType::values);
    private static final IntFunction<SurvivalToolsProjectType> BY_ID = ByIdMap.continuous(SurvivalToolsProjectType::getId, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    private final int id;
    private final String name;
    private SurvivalToolsProjectType(int ID, String Name) {
        this.id = ID;
        this.name = Name;
    }

    public int getId()                                                   { return this.id; }
    public static SurvivalToolsProjectType byId(int ID)                  { return BY_ID.apply(ID); }
    public String getName()                                              { return this.name; }
    @Nullable public static SurvivalToolsProjectType byName(String Name) { return CODEC.byName(Name); }
    public String getSerializedName()                                    { return this.getName(); }
}
