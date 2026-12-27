package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.PacketUtilsStatics;
import net.augustus.events.PacketStage;
import net.augustus.events.listeners.PacketListener;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_05113611;
import net.minecraft.unmapped.C_10918870;
import net.minecraft.unmapped.C_53425264;
import net.minecraft.unmapped.C_64074579;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_64074579.class)
public abstract class PacketUtilsAdded {
   private static void augustus$patch$PacketUtils$ensureOnSameThread(C_03562565 packet, C_10918870 netHandler, C_05113611 listener) throws C_53425264 {
      if (!listener.m_33616981()) {
         listener.m_78135006(() -> {
            if (listener.m_33616981()) {
               if (packet instanceof C_47185453) {
                  boolean bl = false;
               }

               if (PacketListener.postPacket(packet, PacketStage.READ).isCancelled()) {
                  return;
               }
            }

            PacketUtilsStatics.clientPreProcessPacket(packet);
            packet.m_04853589(netHandler);
         });
         throw C_53425264.f_34528293;
      } else {
         PacketUtilsStatics.clientPreProcessPacket(packet);
      }
   }

   @Inject(
      method = "m_11206230(Lnet/minecraft/unmapped/C_03562565;Lnet/minecraft/unmapped/C_10918870;Lnet/minecraft/unmapped/C_05113611;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private static void augustus$replace$ensureOnSameThread$0(C_03562565 value, C_10918870 value2, C_05113611 value3, CallbackInfo ci) {
      PacketUtilsAdded.augustus$patch$PacketUtils$ensureOnSameThread(value, value2, value3);
      ci.cancel();
   }
}
