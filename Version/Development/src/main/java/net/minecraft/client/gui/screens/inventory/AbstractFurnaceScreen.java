package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractFurnaceScreen<T extends AbstractFurnaceMenu> extends AbstractContainerScreen<T> {
   private boolean widthTooNarrow;
   private final ResourceLocation texture;
   private final ResourceLocation litProgressSprite;
   private final ResourceLocation burnProgressSprite;

   public AbstractFurnaceScreen(T p_97825_, Inventory p_97827_, Component p_97828_, ResourceLocation p_97829_, ResourceLocation p_300101_, ResourceLocation p_299464_) {
      super(p_97825_, p_97827_, p_97828_);
      this.texture = p_97829_;
      this.litProgressSprite = p_300101_;
      this.burnProgressSprite = p_299464_;
   }

   public void init() {
      super.init();
      this.widthTooNarrow = this.width < 379;
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }

   public void render(GuiGraphics p_282573_, int p_97859_, int p_97860_, float p_97861_) {
      if(this.widthTooNarrow){
         this.renderBackground(p_282573_, p_97859_, p_97860_, p_97861_);
      }else{
         super.render(p_282573_, p_97859_, p_97860_, p_97861_);
      }
      this.renderTooltip(p_282573_, p_97859_, p_97860_);
   }

   protected void renderBg(GuiGraphics p_282928_, float p_281631_, int p_281252_, int p_281891_) {
      int i = this.leftPos;
      int j = this.topPos;
      p_282928_.blit(this.texture, i, j, 0, 0, this.imageWidth, this.imageHeight);
      if (this.menu.isLit()) {
         int k = 14;
         int l = Mth.ceil(this.menu.getLitProgress() * 13.0F) + 1;
         p_282928_.blitSprite(this.litProgressSprite, 14, 14, 0, 14 - l, i + 56, j + 36 + 14 - l, 14, l);
      }

      int i1 = 24;
      int j1 = Mth.ceil(this.menu.getBurnProgress() * 24.0F);
      p_282928_.blitSprite(this.burnProgressSprite, 24, 16, 0, 0, i + 79, j + 34, j1, 16);
   }

   protected boolean hasClickedOutside(double p_97838_, double p_97839_, int p_97840_, int p_97841_, int p_97842_) {
      return p_97838_ < (double)p_97840_ || p_97839_ < (double)p_97841_ || p_97838_ >= (double)(p_97840_ + this.imageWidth) || p_97839_ >= (double)(p_97841_ + this.imageHeight);
   }
}