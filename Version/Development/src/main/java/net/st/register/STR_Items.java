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
        for (Map.Entry<String, STO_Item> pair : STL_Items.LIST.entrySet()){
            Register(pair.getKey(),pair.getValue());
        }

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            RegisterB(pair.getKey(),pair.getValue());
        }

        return true;
    }

    static void Register(String ItemID, STO_Item ItemInfo){
        Item.Properties I = new Item.Properties();
        Register_Item(ItemID,ItemInfo,I);
    }

    static void RegisterB(String ItemID, STO_Block BlockItemInfo){
        Item.Properties I = new Item.Properties();
        Register_BlockItem(ItemID,BlockItemInfo,I);

        if(BlockItemInfo.Blockstate.HasSlab()){
            Register_BlockItem(ItemID + "_slab",BlockItemInfo,I);
        }
        if(BlockItemInfo.Blockstate.HasStairs()){
            Register_BlockItem(ItemID + "_stairs",BlockItemInfo,I);
        }
    }

    static private void Register_Item(String ItemID, STO_Item ItemInfo, Item.Properties I){
        if(STL_Items.GetRegistered().containsKey(ItemID)) {
            LogUtils.getLogger().error("Невозможно создать предмет потому-что такой предмет [" + ItemID + "] уже существует!");
        }else{
            Item I_ = Items.registerItem(ItemID, new Item(I));
            I_.FromSurvivalTools = true;
            STL_Items.AddToRegistered(ItemID, I_);
        }
    }

    static private void Register_BlockItem(String ItemID, STO_Block ItemInfo, Item.Properties I){
        if(STL_Items.GetRegistered().containsKey(ItemID)){
            LogUtils.getLogger().error("Невозможно создать блок-предмет потому-что такой блок-предмет [" + ItemID + "] уже существует!");
        }else{
            Item I_ = Items.registerBlock(new BlockItem(STL_Blocks.GetRegistered().get(ItemID), I));
            I_.FromSurvivalTools = true;
            STL_Items.AddToRegistered(ItemID,I_);
        }
    }
}
