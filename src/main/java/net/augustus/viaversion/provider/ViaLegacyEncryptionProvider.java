package net.augustus.viaversion.provider;

import com.viaversion.viaversion.api.connection.UserConnection;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_05587068;
import net.raphimc.vialegacy.protocol.release.r1_6_4tor1_7_2_5.provider.EncryptionProvider;

public final class ViaLegacyEncryptionProvider extends EncryptionProvider {
   public void enableDecryption(UserConnection userConnection) {
      ((C_05587068)userConnection.getChannel().attr(ViaAugustus.CONNECTION_ATTRIBUTE_KEY).get()).enableViaLegacyDecryption();
   }
}
