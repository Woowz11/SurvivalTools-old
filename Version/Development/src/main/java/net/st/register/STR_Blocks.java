package net.st.register;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.st.lists.STL_Blocks;
import net.st.objects.STO_Block;

import java.util.Map;

public class STR_Blocks {
    public static boolean RegisterAll(){
        STL_Blocks.Install();

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            Register(pair.getKey(),pair.getValue());
        }

        return true;
    }

    static void Register(String BlockID, STO_Block BlockInfo){
        BlockBehaviour.Properties B = BlockBehaviour.Properties.of();

        Register_Block(BlockID,BlockInfo,B);
    }

    static private void Register_Block(String BlockID,STO_Block BlockInfo,BlockBehaviour.Properties B){
        if(STL_Blocks.REGISTERED.containsKey(BlockID)) {
            LogUtils.getLogger().error("Невозможно создать блок потому-что такой блок [" + BlockID + "] уже существует!");
        }else{
            Block B_ = Blocks.register(BlockID, new Block(B));
            B_.FromSurvivalTools = true;
            STL_Blocks.REGISTERED.put(BlockID, B_);
        }
    }
}
