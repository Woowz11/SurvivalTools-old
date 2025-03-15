package net.st.objects;

import net.st.components.STC_Blockstate;
import net.st.components.STC_TKey;
import net.st.components.STC_Texture;
import net.st.other.ST_Check;

public class STO_Block extends STO_Item {
    public STC_Blockstate Blockstate;

    public STO_Block(STC_TKey name, STC_Texture texture, STC_Blockstate blockstate){
        super(ST_Check.N(name,new STC_TKey("Не назначено название блока!").EN("No block name assigned!")), texture);
        this.HasBlockInfo = true;
        this.Blockstate = ST_Check.N(blockstate,new STC_Blockstate());
    }
    public STO_Block(STC_TKey name,STC_Texture texture){ this(name,texture,null); }
    public STO_Block(STC_TKey name){ this(name,null); }
    public STO_Block(){ this(null); }

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STO_Block{\n"
                + t + "\tBlockstate(" + Blockstate.toString(t + "\t") + ")\n"
                + t + "\tItemInfo(" + super.toString(t + "\t") + ")\n"
                + t + "}";
    }
}
