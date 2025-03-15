package net.st.components;

import java.util.ArrayList;
import java.util.List;

public class STC_Blockstate {
    public List<String> Shapes = new ArrayList<>();

    public STC_Blockstate(List<String> shapes){ this.Shapes = shapes; }
    public STC_Blockstate(boolean AllShapes_){ this(AllShapes_ ? Shape_AllShapes() : new ArrayList<>()); }
    public STC_Blockstate(){ this(false); }

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STC_Blockstate{\n"
                + t + "\tShapes(" + Shapes.toString() + ")\n"
                + t + "}";
    }

    public static List<String> Shape_Slab(List<String> S){ S.add("Slab"); return S; }
    public boolean HasSlab(){ return this.Shapes.contains("Slab"); }
    public static List<String> Shape_Stairs(List<String> S){ S.add("Stairs"); return S; }
    public boolean HasStairs(){ return this.Shapes.contains("Stairs"); }

    /* Принять все формы блока */
    public static List<String> Shape_AllShapes(){
        return Shape_Stairs(Shape_Slab(new ArrayList<>()));
    }
}
