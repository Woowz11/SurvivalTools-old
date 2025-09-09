package net.st.lists;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.st.components.STC_Blockstate;
import net.st.components.STC_TKey;
import net.st.components.STC_Texture;
import net.st.objects.STO_Block;

import java.util.HashMap;
import java.util.Map;

public class STL_Blocks {
    private static final Map<String, Block> REGISTERED = new HashMap<>();
    public static Map<String, STO_Block> LIST = new HashMap<>();

    public static void AddToRegistered(String Key, Block Value){
        REGISTERED.put(Key,Value);
    }

    public static Map<String, Block> GetRegistered(){
        Map<String, Block> Result = new HashMap<>(REGISTERED);
        Result.put("unknown", Blocks.UNKNOWN);
        return Result;
    }

    private static void put(String ID, STO_Block Info){
        Info.ID = ID;
        LIST.put(ID,Info);
    }

    public static void Install() {
        LogUtils.getLogger().info("Загрузка списка [Блоки]");

        put("default", new STO_Block(
                STC_TKey.RU("Обычный блок").EN("Default Block"),
                STC_Texture.Default(),
                new STC_Blockstate(true)
        ));

        put("wip", new STO_Block(
                STC_TKey.RU("В разработке!").EN("WIP!"),
                STC_Texture.SingleTexture("minecraft:block/wip")
        ));

        put("concrete", new STO_Block(
                STC_TKey.RU("Бетон").EN("Concrete"),
                STC_Texture.SingleTexture("minecraft:block/concrete"),
                new STC_Blockstate(true)
        ));
    }
}
