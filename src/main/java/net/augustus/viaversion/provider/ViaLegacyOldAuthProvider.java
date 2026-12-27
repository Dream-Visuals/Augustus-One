package net.augustus.viaversion.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_87604186;
import net.raphimc.vialegacy.protocol.release.r1_2_4_5tor1_3_1_2.provider.OldAuthProvider;

public final class ViaLegacyOldAuthProvider extends OldAuthProvider {
   public void sendAuthRequest(UserConnection userConnection, String str) throws Throwable {
      C_87604186 session = Minecraft.m_20213497().f_69329575;
      Minecraft.m_20213497().m_00670264().joinServer(session.m_57854410(), session.m_42189220(), str);
   }
}
