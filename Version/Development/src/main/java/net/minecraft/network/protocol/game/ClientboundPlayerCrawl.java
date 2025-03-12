package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ClientboundPlayerCrawl implements Packet<ClientGamePacketListener> {
   private final boolean crawl;

   public ClientboundPlayerCrawl(Player Target) {
      this(Target.crawl);
   }

   public ClientboundPlayerCrawl(boolean Crawl) {
      this.crawl = Crawl;
   }

   public ClientboundPlayerCrawl(FriendlyByteBuf FBB) {
      this.crawl = FBB.readBoolean();
   }

   public void write(FriendlyByteBuf FBB) {
      FBB.writeBoolean(this.crawl);
   }

   public void handle(ClientGamePacketListener CGPL) {
      //CGPL.handlePlayerCrawl(this);
   }

   public boolean getCrawl() {
      return this.crawl;
   }
}