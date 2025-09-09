package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.Difficulty;
import net.st.enums.SurvivalToolsProjectType;

public class ClientboundChangeProject implements Packet<ClientGamePacketListener> {
   private final SurvivalToolsProjectType project;

   public ClientboundChangeProject(SurvivalToolsProjectType p_131809_) {
      this.project = p_131809_;
   }

   public ClientboundChangeProject(FriendlyByteBuf p_178774_) {
      this.project = SurvivalToolsProjectType.byId(p_178774_.readUnsignedByte());
   }

   public void write(FriendlyByteBuf p_131819_) {
      p_131819_.writeByte(this.project.getId());
   }

   public void handle(ClientGamePacketListener p_131816_) {
      p_131816_.handleChangeProject(this);
   }

   public SurvivalToolsProjectType getProject() {
      return this.project;
   }
}