package net.st;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class SurvivalTools {
    /* Версия ST */
    public static final String Version = "0.0.0B";

    /* Лицензия ST */
    public static final String License = "Unknown License";

    /* =============================== */

    /* Имя игрока при тесте версии */
    public static final String Username = "STDev";

    /* Версия с отладкой (доступна только разработчикам) (применяется при загрузке игры, больше не меняется) */
    public static boolean TrueDebugVersion = false;

    /* Версия с отладкой (доступна только разработчикам) */
    public static boolean DebugVersion = false;

    /* Генерировать кеш? */
    public static boolean GenerateCache = false;

    /* Версия в редакторе? */
    public static boolean Dev = false;

    /* =============================== */

    static final Logger LOGGER = LogUtils.getLogger();

    /* Вызывается при старте Minecraft */
    public static void StartMinecraft(){
        LOGGER.info("Начало загрузки SurvivalTools...");

        LOGGER.info("SurvivalTools загружен!");
    }
}
