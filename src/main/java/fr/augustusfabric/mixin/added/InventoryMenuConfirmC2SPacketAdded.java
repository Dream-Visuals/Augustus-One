package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.io.IOException;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_77068734;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_77068734.class)
public abstract class InventoryMenuConfirmC2SPacketAdded extends C_77068734 {
   @Shadow private int f_04304146;
   @Shadow private boolean f_33404426;
   @Shadow private short f_36024482;

   public void augustus$patch$InventoryMenuConfirmC2SPacket$write(C_04635774 buf) throws IOException {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_17)) {
         buf.writeInt(this.f_04304146);
      } else {
         buf.writeByte(this.f_04304146);
         buf.writeShort(this.f_36024482);
         buf.writeByte(this.f_33404426 ? 1 : 0);
      }
   }

   @Inject(method = "m_17566769(Lnet/minecraft/unmapped/C_04635774;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$write$0(C_04635774 value, CallbackInfo ci) {
      try {
         this.augustus$patch$InventoryMenuConfirmC2SPacket$write(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
