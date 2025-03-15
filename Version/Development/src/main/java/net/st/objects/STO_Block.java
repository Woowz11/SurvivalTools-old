package net.st.objects;

import net.st.components.STC_TKey;
import net.st.components.STC_Texture;
import net.st.other.ST_Check;

public class STO_Block extends STO_Item {
    public STO_Block(STC_TKey name, STC_Texture texture){
        super(ST_Check.N(name,new STC_TKey("Не назначено название блока!").EN("No block name assigned!")), texture);
        this.HasBlockInfo = true;
    }
    public STO_Block(STC_TKey name){ this(name,null); }
    public STO_Block(){ this(null); }

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STO_Block{\n"
                + t + "\tItemInfo(" + super.toString(t + "\t") + ")\n"
                + t + "}";
    }
}
