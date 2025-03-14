package net.st.register;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.st.lists.STL_Blocks;
import net.st.lists.STL_Items;
import net.st.objects.STO_Block;
import net.st.objects.STO_Item;

import java.util.Map;

public class STR_Items {
    public static boolean RegisterAll(){
        STL_Items.Install();

        for (Map.Entry<String, STO_Item> pair : STL_Items.LIST.entrySet()){
            Register(pair.getKey(),pair.getValue());
        }

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            Register(pair.getKey(),pair.getValue());
        }

        return true;
    }

    static void Register(String ItemID, STO_Item ItemInfo){
        Item.Properties I = new Item.Properties();

        LogUtils.getLogger().info(ItemInfo.toString());
        if(ItemInfo.HasBlockInfo){
            if(STL_Items.REGISTERED.containsKey(ItemID)){
                LogUtils.getLogger().error("Невозможно создать блок-предмет потому-что такой блок-предмет [" + ItemID + "] уже существует!");
            }else{
                LogUtils.getLogger().info(STL_Blocks.REGISTERED.get(ItemID).toString());
                STL_Items.REGISTERED.put(ItemID,Items.registerBlock(new BlockItem(STL_Blocks.REGISTERED.get(ItemID), I)));
            }
        }else {
            if(STL_Items.REGISTERED.containsKey(ItemID)) {
                LogUtils.getLogger().error("Невозможно создать предмет потому-что такой предмет [" + ItemID + "] уже существует!");
            }else{
                STL_Items.REGISTERED.put(ItemID, Items.registerItem(ItemID, new Item(I)));
            }
        }
    }
}
