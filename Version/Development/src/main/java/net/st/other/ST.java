package net.st.other;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;

public class ST {
    public static final Minecraft minecraft = Minecraft.getInstance();
    public static final String ServerThreadName = "СЕРВЕР";
    public static final String ClientThreadName = "КЛИЕНТ";
    public static long ServerThreadID;

    public static boolean IsServer(){
        return Thread.currentThread().getId() == ServerThreadID;
    }

    public static boolean IsClient(){
        return !IsServer();
    }

    public static void Print(String Text){
        LogUtils.getLogger().info(Text);
    }
}
