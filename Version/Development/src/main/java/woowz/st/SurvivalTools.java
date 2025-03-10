package woowz.st;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class SurvivalTools {
    /* Версия ST */
    public static String Version = "0.0.0";

    /* Лицензия ST */
    public static String License = "Unknown License";

    /* =============================== */

    /* знак @ значит что эта переменная получается через Main.java */

    /* Имя игрока при тесте версии */
    public static String Username = "STDev";

    /* Версия с отладкой (доступна только разработчикам) */
    public static boolean DebugVersion = false; /* @ */

    /* Генерировать кеш? */
    public static boolean GenerateCache = false; /* @ */

    /* Версия в редакторе? */
    public static boolean Dev = false; /* @ */

    /* =============================== */

    static final Logger LOGGER = LogUtils.getLogger();

    /* Вызывается при старте Minecraft */
    public static void StartMinecraft(){
        LOGGER.info("Начало загрузки SurvivalTools...");

        LOGGER.info("SurvivalTools загружен!");
    }
}
