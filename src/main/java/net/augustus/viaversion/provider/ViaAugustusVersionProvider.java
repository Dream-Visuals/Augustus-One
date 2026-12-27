package net.augustus.viaversion.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.protocol.version.BaseVersionProvider;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.Minecraft;

public final class ViaAugustusVersionProvider extends BaseVersionProvider {
   public ProtocolVersion getClosestServerProtocol(UserConnection userConnection) throws Exception {
      return userConnection.isClientSide() && !Minecraft.m_20213497().m_10057689()
         ? ViaAugustus.targetProtocolVersion
         : super.getClosestServerProtocol(userConnection);
   }
}
