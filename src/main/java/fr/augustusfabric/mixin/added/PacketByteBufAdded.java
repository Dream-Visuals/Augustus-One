package fr.augustusfabric.mixin.added;

import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.modules.misc.ExploitFixer;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_04635774.class)
public abstract class PacketByteBufAdded extends C_04635774 {
   protected PacketByteBufAdded() {
      super((io.netty.buffer.ByteBuf)null);
   }

   public C_88708284 augustus$patch$PacketByteBuf$readItem() throws IOException {
      C_88708284 stack = null;
      ExploitFixer exploitFixer = Augustus.getInstance().getModuleManager().exploitFixer;
      if (exploitFixer.isToggled() && exploitFixer.itemReading.getValue() && this.readableBytes() <= 0) {
         return null;
      } else {
         short s = this.readShort();
         if (s >= 0) {
            byte b = this.readByte();
            short s2 = this.readShort();
            stack = new C_88708284(C_98888256.m_06629599(s), b, s2);
            if (exploitFixer.isToggled() && exploitFixer.itemReading.getValue()) {
               try {
                  stack.m_71422766(this.m_84508545());
               } catch (Exception e) {
               }
            } else {
               stack.m_71422766(this.m_84508545());
            }
         }

         return stack;
      }
   }

   @Inject(method = "m_46230597()Lnet/minecraft/unmapped/C_88708284;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$readItem$0(CallbackInfoReturnable cir) {
      try {
         C_88708284 value = this.augustus$patch$PacketByteBuf$readItem();
         cir.setReturnValue(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
   }
}
