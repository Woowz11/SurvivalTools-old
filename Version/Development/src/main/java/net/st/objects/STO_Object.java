package net.st.objects;

import net.st.components.STC_TKey;
import net.st.components.STC_Texture;
import net.st.other.ST_Check;

public class STO_Object {
    public STC_TKey Name; /* Название объекта */
    public STC_Texture Texture; /* Текстуры объекта */
    public String ID; /* ID объекта */

    public STO_Object(String id, STC_TKey name, STC_Texture texture){
        ID = ST_Check.N(id,"NotSetted");
        Name = ST_Check.N(name,new STC_TKey("Не назначено название!").EN("No name assigned!"));
        Texture = ST_Check.N(texture,new STC_Texture());
    }
    public STO_Object(String id, STC_TKey name){ this(id,name,null); }
    public STO_Object(String id){ this(id,null); }
    public STO_Object(){ this(null); }

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STO_Object{\n"
                + t + "\tID(" + ID + ")\n"
                + t + "\tName(" + Name.toString(t + "\t") + ")\n"
                + t + "\tTexture(" + Texture.toString(t + "\t") + ")\n"
                + t + "}";
    }
}
