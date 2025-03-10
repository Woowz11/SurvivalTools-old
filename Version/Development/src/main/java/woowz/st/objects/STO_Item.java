package woowz.st.objects;

import woowz.st.components.STC_TKey;
import woowz.st.other.ST_Check;

public class STO_Item extends STO_Object {
    public STO_Item(STC_TKey name){
        super(ST_Check.N(name,new STC_TKey("Не назначено название предмета!").EN("No item name assigned!")));
    }
    public STO_Item(){
        this(null);
    }

    public String toString(){
        return "STO_Item{\n" +
                "ObjectInfo(" + super.toString() + ")\n"
                + "}";
    }
}
