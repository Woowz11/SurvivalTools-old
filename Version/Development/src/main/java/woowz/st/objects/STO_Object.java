package woowz.st.objects;

import woowz.st.components.STC_TKey;
import woowz.st.other.ST_Check;

public class STO_Object {
    public STC_TKey Name; /* Название объекта */

    public STO_Object(STC_TKey name){
        Name = ST_Check.N(name,new STC_TKey("Не назначено название!").EN("No name assigned!"));
    }
    public STO_Object(){
        this(null);
    }

    public String toString(){
        return "STO_Object{\n" +
                "Name(" + Name.toString() + ")\n"
                + "}";
    }
}
