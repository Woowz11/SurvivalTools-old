package net.st.data;

import com.mojang.logging.LogUtils;
import net.st.lists.STL_Blocks;
import net.st.objects.STO_Block;

import java.io.File;
import java.util.Map;

public class STD_Blockstates {
    public static File BlockstatesDir;
    public static void Generate(){
        LogUtils.getLogger().info("Генерация блокстейтов...");

        BlockstatesDir = STD_Main.CreateFile(new File(STD_Main.MinecraftDir, "blockstates"));
        STD_Main.RemoveAllFiles(BlockstatesDir);

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            GenerateBlockstate(pair.getValue());
        }
    }

    public static void GenerateBlockstate(STO_Block BlockInfo){
        String ResultBlockstate = Blockstate_One("minecraft:block/" + BlockInfo.ID);

        File BlockstateFile = STD_Main.CreateFile(new File(BlockstatesDir, BlockInfo.ID + ".json"));
        STD_Main.WriteToFile(BlockstateFile,ResultBlockstate);
    }

    /* ==================================================================== */

    public static String Blockstate_One(String Model){
        return "{\n" +
                "\t\"variants\": {\n" +
                "\t\t\"\": {\n" +
                "\t\t\t\"model\": \"" + Model + "\"\n" +
                "\t\t}\n" +
                "\t}\n" +
                "}";
    }
}
