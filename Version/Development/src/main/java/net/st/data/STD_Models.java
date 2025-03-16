package net.st.data;

import com.mojang.logging.LogUtils;
import net.st.SurvivalTools;
import net.st.components.STC_Texture;
import net.st.lists.STL_Blocks;
import net.st.lists.STL_Items;
import net.st.objects.STO_Block;
import net.st.objects.STO_Item;

import java.io.File;
import java.util.Map;

public class STD_Models {
    private static String Credit = "\"credit\": \"Auto generated for SurvivalTools " + SurvivalTools.Version + "!\"";

    public static File ModelsDir;
    public static void Generate(){
        LogUtils.getLogger().info("Генерация моделей...");

        ModelsDir = STD_Main.CreateFile(new File(STD_Main.MinecraftDir, "models"));

        GenerateItemsModels();
        GenerateBlocksModels();
    }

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
        GenerateModel(true, ItemInfo.ID, Model_DefaultItem(ItemInfo.Texture.GetMainTexture()));
    }

    /* ==================================================================== */

    public static File BlockDir;
    private static void GenerateBlocksModels(){
        BlockDir = STD_Main.CreateFile(new File(ModelsDir, "block/generated"));
        STD_Main.RemoveAllFiles(BlockDir);

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            GenerateBlockModel(pair.getValue());
        }
    }

    /* Сгенерировать модель для блока */
    private static void GenerateBlockModel(STO_Block BlockInfo){
        GenerateModel(false, BlockInfo.ID, Model_DefaultBlock(BlockInfo.Texture.GetMainTexture()));
        GenerateModel(true, BlockInfo.ID, Model_OnlyParent("minecraft:block/generated/" + BlockInfo.ID));

        if(BlockInfo.Blockstate.HasSlab()){
            GenerateBlockSlabModel(BlockInfo);
        }
        if(BlockInfo.Blockstate.HasStairs()){
            GenerateBlockStairsModel(BlockInfo);
        }
    }

    private static void GenerateBlockSlabModel(STO_Block BlockInfo){
        String SideTexture   = BlockInfo.Texture.GetMainTexture()  ;
        String TopTexture    = BlockInfo.Texture.GetTopTexture()   ;
        String BottomTexture = BlockInfo.Texture.GetBottomTexture();
        GenerateModel(false, BlockInfo.ID + "_slab"     , Model_MoreTexture("minecraft:block/st/slab"     ,Map.of("Side",SideTexture,"Top",TopTexture,"Bottom",BottomTexture)));
        GenerateModel(false, BlockInfo.ID + "_slab_side", Model_MoreTexture("minecraft:block/st/slab_side",Map.of("Side",SideTexture,"Top",TopTexture,"Bottom",BottomTexture)));
        GenerateModel(true , BlockInfo.ID + "_slab"     , Model_OnlyParent("minecraft:block/generated/" + BlockInfo.ID + "_slab"    ));
    }

    private static void GenerateBlockStairsModel(STO_Block BlockInfo){
        String SideTexture   = BlockInfo.Texture.GetMainTexture()  ;
        String TopTexture    = BlockInfo.Texture.GetTopTexture()   ;
        String BottomTexture = BlockInfo.Texture.GetBottomTexture();
        GenerateModel(false, BlockInfo.ID + "_stairs"     , Model_MoreTexture("minecraft:block/st/stairs"     ,Map.of("Side",SideTexture,"Top",TopTexture,"Bottom",BottomTexture)));
        GenerateModel(false, BlockInfo.ID + "_stairs_side", Model_MoreTexture("minecraft:block/st/stairs_side",Map.of("Side",SideTexture,"Top",TopTexture,"Bottom",BottomTexture)));
        GenerateModel(true , BlockInfo.ID + "_stairs"     , Model_OnlyParent("minecraft:block/generated/" + BlockInfo.ID + "_stairs"    ));
    }

    /* ==================================================================== */

    /* Сгенерировать модель блока */
    public static String Model_DefaultBlock(String Texture){
        return Model_OneTexture("minecraft:block/cube_all","all",Texture);
    }

    /* Сгенерировать плоскую модель предмета */
    public static String Model_DefaultItem(String Texture){
        return Model_OneTexture("minecraft:item/generated","layer0",Texture);
    }

    /* Сгенерировать модель с родителем и одной текстурой */
    public static String Model_OneTexture(String Parent, String TextureKey, String Texture){
        return Model_MoreTexture(Parent, Map.of(TextureKey, Texture));
    }

    /* Сгенерировать модель с родителем и несколькими текстурами */
    public static String Model_MoreTexture(String Parent, Map<String, String> Textures){
        String Result = "{\n" +
                "\t" + Credit + ",\n" +
                "\t\"parent\": \"" + Parent + "\",\n" +
                "\t\"textures\": {\n";

        boolean First = true;
        for(Map.Entry<String,String> pair : Textures.entrySet()){
            String TextureKey = pair.getKey();
            String Texture = pair.getValue();
            Result += (First?"":",\n") + "\t\t\"" + TextureKey + "\": \"" + Texture + "\"";
            First = false;
        }

        return Result +
                "\n\t}\n" +
                "}";
    }

    /* Сгенерировать модель только с родителем */
    public static String Model_OnlyParent(String Parent){
        return "{\n" +
                "\t" + Credit + ",\n" +
                "\t\"parent\": \"" + Parent + "\"\n" +
                "}";
    }
}
