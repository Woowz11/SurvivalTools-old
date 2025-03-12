package net.minecraft.client.resources.language;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.resources.metadata.language.LanguageMetadataSection;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class LanguageManager implements ResourceManagerReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String DefaultLanguageCode = "ru_ru";
   private static final LanguageInfo DEFAULT_LANGUAGE = new LanguageInfo("Россия", "Русский", false);
   private Map<String, LanguageInfo> languages = ImmutableMap.of(DefaultLanguageCode, DEFAULT_LANGUAGE);
   private String currentCode;

   public LanguageManager(String p_118971_) {
      this.currentCode = p_118971_;
   }

   private static Map<String, LanguageInfo> extractLanguages(Stream<PackResources> ResourcePacks) {
      Map<String, LanguageInfo> map = Maps.newHashMap();
      ResourcePacks.forEach((ResourcePack) -> {
         try {
            LanguageMetadataSection LanguageMetadataSection_ = ResourcePack.getMetadataSection(LanguageMetadataSection.TYPE);
            if (LanguageMetadataSection_ != null) {
               LanguageMetadataSection_.languages().forEach(map::putIfAbsent);
            }
         } catch (IOException | RuntimeException runtimeexception) {
            LOGGER.warn("Не получилось получить информацию о языках в ресурс паке: " + ResourcePack.packId(), runtimeexception);
         }
      });
      return ImmutableMap.copyOf(map);
   }

   public void onResourceManagerReload(ResourceManager RM) {
      this.languages = extractLanguages(RM.listPacks());
      List<String> list = new ArrayList<>(2);
      boolean Bidirectional = DEFAULT_LANGUAGE.bidirectional();
      list.add("ru_ru");
      if (!this.currentCode.equals("ru_ru")) {
         LanguageInfo languageinfo = this.languages.get(this.currentCode);
         if (languageinfo != null) {
            list.add(this.currentCode);
            Bidirectional = languageinfo.bidirectional();
         }
      }

      ClientLanguage clientlanguage = ClientLanguage.loadFrom(RM, list, Bidirectional);
      I18n.setLanguage(clientlanguage);
      Language.inject(clientlanguage);
   }

   public void setSelected(String p_265224_) {
      this.currentCode = p_265224_;
   }

   public String getSelected() {
      return this.currentCode;
   }

   public SortedMap<String, LanguageInfo> getLanguages() {
      return new TreeMap<>(this.languages);
   }

   @Nullable
   public LanguageInfo getLanguage(String p_118977_) {
      return this.languages.get(p_118977_);
   }
}