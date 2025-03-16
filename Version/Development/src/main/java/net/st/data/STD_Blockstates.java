package net.st.data;

import com.mojang.logging.LogUtils;
import net.st.lists.STL_Blocks;
import net.st.objects.STO_Block;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class STD_Blockstates {
    public static File BlockstatesDir;
    public static void Generate(){
        LogUtils.getLogger().info("Генерация блокстейтов...");

        BlockstatesDir = STD_Main.CreateFile(new File(STD_Main.MinecraftDir, "blockstates"));
        STD_Main.RemoveAllFiles(BlockstatesDir);

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            GenerateBlock(pair.getValue());
        }
    }

    public static void GenerateBlockstate(String FileName ,String Content){
        File BlockstateFile = STD_Main.CreateFile(new File(BlockstatesDir, FileName + ".json"));
        STD_Main.WriteToFile(BlockstateFile,Content);
    }

    public static void GenerateBlock(STO_Block BlockInfo){
        GenerateBlockstate(BlockInfo.ID, Blockstate_One(BlockInfo.ID));

        if(BlockInfo.Blockstate.HasSlab()){
            GenerateBlockstate(BlockInfo.ID + "_slab", Blockstate_Slab(BlockInfo.ID));
        }
        if(BlockInfo.Blockstate.HasStairs()){
            GenerateBlockstate(BlockInfo.ID + "_stairs", Blockstate_Stairs(BlockInfo.ID));
        }
    }

    /* ==================================================================== */

    public static String Blockstate_One(String Model){
        return "{\n" +
                "\t\"variants\": {\n" +
                "\t\t\"\": {\n" +
                "\t\t\t\"model\": \"minecraft:block/generated/" + Model + "\"\n" +
                "\t\t}\n" +
                "\t}\n" +
                "}";
    }

    public static String Blockstate_Slab(String MainBlock){
        return Blockstate_Default(Arrays.asList(
                new BlockstateType("type=top"   ,Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_slab\"",
                        "x","180"
                )),
                new BlockstateType("type=bottom",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_slab\""
                )),
                new BlockstateType("type=right" ,Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_slab_side\"",
                        "y","270"
                )),
                new BlockstateType("type=left"  ,Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_slab_side\"",
                        "y","90"
                )),
                new BlockstateType("type=front" ,Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_slab_side\"",
                        "y","180"
                )),
                new BlockstateType("type=back"  ,Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_slab_side\""
                ))
        ));
    }

    public static String Blockstate_Stairs(String MainBlock){
        return Blockstate_Default(Arrays.asList(
                new BlockstateType("halfside=bottom,facing=north",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\""
                )),
                new BlockstateType("halfside=bottom,facing=east",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "y","90"
                )),
                new BlockstateType("halfside=bottom,facing=south",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "y","180"
                )),
                new BlockstateType("halfside=bottom,facing=west",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "y","270"
                )),
                new BlockstateType("halfside=top,facing=south",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "x","180"
                )),
                new BlockstateType("halfside=top,facing=west",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "x","180",
                        "y","90"
                )),
                new BlockstateType("halfside=top,facing=north",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "x","180",
                        "y","180"
                )),
                new BlockstateType("halfside=top,facing=east",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs\"",
                        "x","180",
                        "y","270"
                )),
                new BlockstateType("halfside=side,facing=south",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs_side\""
                )),
                new BlockstateType("halfside=side,facing=west",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs_side\"",
                        "y","90"
                )),
                new BlockstateType("halfside=side,facing=north",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs_side\"",
                        "y","180"
                )),
                new BlockstateType("halfside=side,facing=east",Map.of(
                        "uvlock","true",
                        "model","\"minecraft:block/generated/" + MainBlock + "_stairs_side\"",
                        "y","270"
                ))
        ));
    }

    public static String Blockstate_Default(List<BlockstateType> BTypes){
        String Result = "{\n" +
                "\t\"variants\": {\n";

        boolean First = true;
        for(BlockstateType BT : BTypes){
            Result += (First?"":",\n") + "\t\t\"" + BT.Name + "\": {\n";

            boolean First2 = true;
            for(Map.Entry<String,String> pair : BT.Values.entrySet()){
                Result += (First2?"":",\n") + "\t\t\t\"" + pair.getKey() + "\": " + pair.getValue();
                First2 = false;
            }

            Result += "\n\t\t}";
            First = false;
        }

        return Result +
                "\n\t}\n" +
                "}";

    }

    public static class BlockstateType{
        public Map<String,String> Values = new HashMap<>();
        public String Name;
        public BlockstateType(String name, Map<String,String> values){
            this.Name = name;
            this.Values = values;
        }
    }
}
