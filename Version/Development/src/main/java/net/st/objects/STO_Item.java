package net.st.objects;

import net.st.components.STC_TKey;
import net.st.other.ST_Check;

public class STO_Item extends STO_Object {
    public boolean HasBlockInfo = false;

    public STO_Item(STC_TKey name){
        super(null,ST_Check.N(name,new STC_TKey("Не назначено название предмета!").EN("No item name assigned!")));
    }
    public STO_Item(){
        this(null);
    }

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STO_Item{\n"
                + t +"\tHasBlockInfo(" + HasBlockInfo + ")\n"
                + t +"\tObjectInfo(" + super.toString(t + "\t") + ")\n"
                + t + "}";
    }
}
