package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.io.IOException;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_31847740;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_31847740.class)
public abstract class InventoryMenuConfirmS2CPacketAdded extends C_31847740 {
   @Shadow private int f_19761254;
   @Shadow private boolean f_42483067;
   @Shadow private short f_86235118;

   public boolean isAccepted() {
      return this.f_42483067;
   }

   public void augustus$patch$InventoryMenuConfirmS2CPacket$read(C_04635774 buf) throws IOException {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_17)) {
         this.f_19761254 = buf.readInt();
      } else {
         this.f_19761254 = buf.readUnsignedByte();
         this.f_86235118 = buf.readShort();
         this.f_42483067 = buf.readBoolean();
      }
   }

   @Inject(method = "m_13296744(Lnet/minecraft/unmapped/C_04635774;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$read$0(C_04635774 value, CallbackInfo ci) {
      try {
         this.augustus$patch$InventoryMenuConfirmS2CPacket$read(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
