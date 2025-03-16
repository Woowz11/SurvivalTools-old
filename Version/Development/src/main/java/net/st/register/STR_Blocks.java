package net.st.register;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.st.lists.STL_Blocks;
import net.st.objects.STO_Block;

import java.util.Map;

public class STR_Blocks {
    public static boolean RegisterAll(){
        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            Register(pair.getKey(),pair.getValue());
        }

        return true;
    }

    public static void Register(String BlockID, STO_Block BlockInfo){
        BlockBehaviour.Properties B = BlockBehaviour.Properties.of();

        Register_Block(BlockID,BlockInfo,B);

        if(BlockInfo.Blockstate.HasSlab()){
            Register_SlabBlock(BlockID,BlockInfo,B);
        }
        if(BlockInfo.Blockstate.HasStairs()){
            Register_StairsBlock(BlockID,BlockInfo,B);
        }
    }

    static private void Register_Block(String BlockID, STO_Block BlockInfo, BlockBehaviour.Properties B){
        if(STL_Blocks.GetRegistered().containsKey(BlockID)) {
            LogUtils.getLogger().error("Невозможно создать блок потому-что такой блок [" + BlockID + "] уже существует!");
        }else{
            Block B_ = Blocks.register(BlockID, new Block(B));
            B_.FromSurvivalTools = true;
            STL_Blocks.AddToRegistered(BlockID, B_);
        }
    }

    static private void Register_SlabBlock(String BlockID, STO_Block BlockInfo, BlockBehaviour.Properties B){
        BlockID += "_slab";
        if(STL_Blocks.GetRegistered().containsKey(BlockID)) {
            LogUtils.getLogger().error("Невозможно создать блок плиту потому-что такой блок [" + BlockID + "] уже существует!");
        }else{
            Block B_ = Blocks.register(BlockID, new SlabBlock(B));
            B_.FromSurvivalTools = true;
            STL_Blocks.AddToRegistered(BlockID, B_);
        }
    }

    static private void Register_StairsBlock(String BlockID, STO_Block BlockInfo, BlockBehaviour.Properties B){
        String BlockID_Original = BlockID;
        BlockID += "_stairs";
        if(STL_Blocks.GetRegistered().containsKey(BlockID)) {
            LogUtils.getLogger().error("Невозможно создать блок ступеньки потому-что такой блок [" + BlockID + "] уже существует!");
        }else{
            Block B_ = Blocks.register(BlockID, new StairBlock(STL_Blocks.GetRegistered().get(BlockID_Original).defaultBlockState() ,B));
            B_.FromSurvivalTools = true;
            STL_Blocks.AddToRegistered(BlockID, B_);
        }
    }
}
