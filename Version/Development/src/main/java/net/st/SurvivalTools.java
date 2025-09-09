package net.st;

import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.st.lists.STL_Blocks;
import net.st.lists.STL_Items;
import net.st.register.STR_Objects;
import org.slf4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;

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

    /* Версия в редакторе? */
    public static boolean Dev = false;

    /* =============================== */

    static final Logger LOGGER = LogUtils.getLogger();

    /* Вызывается при старте Minecraft */
    public static void StartMinecraft(){
        LOGGER.info("Начало загрузки SurvivalTools...");

        STL_Items.Install();
        STL_Blocks.Install();

        LOGGER.info("SurvivalTools загружен!");
    }

    /* Вызывается при закрытии Minecraft */
    public static void DestroyMinecraft(){
        FolderRepositorySource.RemoveTempPacks();
    }
}
