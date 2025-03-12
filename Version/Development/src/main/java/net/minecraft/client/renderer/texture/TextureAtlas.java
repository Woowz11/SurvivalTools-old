package net.minecraft.client.renderer.texture;

import net.mojang.blaze3d.platform.TextureUtil;
import net.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class TextureAtlas extends AbstractTexture implements Dumpable, Tickable {
   private static final Logger LOGGER = LogUtils.getLogger();
   /** @deprecated */
   @Deprecated
   public static final ResourceLocation LOCATION_BLOCKS = InventoryMenu.BLOCK_ATLAS;
   /** @deprecated */
   @Deprecated
   public static final ResourceLocation LOCATION_PARTICLES = new ResourceLocation("textures/atlas/particles.png");
   private List<SpriteContents> sprites = List.of();
   private List<TextureAtlasSprite.Ticker> animatedTextures = List.of();
   private Map<ResourceLocation, TextureAtlasSprite> texturesByName = Map.of();
   @Nullable
   private TextureAtlasSprite missingSprite;
   private final ResourceLocation location;
   private final int maxSupportedTextureSize;
   private int width;
   private int height;
   private int mipLevel;

   public TextureAtlas(ResourceLocation p_118269_) {
      this.location = p_118269_;
      this.maxSupportedTextureSize = RenderSystem.maxSupportedTextureSize();
   }

   public void load(ResourceManager p_118282_) {
   }

   public void upload(SpriteLoader.Preparations p_250662_) {
      LOGGER.info("Создан атлас: {}x{}x{} {}-atlas", p_250662_.width(), p_250662_.height(), p_250662_.mipLevel(), this.location);
      TextureUtil.prepareImage(this.getId(), p_250662_.mipLevel(), p_250662_.width(), p_250662_.height());
      this.width = p_250662_.width();
      this.height = p_250662_.height();
      this.mipLevel = p_250662_.mipLevel();
      this.clearTextureData();
      this.texturesByName = Map.copyOf(p_250662_.regions());
      this.missingSprite = this.texturesByName.get(MissingTextureAtlasSprite.getLocation());
      if (this.missingSprite == null) {
         throw new IllegalStateException("Атлас '" + this.location + "' (" + this.texturesByName.size() + " текстурок) не имеет текстуры ошибки!");
      } else {
         List<SpriteContents> list = new ArrayList<>();
         List<TextureAtlasSprite.Ticker> list1 = new ArrayList<>();

         for(TextureAtlasSprite textureatlassprite : p_250662_.regions().values()) {
            list.add(textureatlassprite.contents());

            try {
               textureatlassprite.uploadFirstFrame();
            } catch (Throwable throwable) {
               CrashReport crashreport = CrashReport.forThrowable(throwable, "Сшивание атласа");
               CrashReportCategory crashreportcategory = crashreport.addCategory("Перед сшиванием атласа");
               crashreportcategory.setDetail("Путь до атласа", this.location);
               crashreportcategory.setDetail("Текстура", textureatlassprite);
               throw new ReportedException(crashreport);
            }

            TextureAtlasSprite.Ticker textureatlassprite$ticker = textureatlassprite.createTicker();
            if (textureatlassprite$ticker != null) {
               list1.add(textureatlassprite$ticker);
            }
         }

         this.sprites = List.copyOf(list);
         this.animatedTextures = List.copyOf(list1);
      }
   }

   public void dumpContents(ResourceLocation p_276106_, Path p_276127_) throws IOException {
      String s = p_276106_.toDebugFileName();
      TextureUtil.writeAsPNG(p_276127_, s, this.getId(), this.mipLevel, this.width, this.height);
      dumpSpriteNames(p_276127_, s, this.texturesByName);
   }

   private static void dumpSpriteNames(Path p_261769_, String p_262102_, Map<ResourceLocation, TextureAtlasSprite> p_261722_) {
      Path path = p_261769_.resolve(p_262102_ + ".txt");

      try (Writer writer = Files.newBufferedWriter(path)) {
         for(Map.Entry<ResourceLocation, TextureAtlasSprite> entry : p_261722_.entrySet().stream().sorted(Entry.comparingByKey()).toList()) {
            TextureAtlasSprite textureatlassprite = entry.getValue();
            writer.write(String.format(Locale.ROOT, "%s\tx=%d\ty=%d\tw=%d\th=%d%n", entry.getKey(), textureatlassprite.getX(), textureatlassprite.getY(), textureatlassprite.contents().width(), textureatlassprite.contents().height()));
         }
      } catch (IOException ioexception) {
         LOGGER.warn("Не получилось записать файл: " + path, ioexception);
      }

   }

   public void cycleAnimationFrames() {
      this.bind();

      for(TextureAtlasSprite.Ticker textureatlassprite$ticker : this.animatedTextures) {
         textureatlassprite$ticker.tickAndUpload();
      }

   }

   public void tick() {
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(this::cycleAnimationFrames);
      } else {
         this.cycleAnimationFrames();
      }

   }

   public TextureAtlasSprite getSprite(ResourceLocation p_118317_) {
      TextureAtlasSprite textureatlassprite = this.texturesByName.getOrDefault(p_118317_, this.missingSprite);
      if (textureatlassprite == null) {
         throw new IllegalStateException("Не получилось получить текстуру, потому-что атлас не создан! getSprite(" + p_118317_.toString() + ");");
      } else {
         return textureatlassprite;
      }
   }

   public void clearTextureData() {
      this.sprites.forEach(SpriteContents::close);
      this.animatedTextures.forEach(TextureAtlasSprite.Ticker::close);
      this.sprites = List.of();
      this.animatedTextures = List.of();
      this.texturesByName = Map.of();
      this.missingSprite = null;
   }

   public ResourceLocation location() { return this.location; }

   public int maxSupportedTextureSize() { return this.maxSupportedTextureSize; }

   int getWidth() { return this.width; }

   int getHeight() { return this.height; }

   public void updateFilter(SpriteLoader.Preparations p_251993_) { this.setFilter(false, p_251993_.mipLevel() > 0); }
}