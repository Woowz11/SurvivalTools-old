package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionException;
import net.minecraft.util.MemoryReserve;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;

public class CrashReport {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
   private final String title;
   private final Throwable exception;
   private final List<CrashReportCategory> details = Lists.newArrayList();
   private File saveFile;
   private boolean trackingStackTrace = true;
   private StackTraceElement[] uncategorizedStackTrace = new StackTraceElement[0];
   private final SystemReport systemReport = new SystemReport();

   public CrashReport(String p_127509_, Throwable p_127510_) {
      this.title = p_127509_;
      this.exception = p_127510_;
   }

   public String getTitle() {
      return this.title;
   }

   public Throwable getException() {
      return this.exception;
   }

   public String getDetails() {
      StringBuilder stringbuilder = new StringBuilder();
      this.getDetails(stringbuilder);
      return stringbuilder.toString();
   }

   public void getDetails(StringBuilder p_127520_) {
      if ((this.uncategorizedStackTrace == null || this.uncategorizedStackTrace.length <= 0) && !this.details.isEmpty()) {
         this.uncategorizedStackTrace = ArrayUtils.subarray((StackTraceElement[])this.details.get(0).getStacktrace(), 0, 1);
      }

      if (this.uncategorizedStackTrace != null && this.uncategorizedStackTrace.length > 0) {
         p_127520_.append("-- Основное --\n");
         p_127520_.append("Поток: ").append(Thread.currentThread().getName()).append("\n");
         p_127520_.append("Stacktrace:\n");

         for(StackTraceElement stacktraceelement : this.uncategorizedStackTrace) {
            p_127520_.append("\t").append("at ").append((Object)stacktraceelement);
            p_127520_.append("\n");
         }

         p_127520_.append("\n");
      }

      for(CrashReportCategory crashreportcategory : this.details) {
         crashreportcategory.getDetails(p_127520_);
         p_127520_.append("\n\n");
      }

      this.systemReport.appendToCrashReportString(p_127520_);
   }

   public String getExceptionMessage() {
      StringWriter stringwriter = null;
      PrintWriter printwriter = null;
      Throwable throwable = this.exception;
      if (throwable.getMessage() == null) {
         if (throwable instanceof NullPointerException) {
            throwable = new NullPointerException(this.title);
         } else if (throwable instanceof StackOverflowError) {
            throwable = new StackOverflowError(this.title);
         } else if (throwable instanceof OutOfMemoryError) {
            throwable = new OutOfMemoryError(this.title);
         }

         throwable.setStackTrace(this.exception.getStackTrace());
      }

      String s;
      try {
         stringwriter = new StringWriter();
         printwriter = new PrintWriter(stringwriter);
         throwable.printStackTrace(printwriter);
         s = stringwriter.toString();
      } finally {
         IOUtils.closeQuietly((Writer)stringwriter);
         IOUtils.closeQuietly((Writer)printwriter);
      }

      return s;
   }

   public String getFriendlyReport() {
      StringBuilder stringbuilder = new StringBuilder();
      stringbuilder.append(":==========: SurvivalTools КРАШ :==========:\n\n");
      stringbuilder.append(getErrorComment());
      stringbuilder.append("\n\n");
      stringbuilder.append("Время: ");
      stringbuilder.append(DATE_TIME_FORMATTER.format(ZonedDateTime.now()));
      stringbuilder.append("\n");
      stringbuilder.append("Краткое описание: ");
      stringbuilder.append(this.title);
      stringbuilder.append("\n\n");
      stringbuilder.append(this.getExceptionMessage());
      String NextMessageDetailString = "Подробное описание ошибки, ее путь к коду и все известные детали приведены ниже:";
      stringbuilder.append("\n\n" + NextMessageDetailString + "\n");

      stringbuilder.append("-".repeat(NextMessageDetailString.length()));

      stringbuilder.append("\n\n");
      this.getDetails(stringbuilder);
      return stringbuilder.toString();
   }

   public File getSaveFile() {
      return this.saveFile;
   }

   public boolean saveToFile(File CrashFile) {
      if (this.saveFile != null) {
         return false;
      } else {
         if (CrashFile.getParentFile() != null) {
            CrashFile.getParentFile().mkdirs();
         }

         Writer writer = null;

         boolean flag;
         try {
            writer = new OutputStreamWriter(new FileOutputStream(CrashFile), StandardCharsets.UTF_8);
            writer.write(this.getFriendlyReport());
            this.saveFile = CrashFile;
            return true;
         } catch (Throwable throwable) {
            LOGGER.error("Не получилось сохранить краш-лог: " + CrashFile, throwable);
            flag = false;
         } finally {
            IOUtils.closeQuietly(writer);
         }

         return flag;
      }
   }

   public SystemReport getSystemReport() {
      return this.systemReport;
   }

   public CrashReportCategory addCategory(String p_127515_) {
      return this.addCategory(p_127515_, 1);
   }

   public CrashReportCategory addCategory(String p_127517_, int p_127518_) {
      CrashReportCategory crashreportcategory = new CrashReportCategory(p_127517_);
      if (this.trackingStackTrace) {
         int i = crashreportcategory.fillInStackTrace(p_127518_);
         StackTraceElement[] astacktraceelement = this.exception.getStackTrace();
         StackTraceElement stacktraceelement = null;
         StackTraceElement stacktraceelement1 = null;
         int j = astacktraceelement.length - i;
         if (j < 0) {
            LOGGER.error("Negative index in crash report handler (" + astacktraceelement.length + "/" + i + ")", ")");
         }

         if (astacktraceelement != null && 0 <= j && j < astacktraceelement.length) {
            stacktraceelement = astacktraceelement[j];
            if (astacktraceelement.length + 1 - i < astacktraceelement.length) {
               stacktraceelement1 = astacktraceelement[astacktraceelement.length + 1 - i];
            }
         }

         this.trackingStackTrace = crashreportcategory.validateStackTrace(stacktraceelement, stacktraceelement1);
         if (astacktraceelement != null && astacktraceelement.length >= i && 0 <= j && j < astacktraceelement.length) {
            this.uncategorizedStackTrace = new StackTraceElement[j];
            System.arraycopy(astacktraceelement, 0, this.uncategorizedStackTrace, 0, this.uncategorizedStackTrace.length);
         } else {
            this.trackingStackTrace = false;
         }
      }

      this.details.add(crashreportcategory);
      return crashreportcategory;
   }

   private static String getErrorComment() {
      String[] astring = new String[]{
              "Полное говно!","Врагу не пожелаешь...","Говно проект","Код говна",
              "Ебучий SHA256 и его проверка на целостность файлов просто убожество... привет)",
              "Мне это не одобрили","Оно крашнулось","Ливни","Ну киньте мне этот крашлог пожалуйста(((",
              "Не выдержал тряски","JAVA POOPO???","ПИЗДЕЦ!!!!!","БЛЯЯЯЯЯЯЯ","СУКААААААА","НЕНАВИЖУ!!!!",
              "Блядство!","Хуйланище крашнулось","Фу говно ебучее","Фу завоняло","Забудь это как страшный сон",
              "Топ 100 ответов на краш","А где эти ваши добренькие ответы про краши а?????","SurvivalTools не выйдет...",
              "Это кстати фатальная ошибка под номером 26 в топе!!!","УРААА!!!! КРАШНУЛОСЬ!!!!","Он специально это сделал",
              "Я вызвал тебе краш системы","Я убью твой компьютер","Я загрузил тебе в компьютер троян, ой...",
              "Майнкрафт не выдержал майнера...","Кто виноват? разрабы ST или майнкрафта???","Топ 100 исключений",
              "Ещё раз вылезет ошибка... и я выпелюсь!!!","КТО ЭТО КОДИЛ УРОД!!!","卐","Твою мать!",
              "Вулди в этом 100% замешан...","Я блять не понимаю что ему не нравится","ТВОЮ НАЛЕВО!",
              "Сучка","Я удалил нахуй весь код)))","Гадство","Параша","Я ебал это дело всё да...",
              "Вы не должны были это увидеть"
      };

      try {
         return astring[(int)(Util.getNanos() % (long)astring.length)];
      } catch (Throwable throwable) {
         return "Это говно настолько поломалось, что даже не может загрузить комментарий!";
      }
   }

   public static CrashReport forThrowable(Throwable p_127522_, String p_127523_) {
      while(p_127522_ instanceof CompletionException && p_127522_.getCause() != null) {
         p_127522_ = p_127522_.getCause();
      }

      CrashReport crashreport;
      if (p_127522_ instanceof ReportedException) {
         crashreport = ((ReportedException)p_127522_).getReport();
      } else {
         crashreport = new CrashReport(p_127523_, p_127522_);
      }

      return crashreport;
   }

   public static void preload() {
      MemoryReserve.allocate();
      (new CrashReport("Don't panic!", new Throwable())).getFriendlyReport();
   }
}