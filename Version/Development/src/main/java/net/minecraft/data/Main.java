package net.minecraft.data;

import java.io.IOException;

import net.minecraft.obfuscate.DontObfuscate;
import net.st.data.STD_Main;

public class Main {
   @DontObfuscate
   public static void main(String[] Arguments) throws IOException {
      STD_Main.Generate(Arguments);
   }
}