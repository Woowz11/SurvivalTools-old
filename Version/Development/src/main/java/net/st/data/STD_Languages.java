package net.st.data;

import com.mojang.logging.LogUtils;
import net.st.components.STC_TKey;
import net.st.lists.STL_Blocks;
import net.st.lists.STL_Items;
import net.st.objects.STO_Block;
import net.st.objects.STO_Item;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class STD_Languages {
    public static File LangDir;

    private static Map<String, File> LanguagesFiles = new HashMap<>();

    private static final String DefaultSample = "%1 (%2)";

    private static final STC_TKey TKey_Slab   = STC_TKey.RU("Плита"    ).EN("Slab"  );
    private static final STC_TKey TKey_Stairs = STC_TKey.RU("Ступеньки").EN("Stairs");

    public static void Generate(){
        LogUtils.getLogger().info("Генерация перевода...");

        LangDir = STD_Main.CreateFile(new File(STD_Main.MinecraftDir, "lang"));
        STD_Main.RemoveAllFiles(LangDir);

        GenerateLanguage("ru","ru_ru");
        GenerateLanguage("en","en_us");

        for (Map.Entry<String, STO_Item> pair : STL_Items.LIST.entrySet()){
            GenerateTranslateItem(pair.getValue());
        }

        for (Map.Entry<String, STO_Block> pair : STL_Blocks.LIST.entrySet()){
            GenerateTranslateBlock(pair.getValue());
        }

        GenerateAllLanguageFiles();
    }

    /* Конец генерации */
    private static void GenerateAllLanguageFiles(){
        for(Map.Entry<String, File> pair : LanguagesFiles.entrySet()){
            String FileName = pair.getValue().getName();
            String OriginalFileContent = STD_Main.ReadFile(new File(STD_Main.SurvivalToolsAssetsDir,"minecraft/lang/" + FileName));
            int LastNewLineIndex = OriginalFileContent.lastIndexOf('}');
            OriginalFileContent = OriginalFileContent.substring(0, LastNewLineIndex - 2);
            OriginalFileContent += ",\n\n\n\n";
            OriginalFileContent += STD_Main.ReadFile(pair.getValue());
            OriginalFileContent = OriginalFileContent.substring(0, OriginalFileContent.length() - 3);
            OriginalFileContent += "\n}";
            STD_Main.WriteToFile(pair.getValue(),OriginalFileContent);
        }
    }

    /* Создать языковой файл */
    private static void GenerateLanguage(String ID, String LanguageCode){
        File LanguageJson = STD_Main.CreateFile(new File(LangDir, LanguageCode + ".json"));
        LanguagesFiles.put(ID,LanguageJson);
    }

    /* Генерировать перевод из предмета */
    public static void GenerateTranslateItem(STO_Item ItemInfo){
        STC_TKey TKey = ItemInfo.Name;
        AddTranslate(TKey, "item.minecraft." + ItemInfo.ID);
    }

    /* Генерировать перевод из блока */
    public static void GenerateTranslateBlock(STO_Block BlockInfo){
        STC_TKey TKey = BlockInfo.Name;
        String Key = "block.minecraft." + BlockInfo.ID;
        AddTranslate(TKey, Key);

        if(BlockInfo.Blockstate.HasSlab()){
            AddTranslate(TKey.Sample(DefaultSample, TKey_Slab), Key + "_slab");
        }
        if(BlockInfo.Blockstate.HasStairs()){
            AddTranslate(TKey.Sample(DefaultSample, TKey_Stairs), Key + "_stairs");
        }
    }

    /* Добавить перевод из TKey */
    public static void AddTranslate(STC_TKey TKey, String Key){
        String RU = TKey.ru;
        String EN = TKey.en;

        AddTranslate("ru",Key,RU);
        AddTranslate("en",Key,EN);
    }

    /* Добавить перевод */
    public static void AddTranslate(String ID, String Key, String Text){
        if(LanguagesFiles.containsKey(ID)){
            STD_Main.AddToFile(LanguagesFiles.get(ID), "\t\"" + Key + "\": \"" + Text + "\",\n");
        }else{
            LogUtils.getLogger().error("Не получилось добавить перевод [" + Key + "], потому-что языковой файл [" + ID + "] не найден!");
        }
    }
}
