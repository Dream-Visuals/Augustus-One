package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.AugustusMod;
import fr.augustusfabric.diag.DiagRot;
import net.augustus.Augustus;
import net.augustus.modules.ModuleManager;
import net.augustus.modules.player.NoRotationSet;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_88014908.class)
public abstract class RotationSyncHookMixin {
   @Inject(
      method = "m_64056101",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_40996800;m_03000503(DDDFF)V", shift = Shift.AFTER),
      require = 0
   )
   private void augustus$syncRotation(C_24866764 packet, CallbackInfo ci) {
      try {
         Minecraft mc = Minecraft.m_20213497();
         if (mc.f_28396371 == null) {
            return;
         }

         ModuleManager mm = Augustus.getInstance().getModuleManager();
         if (!mm.noRotationSet.isToggled() || !mm.noRotationSet.mode.getSelectedValue().equalsIgnoreCase("Default")) {
            Augustus.getInstance().getYawPitchHelper().syncPlayerAngles(mc.f_28396371, NoRotationSet.isRelativeZeroTeleport(packet));
            DiagRot.log("téléportation serveur : rotation réelle recalée sur " + mc.f_28396371.f_80130373 + " / " + mc.f_28396371.f_03549461);
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Recalage de la rotation", e);
      }
   }
}
