package net.minecraft.server.packs.repository;

import com.mojang.logging.LogUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.linkfs.LinkFileSystem;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import org.slf4j.Logger;

public class FolderRepositorySource implements RepositorySource {
   static final Logger LOGGER = LogUtils.getLogger();
   private final Path folder;
   private final PackType packType;
   private final PackSource packSource;
   private final DirectoryValidator validator;

   public static List<Path> TempResourcePacks = new ArrayList<>();
   public static void RemoveTempPacks(){
      for(Path TempPack : FolderRepositorySource.TempResourcePacks){
         try {
            Files.deleteIfExists(TempPack);
         } catch (IOException e) {
            LogUtils.getLogger().error("Не получилось удалить временный ресурс пак!",e);
         }
      }
   }

   public FolderRepositorySource(Path p_251796_, PackType p_251664_, PackSource p_250854_, DirectoryValidator p_300828_) {
      this.folder = p_251796_;
      this.packType = p_251664_;
      this.packSource = p_250854_;
      this.validator = p_300828_;
   }

   private static String nameFromPath(Path p_248745_) {
      return p_248745_.getFileName().toString();
   }

   public void loadPacks(Consumer<Pack> p_250965_) {
      try {
         FileUtil.createDirectoriesSafe(this.folder);
         discoverPacks(this.folder, this.validator, false, (p_248243_, p_248244_) -> {
            String s = nameFromPath(p_248243_);
            Pack pack = Pack.readMetaAndCreate("file/" + s, Component.literal(s), false, p_248244_, this.packType, Pack.Position.TOP, this.packSource);
            if (pack != null) {
               p_250965_.accept(pack);
            }

         });
      } catch (IOException ioexception) {
         LOGGER.warn("Failed to list packs in {}", this.folder, ioexception);
      }

   }

   public static void discoverPacks(Path p_248794_, DirectoryValidator p_299329_, boolean p_255987_, BiConsumer<Path, Pack.ResourcesSupplier> p_248580_) throws IOException {
      FolderRepositorySource.FolderPackDetector folderrepositorysource$folderpackdetector = new FolderRepositorySource.FolderPackDetector(p_299329_, p_255987_);

      try (DirectoryStream<Path> directorystream = Files.newDirectoryStream(p_248794_)) {
         for(Path path : directorystream) {
            try {
               List<ForbiddenSymlinkInfo> list = new ArrayList<>();
               Pack.ResourcesSupplier pack$resourcessupplier = folderrepositorysource$folderpackdetector.detectPackResources(path, list);
               if (!list.isEmpty()) {
                  LOGGER.warn("Ignoring potential pack entry: {}", (Object)ContentValidationException.getMessage(path, list));
               } else if (pack$resourcessupplier != null) {
                  p_248580_.accept(path, pack$resourcessupplier);
               } else {
                  LOGGER.info("Found non-pack entry '{}', ignoring", (Object)path);
               }
            } catch (IOException ioexception) {
               LOGGER.warn("Failed to read properties of '{}', ignoring", path, ioexception);
            }
         }
      }

   }

   static class FolderPackDetector extends PackDetector<Pack.ResourcesSupplier> {
      private final boolean isBuiltin;

      protected FolderPackDetector(DirectoryValidator p_301187_, boolean p_300568_) {
         super(p_301187_);
         this.isBuiltin = p_300568_;
      }

      @Nullable
      protected Pack.ResourcesSupplier createZipPack(Path path) {
         FileSystem filesystem = path.getFileSystem();
         if (filesystem != FileSystems.getDefault() && !(filesystem instanceof LinkFileSystem)) {
            Path JarPath = Paths.get(filesystem.toString());
            try {
               FileSystem JarFileSystem = FileSystems.newFileSystem(JarPath, Collections.emptyMap());
               Path ZipInJar = JarFileSystem.getPath(path.toString());
               if(Files.exists(ZipInJar)){
                  Path TempFile = Files.createTempFile(ZipInJar.getFileName().toString(),".zip");
                  Files.copy(ZipInJar, TempFile, StandardCopyOption.REPLACE_EXISTING);
                  File ZipFile = TempFile.toFile();
                  TempResourcePacks.add(TempFile);
                  return new FilePackResources.FileResourcesSupplier(ZipFile, this.isBuiltin);
               }else{
                  throw new FileNotFoundException("Zip файл внутри Jar файла не был найден!");
               }
            } catch (IOException e) {
               FolderRepositorySource.LOGGER.error("Не получается открыть архив ресурс пака: " + (Object)path, e);
            }
            return null;
         } else {
            return new FilePackResources.FileResourcesSupplier(path, this.isBuiltin);
         }
      }

      protected Pack.ResourcesSupplier createDirectoryPack(Path p_300765_) {
         return new PathPackResources.PathResourcesSupplier(p_300765_, this.isBuiltin);
      }
   }
}