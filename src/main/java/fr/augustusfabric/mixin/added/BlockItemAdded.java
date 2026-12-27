package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.augustus.Augustus;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_71827890.class)
public abstract class BlockItemAdded extends C_71827890 {
   protected BlockItemAdded() {
      super((net.minecraft.unmapped.C_81592558)null);
   }

   public boolean augustus$patch$BlockItem$useOn(
      C_88708284 stack, C_40996800 player, C_64041439 world, C_32594356 pos, C_28786548 facing, float f, float f2, float f3
   ) {
      if (!world.m_77852500(pos).m_41958956().m_46234029(world, pos)) {
         pos = pos.m_39481470(facing);
      }

      if (stack.f_60602012 == 0) {
         return false;
      } else if (!player.m_99627833(pos, facing, stack)) {
         return false;
      } else if ((
            !Augustus.getInstance().getModuleManager().fly.isToggled()
               || !Augustus.getInstance().getModuleManager().fly.mode.getSelectedValue().equals("AirPlace")
         )
         && !world.m_84267582(this.f_03056041, pos, false, facing, (C_42232651)null, stack)) {
         return false;
      } else {
         int metadata = this.m_65403122(stack.m_21098843());
         C_15815210 state = this.f_03056041.m_05287994(world, pos, facing, f, f2, f3, metadata, player);
         if (world.m_38188749(pos, state, 3)) {
            state = world.m_77852500(pos);
            if (state.m_41958956() == this.f_03056041) {
               C_71827890.m_13409896(world, player, pos, stack);
               this.f_03056041.m_93454127(world, pos, state, player, stack);
            }

            if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
               player.f_94306729
                  .m_70598418(
                     pos.m_32364273() + 0.5F,
                     pos.m_62825721() + 0.5F,
                     pos.m_23514936() + 0.5F,
                     this.f_03056041.f_13889746.m_49812403(),
                     (this.f_03056041.f_13889746.m_48828997() + 1.0F) / 2.0F,
                     this.f_03056041.f_13889746.m_35890820() * 0.8F,
                     false
                  );
            } else {
               world.m_14911682(
                  pos.m_32364273() + 0.5F,
                  pos.m_62825721() + 0.5F,
                  pos.m_23514936() + 0.5F,
                  this.f_03056041.f_13889746.m_49812403(),
                  (this.f_03056041.f_13889746.m_48828997() + 1.0F) / 2.0F,
                  this.f_03056041.f_13889746.m_35890820() * 0.8F
               );
            }

            stack.f_60602012--;
         }

         return true;
      }
   }

   @Inject(
      method = "m_93921076(Lnet/minecraft/unmapped/C_88708284;Lnet/minecraft/unmapped/C_40996800;Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;FFF)Z",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$useOn$0(
      C_88708284 value, C_40996800 value2, C_64041439 value3, C_32594356 value4, C_28786548 value5, float f, float f2, float f3, CallbackInfoReturnable cir
   ) {
      Boolean result = this.augustus$patch$BlockItem$useOn(value, value2, value3, value4, value5, f, f2, f3);
      cir.setReturnValue(result);
   }
}
