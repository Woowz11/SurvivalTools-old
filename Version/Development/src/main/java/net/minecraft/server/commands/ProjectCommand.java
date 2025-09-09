package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameRules;
import net.st.enums.SurvivalToolsProjectType;

public class ProjectCommand {
   public static void register(CommandDispatcher<CommandSourceStack> CD) {
      final LiteralArgumentBuilder<CommandSourceStack> literalargumentbuilder = Commands.literal("project").requires((CSS) -> {
         return CSS.hasPermission(Commands.LEVEL_OWNERS);
      })
      .then(Commands.literal("set")
              .then(Commands.argument("project", StringArgumentType.word())
                      .suggests((c,b) -> {
                          for(SurvivalToolsProjectType STPT : SurvivalToolsProjectType.values()){
                              b.suggest(STPT.getName());
                          }
                          return b.buildFuture();
                      }).executes((cd) -> {
                          return setProject(cd.getSource(), cd.getArgument("project",String.class));
                      })
              )
      )
      .then(Commands.literal("get").executes((cd) -> {
            return getProject(cd.getSource());
      }));
      CD.register(literalargumentbuilder);
   }

   private static int setProject(CommandSourceStack CSS, String NewProject){
       CSS.getServer().setProject(SurvivalToolsProjectType.byName(NewProject));
       CSS.sendSuccess(() -> {
           return Component.translatable("commands.project.set", CSS.getLevel().getServer().getWorldData().getProject().getName());
       },true);
       return 0;
   }

   private static int getProject(CommandSourceStack CSS){
         CSS.sendSuccess(() -> {
               return Component.translatable("commands.project.get", CSS.getLevel().getServer().getWorldData().getProject().getName());
         }, true);
         return 0;
   }
}