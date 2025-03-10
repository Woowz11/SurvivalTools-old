package net.minecraft.client.main;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.logging.LogUtils;
import com.mojang.util.UndashedUuid;
import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import javax.annotation.Nullable;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.User;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringEscapeUtils;
import org.slf4j.Logger;
import woowz.st.SurvivalTools;

@OnlyIn(Dist.CLIENT)
public class Main {
   static final Logger LOGGER = LogUtils.getLogger();

   @DontObfuscate
   public static void main(String[] Arguments) {
      Stopwatch STW  = Stopwatch.createStarted(Ticker.systemTicker());
      Stopwatch STW2 = Stopwatch.createStarted(Ticker.systemTicker());
      GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS, STW);
      GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS, STW2);
      SharedConstants.tryDetectVersion();
      SharedConstants.enableDataFixerOptimizations();
      OptionParser OP = new OptionParser();
      OP.allowsUnrecognizedOptions();
      OP.accepts("disableMultiplayer");
      OP.accepts("disableChat"       );
      OP.accepts("fullscreen"        );
      OP.accepts("checkGlErrors"     );
      OptionSpec<Void>    opt_JFRProfile    = OP.accepts("jfrProfile"           );
      OptionSpec<String>  opt_QuickPlayPath = OP.accepts("quickPlayPath"        ).withRequiredArg();
      OptionSpec<String>  opt_QuickPlayS    = OP.accepts("quickPlaySingleplayer").withRequiredArg();
      OptionSpec<String>  opt_QuickPlayM    = OP.accepts("quickPlayMultiplayer" ).withRequiredArg();
      OptionSpec<File>    opt_MinecraftDir  = OP.accepts("gameDir"              ).withRequiredArg().ofType(File.class).defaultsTo(new File("."));
      OptionSpec<File>    opt_AssetsDir     = OP.accepts("assetsDir"            ).withRequiredArg().ofType(File.class);
      OptionSpec<File>    opt_ResPackDir    = OP.accepts("resourcePackDir"      ).withRequiredArg().ofType(File.class);
      OptionSpec<String>  opt_ProxyHost     = OP.accepts("proxyHost"            ).withRequiredArg();
      OptionSpec<Integer> opt_ProxyPort     = OP.accepts("proxyPort"            ).withRequiredArg().defaultsTo("8080").ofType(Integer.class);
      OptionSpec<String>  opt_ProxyUser     = OP.accepts("proxyUser"            ).withRequiredArg();
      OptionSpec<String>  opt_ProxyPass     = OP.accepts("proxyPass"            ).withRequiredArg();
      OptionSpec<String>  opt_Username      = OP.accepts("username"             ).withRequiredArg().defaultsTo(SurvivalTools.Username);
      OptionSpec<String>  opt_UUID          = OP.accepts("uuid"                 ).withRequiredArg();
      OptionSpec<String>  opt_XUID          = OP.accepts("xuid"                 ).withOptionalArg().defaultsTo("");
      OptionSpec<String>  opt_ClientID      = OP.accepts("clientId"             ).withOptionalArg().defaultsTo("");
      OptionSpec<String>  opt_AccessToken   = OP.accepts("accessToken"          ).withRequiredArg().required();
      OptionSpec<Integer> opt_Width         = OP.accepts("width"                ).withRequiredArg().ofType(Integer.class).defaultsTo(854);
      OptionSpec<Integer> opt_Height        = OP.accepts("height"               ).withRequiredArg().ofType(Integer.class).defaultsTo(480);
      OptionSpec<Integer> opt_FWidth        = OP.accepts("fullscreenWidth"      ).withRequiredArg().ofType(Integer.class);
      OptionSpec<Integer> opt_FHeight       = OP.accepts("fullscreenHeight"     ).withRequiredArg().ofType(Integer.class);
      OptionSpec<String>  opt_UserProp      = OP.accepts("userProperties"       ).withRequiredArg().defaultsTo("{}");
      OptionSpec<String>  opt_ProfProp      = OP.accepts("profileProperties"    ).withRequiredArg().defaultsTo("{}");
      OptionSpec<String>  opt_AssetIndex    = OP.accepts("assetIndex"           ).withRequiredArg();

      /* Аргументы SurvivalTools */
      OP.accepts("dev"          ); /* Версия в редакторе? */
      OP.accepts("debug"        ); /* Версия с отладкой (доступна только разработчикам) */
      OP.accepts("generateCache"); /* Генерировать кеш? */

      OptionSpec<String> opt_Other = OP.nonOptions();
      OptionSet OS = OP.parse(Arguments);
      List<String> List_Other_Options = OS.valuesOf(opt_Other);
      if (!List_Other_Options.isEmpty()) {
         LOGGER.info("Список несуществующих параметров запуска: " + List_Other_Options);
      }

      String ProxyHost = parseArgument(OS, opt_ProxyHost);
      Proxy proxy = Proxy.NO_PROXY;
      if (ProxyHost != null) {
         try {
            proxy = new Proxy(Type.SOCKS, new InetSocketAddress(ProxyHost, parseArgument(OS, opt_ProxyPort)));
         } catch (Exception exception) {
         }
      }

      final String ProxyUser = parseArgument(OS, opt_ProxyUser);
      final String ProxyPass = parseArgument(OS, opt_ProxyPass);
      if (!proxy.equals(Proxy.NO_PROXY) && stringHasValue(ProxyUser) && stringHasValue(ProxyPass)) {
         Authenticator.setDefault(new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
               return new PasswordAuthentication(ProxyUser, ProxyPass.toCharArray());
            }
         });
      }

      SurvivalTools.Dev = OS.has("dev");
      SurvivalTools.DebugVersion = OS.has("debug");
      SurvivalTools.GenerateCache = OS.has("generateCache");

      int WindowWidth = parseArgument(OS, opt_Width);
      int WindowHeight = parseArgument(OS, opt_Height);
      OptionalInt FullscreenWidth = ofNullable(parseArgument(OS, opt_FWidth));
      OptionalInt FullscreenHeight = ofNullable(parseArgument(OS, opt_FHeight));
      boolean b_Fullscreen = OS.has("fullscreen");
      boolean b_DisableMultiplayer = OS.has("disableMultiplayer");
      boolean b_DisableChat = OS.has("disableChat");
      Gson gson = (new GsonBuilder()).registerTypeAdapter(PropertyMap.class, new PropertyMap.Serializer()).create();
      PropertyMap propertymap = GsonHelper.fromJson(gson, parseArgument(OS, opt_UserProp), PropertyMap.class);
      PropertyMap propertymap1 = GsonHelper.fromJson(gson, parseArgument(OS, opt_ProfProp), PropertyMap.class);
      String s4 = SurvivalTools.Dev ? "Dev" : "GameReady";
      File file1 = parseArgument(OS, opt_MinecraftDir);
      File file2 = OS.has(opt_AssetsDir) ? parseArgument(OS, opt_AssetsDir) : new File(file1, "assets/");
      File file3 = OS.has(opt_ResPackDir) ? parseArgument(OS, opt_ResPackDir) : new File(file1, "resourcepacks/");
      UUID uuid = OS.has(opt_UUID) ? UndashedUuid.fromStringLenient(opt_UUID.value(OS)) : UUIDUtil.createOfflinePlayerUUID(opt_Username.value(OS));
      String s5 = OS.has(opt_AssetIndex) ? opt_AssetIndex.value(OS) : null;
      String s6 = OS.valueOf(opt_XUID);
      String s7 = OS.valueOf(opt_ClientID);
      String s8 = parseArgument(OS, opt_QuickPlayPath);
      String s9 = unescapeJavaArgument(parseArgument(OS, opt_QuickPlayS));
      String s10 = unescapeJavaArgument(parseArgument(OS, opt_QuickPlayM));
      if (OS.has(opt_JFRProfile)) {
         JvmProfiler.INSTANCE.start(Environment.CLIENT);
      }

      CrashReport.preload();
      Bootstrap.bootStrap();
      GameLoadTimesEvent.INSTANCE.setBootstrapTime(Bootstrap.bootstrapDuration.get());
      Bootstrap.validate();
      Util.startTimerHackThread();
      User.Type UserType = SurvivalTools.Dev ? User.Type.INDEV : User.Type.REGISTERED; /* Тип пользователя */

      User user = new User(opt_Username.value(OS), uuid, opt_AccessToken.value(OS), emptyStringToEmptyOptional(s6), emptyStringToEmptyOptional(s7), UserType);
      GameConfig gameconfig = new GameConfig(new GameConfig.UserData(user, propertymap, propertymap1, proxy), new DisplayData(WindowWidth, WindowHeight, FullscreenWidth, FullscreenHeight, b_Fullscreen), new GameConfig.FolderData(file1, file3, file2, s5), new GameConfig.GameData(false, "SurvivalTools", s4, b_DisableMultiplayer, b_DisableChat), new GameConfig.QuickPlayData(s8, s9, s10, null));
      Thread thread = new Thread("Поток (Завершение работы клиента)") {
         public void run() {
            Minecraft minecraft1 = Minecraft.getInstance();
            if (minecraft1 != null) {
               IntegratedServer integratedserver = minecraft1.getSingleplayerServer();
               if (integratedserver != null) {
                  integratedserver.halt(true);
               }

            }
         }
      };
      thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
      Runtime.getRuntime().addShutdownHook(thread);

      final Minecraft minecraft;
      try {
         Thread.currentThread().setName("Поток-Рендер");
         RenderSystem.initRenderThread();
         RenderSystem.beginInitialization();
         minecraft = new Minecraft(gameconfig);
         RenderSystem.finishInitialization();
      } catch (SilentInitException silentinitexception) {
         LOGGER.warn("Не получилось создать окно: ", (Throwable)silentinitexception);
         return;
      } catch (Throwable throwable1) {
         CrashReport crashreport = CrashReport.forThrowable(throwable1, "Запуск игры");
         CrashReportCategory crashreportcategory = crashreport.addCategory("Иницилизация");
         NativeModuleLister.addCrashSection(crashreportcategory);
         Minecraft.fillReport((Minecraft)null, (LanguageManager)null, gameconfig.game.launchVersion, (Options)null, crashreport);
         Minecraft.crash(crashreport);
         return;
      }

      Thread thread1;
      if (minecraft.renderOnThread()) {
         thread1 = new Thread("Поток (Основной)") {
            public void run() {
               try {
                  RenderSystem.initGameThread(true);
                  minecraft.run();
               } catch (Throwable throwable2) {
                  Main.LOGGER.error("Ошибка в потоке (Основном)", throwable2);
               }

            }
         };
         thread1.start();

         while(minecraft.isRunning()) {
         }
      } else {
         thread1 = null;

         try {
            RenderSystem.initGameThread(false);
            minecraft.run();
         } catch (Throwable throwable) {
            LOGGER.error("Неизвестная ошибка", throwable);
         }
      }

      BufferUploader.reset();

      try {
         minecraft.stop();
         if (thread1 != null) {
            thread1.join();
         }
      } catch (InterruptedException interruptedexception) {
         LOGGER.error("Ошибка во время закрытия игры", (Throwable)interruptedexception);
      } finally {
         minecraft.destroy();
      }

   }

   @Nullable
   private static String unescapeJavaArgument(@Nullable String p_300185_) {
      return p_300185_ == null ? null : StringEscapeUtils.unescapeJava(p_300185_);
   }

   private static Optional<String> emptyStringToEmptyOptional(String p_195487_) {
      return p_195487_.isEmpty() ? Optional.empty() : Optional.of(p_195487_);
   }

   private static OptionalInt ofNullable(@Nullable Integer p_129635_) {
      return p_129635_ != null ? OptionalInt.of(p_129635_) : OptionalInt.empty();
   }

   @Nullable
   private static <T> T parseArgument(OptionSet p_129639_, OptionSpec<T> p_129640_) {
      try {
         return p_129639_.valueOf(p_129640_);
      } catch (Throwable throwable) {
         if (p_129640_ instanceof ArgumentAcceptingOptionSpec<T> argumentacceptingoptionspec) {
            List<T> List_Other_Options = argumentacceptingoptionspec.defaultValues();
            if (!List_Other_Options.isEmpty()) {
               return List_Other_Options.get(0);
            }
         }

         throw throwable;
      }
   }

   private static boolean stringHasValue(@Nullable String Argument) { return Argument != null && !Argument.isEmpty(); }

   static {
      System.setProperty("java.awt.headless", "true");
   }
}