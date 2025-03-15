package net.st.components;

import java.util.*;

public class STC_Texture {
    public Map<String, List<String>> Textures = new HashMap<>();
    public static String UnknownTexture = "minecraft:block_and_item/unknown";
    public static String DefaultTexture = "minecraft:block_and_item/default";

    public STC_Texture(Map<String, List<String>> Textures_){ this.Textures = Textures_; }
    public STC_Texture(String MainTexture){ this.Textures = AddMainTexture(MainTexture); }
    public STC_Texture(boolean ThatDefaultTexture){ this(ThatDefaultTexture ? DefaultTexture : UnknownTexture); }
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

    /* Добавить главную текстуру */
    public Map<String, List<String>> AddMainTexture(String Texture){
        this.Textures.put("Main",Texture_SingleTexture(Texture));
        return this.Textures;
    }
    public String GetMainTexture(){
        if(this.Textures.containsKey("Main")){
            if(!this.Textures.get("Main").isEmpty()){
                return this.Textures.get("Main").get(0);
            }
        }
        return UnknownTexture;
    }

    /* Создать массив текстур с одной текстурой */
    public List<String> Texture_SingleTexture(String Texture){
        return Collections.singletonList(Texture);
    }
}
