package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.Difficulty;
import net.st.enums.SurvivalToolsProjectType;

public class ServerboundChangeProjectPacket implements Packet<ServerGamePacketListener> {
   private final SurvivalToolsProjectType project;

   public ServerboundChangeProjectPacket(SurvivalToolsProjectType p_133817_) {
      this.project = p_133817_;
   }

   public void handle(ServerGamePacketListener p_133823_) {
      p_133823_.handleChangeProject(this);
   }

   public ServerboundChangeProjectPacket(FriendlyByteBuf p_179542_) {
      this.project = SurvivalToolsProjectType.byId(p_179542_.readUnsignedByte());
   }

   public void write(FriendlyByteBuf p_133826_) {
      p_133826_.writeByte(this.project.getId());
   }

   public SurvivalToolsProjectType getProject() {
      return this.project;
   }
}