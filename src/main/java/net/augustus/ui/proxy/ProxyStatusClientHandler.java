package net.augustus.ui.proxy;

import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public final class ProxyStatusClientHandler implements ClientQueryPacketHandler {
   public final boolean[] reachableFlag;
   public final Connection networkManager;

   @Override
   public void onDisconnect(Text component) {
   }

   public ProxyStatusClientHandler(boolean[] flags, Connection networkManager2) {
      this.reachableFlag = flags;
      this.networkManager = networkManager2;
   }

   @Override
   public void handlePing(PingS2CPacket packet) {
   }

   @Override
   public void handleServerStatus(ServerStatusS2CPacket packet) {
      this.reachableFlag[0] = true;
      this.networkManager.disconnect(new LiteralText("Finished"));
   }
}
