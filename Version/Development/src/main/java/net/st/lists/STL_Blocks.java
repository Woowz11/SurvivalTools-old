package net.st.lists;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.st.components.STC_TKey;
import net.st.objects.STO_Block;

import java.util.HashMap;
import java.util.Map;

public class STL_Blocks {
    public static Map<String, Block> REGISTERED = new HashMap<>();
    public static Map<String, STO_Block> LIST = new HashMap<>();

    private static void put(String ID, STO_Block Info){
        Info.ID = ID;
        LIST.put(ID,Info);
    }

    public static void Install() {
        LogUtils.getLogger().info("Загрузка списка [Предметы]");

        put("unknown_block", new STO_Block(STC_TKey.RU("Неизвестный блок").EN("Unknown Block")));
    }
}
