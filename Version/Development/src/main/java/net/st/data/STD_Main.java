package net.st.data;

import com.mojang.logging.LogUtils;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.SharedConstants;
import net.st.SurvivalTools;
import net.st.lists.STL_Blocks;
import net.st.lists.STL_Items;
import net.st.objects.STO_Block;
import net.st.objects.STO_Item;
import net.st.objects.STO_Object;

import java.io.*;
import java.nio.file.Files;
import java.util.Map;

import static net.minecraft.client.main.Main.parseArgument;

public class STD_Main {
    public static File MainDir;
    public static File SurvivalToolsAssetsDir;
    public static File GeneratedDir;
    public static File AssetsDir;
    public static File MinecraftDir;
    public static File CacheDir;
    public static void Generate(String[] Arguments){
        SharedConstants.tryDetectVersion();
        OptionParser OP = new OptionParser();
        OptionSpec<File> opt_DataDir = OP.accepts("generatedDataDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));
        OptionSpec<File> opt_SurvivalToolsAssetsDir = OP.accepts("survivaltoolsAssetsDir").withRequiredArg().ofType(File.class);

        OptionSet OS = OP.parse(Arguments);
        MainDir = parseArgument(OS, opt_DataDir);
        SurvivalToolsAssetsDir = parseArgument(OS, opt_SurvivalToolsAssetsDir);
        GeneratedDir = CreateFile(new File(MainDir,"Generated"));
        AssetsDir = CreateFile(new File(GeneratedDir,"assets"));
        MinecraftDir = CreateFile(new File(AssetsDir, "minecraft"));
        CacheDir = CreateFile(new File(MainDir, "Cache"));

        SurvivalTools.StartMinecraft();

        LogUtils.getLogger().info("Начало генерации ресурсов SurvivalTools...");

        CreateListCacheAll();

        STD_Languages.Generate();
        STD_Models.Generate();
        STD_Blockstates.Generate();

        LogUtils.getLogger().info("Генерация завершена!");
    }

    public static <STOOBJECT extends STO_Object> void CreateListCache(String ListCacheFileName, Map<String, STOOBJECT> LIST){
        File ListCacheFile = CreateFile(new File(CacheDir, ListCacheFileName + ".txt"));
        String Content = "";

        for(Map.Entry<String, STOOBJECT> pair : LIST.entrySet()){
            Content += "\"" + pair.getKey() + "\":\n" + pair.getValue().toString()+"\n--------------------------------------------------------------------------\n\n";
        }

        WriteToFile(ListCacheFile, Content);
    }

    public static void CreateListCacheAll(){
        LogUtils.getLogger().info("Начало генерации кеша...");
        RemoveAllFiles(CacheDir);

        CreateListCache("Blocks", STL_Blocks.LIST);
        CreateListCache("Items", STL_Items.LIST);
    }

    /* Создания файла или папки */
    public static File CreateFile(File FileOrDir){
        try{
            if(!FileOrDir.exists()){
                if(FileOrDir.getPath().contains(".")) {
                    if(FileOrDir.getParentFile()!=null) {
                        FileOrDir.getParentFile().mkdirs();
                    }
                    FileOrDir.createNewFile();
                }else{
                    FileOrDir.mkdirs();
                }
            }else{
                if(FileOrDir.getPath().contains(".")){
                    WriteToFile(FileOrDir,"");
                }
            }
        } catch (IOException e){
            LogUtils.getLogger().error("Не получилось создать файл [" + FileOrDir.getAbsolutePath() + "]!", e);
        }
        return FileOrDir;
    }

    /* Записать в файл */
    public static void WriteToFile(File File_, String Content){
        try(FileWriter writer = new FileWriter(File_)){
            writer.write(Content);
        }catch (IOException e){
            LogUtils.getLogger().error("Не получилось записать в файл [" + File_.getAbsolutePath() + "]!", e);
        }
    }

    /* Записать в конце файла */
    public static void AddToFile(File File_, String AddThat){
        try(FileWriter writer = new FileWriter(File_, true)){
            writer.write(AddThat);
        }catch (IOException e){
            LogUtils.getLogger().error("Не получилось добавить в файл [" + File_.getAbsolutePath() + "]!", e);
        }
    }

    /* Удалить все файлы по пути */
    public static void RemoveAllFiles(File Dir){
        if(Dir.exists()){
            File[] files = Dir.listFiles();
            if(files != null) {
                for (File f : files) {
                    if(f.getPath().contains(".")){
                        if(!f.delete()) {
                            LogUtils.getLogger().error("Не удалось удалить файл [" + f.getAbsolutePath() + "]!");
                        }
                    }else{
                        RemoveAllFiles(f);
                    }
                }
            }
        }
    }

    /* Прочитать файл */
    public static String ReadFile(File File_){
        if(File_.exists()) {
            if(File_.getPath().contains(".")) {
                StringBuilder SB = new StringBuilder();
                try (BufferedReader BR = new BufferedReader(new FileReader(File_))) {
                    String line;
                    while ((line = BR.readLine()) != null) {
                        SB.append(line).append(System.lineSeparator());
                    }
                } catch (IOException e) {
                    LogUtils.getLogger().error("Не получилось прочитать файл [" + File_.getAbsolutePath() + "]!", e);
                }
                return SB.toString();
            }else{
                LogUtils.getLogger().error("Не получилось прочитать файл [" + File_.getAbsolutePath() + "], потому-что файл является папкой!");
            }
        }else{
            LogUtils.getLogger().error("Не получилось прочитать файл [" + File_.getAbsolutePath() + "], потому-что не найден!");
        }
        return "";
    }
}
