package net.augustus.viaversion.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.network.Connection;
import net.raphimc.vialegacy.protocol.release.r1_6_4tor1_7_2_5.provider.EncryptionProvider;

public final class ViaLegacyEncryptionProvider extends EncryptionProvider {
   @Override
   public void enableDecryption(UserConnection userConnection) {
      ((Connection)userConnection.getChannel().attr(ViaAugustus.CONNECTION_ATTRIBUTE_KEY).get()).enableViaLegacyDecryption();
   }
}
