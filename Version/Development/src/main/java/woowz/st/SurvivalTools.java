package woowz.st;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import woowz.st.lists.STL_Items;

public class SurvivalTools {
    /* Версия ST */
    public static String Version = "0.0.0";
    /* Лицензия ST */
    public static String License = "Unknown License";

    /* =============================== */

    static final Logger LOGGER = LogUtils.getLogger();

    /* Вызывается при старте Minecraft */
    public static void StartMinecraft(){
        LOGGER.info("Начало загрузки SurvivalTools...");

        LOGGER.info("SurvivalTools загружен!");
    }
}
