package net.st.lists;

import net.minecraft.world.item.Item;
import net.st.components.STC_TKey;
import net.st.objects.STO_Item;

import java.util.HashMap;
import java.util.Map;

public class STL_Items {
    public static Map<String, Item> REGISTERED = new HashMap<>();
    public static Map<String, STO_Item> LIST = new HashMap<>();

    private static void put(String ID, STO_Item Info){
        Info.ID = ID;
        LIST.put(ID,Info);
    }

    public static void Install() {
        put("unknown", new STO_Item(STC_TKey.RU("Неизвестный предмет").EN("Unknown Item")));
    }
}
