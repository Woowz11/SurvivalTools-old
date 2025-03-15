package net.st.lists;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.st.components.STC_TKey;
import net.st.components.STC_Texture;
import net.st.objects.STO_Item;

import java.util.HashMap;
import java.util.Map;

public class STL_Items {
    private static final Map<String, Item> REGISTERED = new HashMap<>();
    public static Map<String, STO_Item> LIST = new HashMap<>();

    public static void AddToRegistered(String Key, Item Value){
        REGISTERED.put(Key,Value);
    }

    public static Map<String, Item> GetRegistered(){
        Map<String, Item> Result = new HashMap<>(REGISTERED);
        Result.put("unknown", Items.UNKNOWN);
        return Result;
    }

    private static void put(String ID, STO_Item Info){
        Info.ID = ID;
        LIST.put(ID,Info);
    }

    public static void Install() {
        LogUtils.getLogger().info("Загрузка списка [Предметы]");

        put("default_item", new STO_Item(
                STC_TKey.RU("Обычный предмет").EN("Default Item"),
                STC_Texture.Default()
        ));
    }
}
