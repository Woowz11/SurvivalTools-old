package net.st.data;

import com.mojang.logging.LogUtils;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.SharedConstants;
import net.st.SurvivalTools;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static net.minecraft.client.main.Main.parseArgument;

public class STD_Main {
    public static File MainDir;
    public static File GeneratedDir;
    public static File AssetsDir;
    public static File MinecraftDir;
    public static void Generate(String[] Arguments){
        SharedConstants.tryDetectVersion();
        OptionParser OP = new OptionParser();
        OptionSpec<File> opt_DataDir = OP.accepts("generatedDataDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));

        OptionSet OS = OP.parse(Arguments);
        MainDir = parseArgument(OS, opt_DataDir);
        GeneratedDir = CreateFile(new File(MainDir,"Generated"));
        AssetsDir = CreateFile(new File(GeneratedDir,"assets"));
        MinecraftDir = CreateFile(new File(AssetsDir, "minecraft"));

        SurvivalTools.StartMinecraft();

        LogUtils.getLogger().info("Начало генерации ресурсов SurvivalTools...");

        STD_Languages.Generate();
        STD_Models.Generate();
        STD_Blockstates.Generate();

        LogUtils.getLogger().info("Генерация завершена!");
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
}
