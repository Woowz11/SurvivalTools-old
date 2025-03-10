package woowz.st.objects;

import woowz.st.components.STC_TKey;
import woowz.st.other.ST_Check;

public class STO_Block extends STO_Item {
    public STO_Block(STC_TKey name){
        super(ST_Check.N(name,new STC_TKey("Не назначено название блока!").EN("No block name assigned!")));
    }
    public STO_Block(){
        this(null);
    }

    public String toString(){
        return "STO_Block{\n" +
                "ItemInfo(" + super.toString() + ")\n"
                + "\n}";
    }
}
