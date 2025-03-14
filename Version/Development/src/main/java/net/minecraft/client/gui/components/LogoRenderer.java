package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LogoRenderer {
   public static final ResourceLocation LOGO = new ResourceLocation("textures/gui/title/logo.png");
   private final boolean keepLogoThroughFade;

   public LogoRenderer(boolean KeepLogoThroughFade) { this.keepLogoThroughFade = KeepLogoThroughFade; }

   public void renderLogo(GuiGraphics GG, int p_283270_, float p_282051_) {
      this.renderLogo(GG, p_283270_, p_282051_, 30);
   }

   public void renderLogo(GuiGraphics GG, int p_281512_, float p_281290_, int p_282296_) {
      GG.setColor(1.0F, 1.0F, 1.0F, this.keepLogoThroughFade ? 1.0F : p_281290_);
      int i = p_281512_ / 2 - 128;
      GG.blit(LOGO, i, p_282296_, 0.0F, 0.0F, 256, 64, 256, 64);
   }
}