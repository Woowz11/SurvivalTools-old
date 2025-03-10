package net.minecraft.client.gui.screens.st;

import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import woowz.st.SurvivalTools;

@OnlyIn(Dist.CLIENT)
public class StartupUserTypeWarningScreen extends Screen {
    private final User.Type StartupUserType;

    private final Component Message_UNREGISTER = Component.literal("Вы зашли в игру с незарегестрированного аккаунта!\nПожалуйста зарегестрируйтесь!");
    private final Component Message_BANNED     = Component.literal("Вы зашли в игру с заблокированным аккаунтом! Прочтите подробности ниже:");
    private final Component Message_UNKNOWN    = Component.literal("Вы зашли в игру, и произошла критическая ошибка!\nПрошу прощения, но вы не можете продолжить");
    private final Component Message_NOINTERNET = Component.literal("Вы зашли в игру без подключения к интернету!\nПожалуйста подключите интернет");
    private final Component Message_BADHOST    = Component.literal("Просим прощения, но сейчас происходят неполадки с сервером!");

    public StartupUserTypeWarningScreen(User.Type UT){
        super(Component.literal("ЭТО ЧЁ ВООБЩЕ ТАКОЕ?!!!!! StartupUserTypeWarningScreen()"));
        this.StartupUserType = UT;
    }

    public void tick() {}

    public boolean isPauseScreen() { return false; }
    public boolean shouldCloseOnEsc() { return false; }

    private Component SelectedMessage = Message_UNKNOWN;
    protected void init() {
        if(StartupUserType.equals(User.Type.UNREGISTERED)){
            SelectedMessage = Message_UNREGISTER;
        }else if(StartupUserType.equals(User.Type.BANNED)){
            SelectedMessage = Message_BANNED;
        }else if(StartupUserType.equals(User.Type.NOINTERNET)){
            SelectedMessage = Message_NOINTERNET;
        }else if(StartupUserType.equals(User.Type.BADHOST)){
            SelectedMessage = Message_BADHOST;
        }

        this.addRenderableWidget(Button.builder(Component.translatable("menu.quit"), (B) -> {
            this.minecraft.stop();
        }).boundsCentered(this.width / 2, this.height / 2, 200, 20).build());
    }

    public void render(GuiGraphics GG, int p_281753_, int p_283539_, float p_282628_) {
        String[] Message = SelectedMessage.getString().split("\n");
        GG.drawCenteredString(this.font, Message[0], this.width / 2, (int)Math.floor((double)this.height / 2.5), 0xFFFFFFFF);
        if(Message.length>1){
            GG.drawCenteredString(this.font, Message[1], this.width / 2, (int)Math.floor((double)this.height / 2.5) + this.font.lineHeight, 0xFFFFFFFF);
        }

        super.render(GG, p_281753_, p_283539_, p_282628_);
    }
}
