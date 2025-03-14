package net.st.data;

import com.mojang.logging.LogUtils;
import net.st.lists.STL_Blocks;
import net.st.lists.STL_Items;
import net.st.objects.STO_Block;
import net.st.objects.STO_Item;

import java.io.File;
import java.util.Map;

public class STD_Models {
    public static File ModelsDir;
    public static void Generate(){
        LogUtils.getLogger().info("Генерация моделей...");

        ModelsDir = STD_Main.CreateFile(new File(STD_Main.MinecraftDir, "models"));

        GenerateItemsModels();
        GenerateBlocksModels();
    }

    public static String UnknownTexture = "minecraft:block_and_item/unknown";

    private static void GenerateModel(boolean ThatItem, String FileName, String Model){
        File ModelFile = STD_Main.CreateFile(new File(ThatItem ? ItemDir : BlockDir, FileName + ".json"));
        STD_Main.WriteToFile(ModelFile,Model);
    }

    /* ==================================================================== */

    public static File ItemDir;
    private static void GenerateItemsModels(){
        ItemDir = STD_Main.CreateFile(new File(ModelsDir, "item"));
        STD_Main.RemoveAllFiles(ItemDir);

        for (Map.Entry<String, STO_Item> pair : STL_Items.LIST.entrySet()){
            GenerateItemModel(pair.getValue());
        }
    }

    /* Сгенерировать модель для предмета */
    private static void GenerateItemModel(STO_Item ItemInfo){
        GenerateModel(true, ItemInfo.ID, Model_DefaultItem(UnknownTexture));
    }

    /* ==================================================================== */

    public static File BlockDir;
    private static void GenerateBlocksModels(){
        BlockDir = STD_Main.CreateFile(new File(ModelsDir, "block"));
        STD_Main.RemoveAllFiles(BlockDir);

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            GenerateBlockModel(pair.getValue());
        }
    }

    /* Сгенерировать модель для блока */
    private static void GenerateBlockModel(STO_Block BlockInfo){
        GenerateModel(false, BlockInfo.ID, Model_DefaultBlock(UnknownTexture));
        GenerateModel(true, BlockInfo.ID, Model_DefaultBlockItem(BlockInfo.ID));
    }

    /* ==================================================================== */

    /* Сгенерировать модель блока */
    public static String Model_DefaultBlock(String Texture){
        return Model_OneTexture("minecraft:block/cube_all","all",Texture);
    }

    /* Сгенерировать модель предмета для блока */
    public static String Model_DefaultBlockItem(String BlockModelName){
        return Model_OnlyParent("minecraft:block/" + BlockModelName);
    }

    /* Сгенерировать плоскую модель предмета */
    public static String Model_DefaultItem(String Texture){
        return Model_OneTexture("minecraft:item/generated","layer0",Texture);
    }

    /* Сгенерировать модель с родителем и одной текстурой */
    public static String Model_OneTexture(String Parent, String TextureKey, String Texture){
        return "{\n" +
                "\t\"parent\": \"" + Parent + "\",\n" +
                "\t\"textures\": {\n" +
                "\t\t\"" + TextureKey + "\": \"" + Texture + "\"\n" +
                "\t}\n" +
                "}";
    }

    /* Сгенерировать модель только с родителем */
    public static String Model_OnlyParent(String Parent){
        return "{\n" +
                "\t\"parent\": \"" + Parent + "\"\n" +
                "}";
    }
}
