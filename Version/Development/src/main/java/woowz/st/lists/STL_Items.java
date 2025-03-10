package woowz.st.lists;

import woowz.st.components.STC_TKey;
import woowz.st.objects.STO_Item;

import java.util.HashMap;
import java.util.Map;

public class STL_Items {
    public static Map<String, STO_Item> LIST = new HashMap<>();

    public static void Install() {
        LIST.put("unknown", new STO_Item(STC_TKey.RU("Неизвестный предмет").EN("Unknown Item")));

        CacheLists.CacheList("Items",LIST,STO_Item.class);
    }
}
