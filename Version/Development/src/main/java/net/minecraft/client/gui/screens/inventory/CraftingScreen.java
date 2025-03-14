package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CraftingScreen extends AbstractContainerScreen<CraftingMenu> {
   private static final ResourceLocation CRAFTING_TABLE_LOCATION = new ResourceLocation("textures/gui/container/crafting_table.png");
   private boolean widthTooNarrow;

   public CraftingScreen(CraftingMenu p_98448_, Inventory p_98449_, Component p_98450_) {
      super(p_98448_, p_98449_, p_98450_);
   }

   protected void init() {
      super.init();
      this.widthTooNarrow = this.width < 379;
      this.titleLabelX = 29;
   }

   public void containerTick() {
      super.containerTick();
   }

   public void render(GuiGraphics p_282508_, int p_98480_, int p_98481_, float p_98482_) {
      if(this.widthTooNarrow){
         this.renderBackground(p_282508_, p_98480_, p_98481_, p_98482_);
      }else{
         super.render(p_282508_, p_98480_, p_98481_, p_98482_);
      }
      this.renderTooltip(p_282508_, p_98480_, p_98481_);
   }

   protected void renderBg(GuiGraphics p_283540_, float p_282132_, int p_283078_, int p_283647_) {
      int i = this.leftPos;
      int j = (this.height - this.imageHeight) / 2;
      p_283540_.blit(CRAFTING_TABLE_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
   }

   protected boolean isHovering(int p_98462_, int p_98463_, int p_98464_, int p_98465_, double p_98466_, double p_98467_) {
      return (!this.widthTooNarrow) && super.isHovering(p_98462_, p_98463_, p_98464_, p_98465_, p_98466_, p_98467_);
   }

   protected boolean hasClickedOutside(double p_98456_, double p_98457_, int p_98458_, int p_98459_, int p_98460_) {
      return p_98456_ < (double)p_98458_ || p_98457_ < (double)p_98459_ || p_98456_ >= (double)(p_98458_ + this.imageWidth) || p_98457_ >= (double)(p_98459_ + this.imageHeight);
   }
}