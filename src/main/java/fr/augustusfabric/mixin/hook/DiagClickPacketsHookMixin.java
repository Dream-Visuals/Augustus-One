package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_21248918;
import net.minecraft.unmapped.C_94816707;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_21248918.class)
public abstract class DiagClickPacketsHookMixin {
   @Inject(
      method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/unmapped/C_03562565;Lio/netty/buffer/ByteBuf;)V",
      at = @At("HEAD"),
      require = 0
   )
   private void augustus$diagEncode(ChannelHandlerContext ctx, C_03562565 packet, ByteBuf buf, CallbackInfo ci) {
      try {
         if (packet instanceof C_18902094) {
            C_18902094 p = (C_18902094)packet;
            if (p.m_16292275() != 255) {
               DiagMenus.log("RÉSEAU envoie clic droit bloc " + p.m_75135913() + " face=" + p.m_16292275());
            }
         } else if (packet instanceof C_94816707) {
            DiagMenus.log("RÉSEAU envoie interaction entité " + ((C_94816707)packet).m_62746061());
         }
      } catch (Throwable e) {
      }
   }
}
