package net.st.components;

import java.util.*;

public class STC_Texture {
    public Map<String, List<String>> Textures = new HashMap<>();
    public static String UnknownTexture  = "minecraft:block_and_item/unknown" ;
    public static String DefaultTexture  = "minecraft:block_and_item/default" ;
    public static String DefaultTexture2 = "minecraft:block_and_item/default2";
    public static String DefaultTexture3 = "minecraft:block_and_item/default3";

    public STC_Texture(Map<String, List<String>> Textures_){ this.Textures = Textures_; }
    public STC_Texture(String MainTexture){ this.Textures = AddMainTexture(MainTexture); }
    public STC_Texture(boolean ThatDefaultTexture){
        if(ThatDefaultTexture){
            AddMainTexture(DefaultTexture);
            AddColumnTexture(DefaultTexture2,DefaultTexture3);
        }else{
            this.Textures = AddMainTexture(UnknownTexture);
        }

    }
    public STC_Texture(){
        this(false);
    }

    public static STC_Texture Default(){ return new STC_Texture(true); }
    public static STC_Texture SingleTexture(String Texture){return new STC_Texture(Texture);}

    public String toString(){ return toString(""); }
    public String toString(String t){
        return "STC_Texture{\n"
                + t +"\tTextures(" + Textures.toString() + ")\n"
                + t + "}";
    }

    public String GetTexture(String Key, String IfNotFoundTexture){
        if(this.Textures.containsKey(Key)){
            if(!this.Textures.get(Key).isEmpty()){
                return this.Textures.get(Key).get(0);
            }
        }
        return IfNotFoundTexture;
    }
    public String GetTexture(String Key){
        return GetTexture(Key,UnknownTexture);
    }

    /* Добавить главную текстуру */
    public Map<String, List<String>> AddMainTexture(String Texture){
        this.Textures.put("Main",Texture_SingleTexture(Texture));
        return this.Textures;
    }
    public String GetMainTexture(){
        return GetTexture("Main");
    }

    /* Добавить верхнюю и нижнюю текстуру */
    public Map<String, List<String>> AddColumnTexture(String TextureTop, String TextureBottom){
        this.Textures.put("Top",Texture_SingleTexture(TextureTop));
        this.Textures.put("Bottom",Texture_SingleTexture(TextureBottom));
        return this.Textures;
    }
    public String GetTopTexture(){
        return GetTexture("Top", GetMainTexture());
    }
    public String GetBottomTexture(){
        return GetTexture("Bottom", GetMainTexture());
    }

    /* Создать массив текстур с одной текстурой */
    public List<String> Texture_SingleTexture(String Texture){
        return Collections.singletonList(Texture);
    }
}
