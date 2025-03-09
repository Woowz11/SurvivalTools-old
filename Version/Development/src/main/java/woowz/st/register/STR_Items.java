package woowz.st.register;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import woowz.st.lists.STL_Items;
import woowz.st.objects.STO_Item;

import java.util.Map;

public class STR_Items {
    public static boolean RegisterAll(){
        STL_Items.Install();

        for (Map.Entry<String, STO_Item> pair : STL_Items.LIST.entrySet()){
            Register(pair.getKey(),pair.getValue());
        }

        return true;
    }

    static void Register(String ItemID, STO_Item ItemInfo){
        Item I = new Item(new Item.Properties());
        Items.registerItem(ItemID, I);
    }
}
