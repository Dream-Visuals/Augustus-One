package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import fr.augustusfabric.AugustusMod;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderEntitiesListener;
import net.augustus.modules.render.ItemESP;
import net.augustus.settings.options.EspRenderModeOption;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_24384787.class)
public abstract class WorldRendererHookMixin {
   private static boolean augustus$vanillaEsp() {
      try {
         return ClientManagers.moduleManager.esp.isToggled() && EspRenderModeOption.VANILLA.isSelected();
      } catch (Throwable e) {
         return false;
      }
   }

   private static boolean augustus$vanillaItemEsp() {
      try {
         return ClientManagers.moduleManager.itemESP.isToggled() && ClientManagers.moduleManager.itemESP.mode.getSelectedValue().equals("Vanilla");
      } catch (Throwable e) {
         return false;
      }
   }

   @Inject(
      method = "m_75596854",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/unmapped/C_27154081;m_00042816(Ljava/lang/String;)V", args = "ldc=entities"),
      require = 0
   )
   private void augustus$renderEntitiesEvent(C_42232651 camera, C_93187338 culler, float tickDelta, CallbackInfo ci) {
      try {
         double x = camera.f_09368719 + (camera.f_78826675 - camera.f_09368719) * tickDelta;
         double y = camera.f_93723721 + (camera.f_31030949 - camera.f_93723721) * tickDelta;
         double z = camera.f_84066837 + (camera.f_97691941 - camera.f_84066837) * tickDelta;
         RenderEntitiesListener.onRenderEntities(culler, x, y, z, tickDelta, false);
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Événement RenderEntities", e);
      }
   }

   @Inject(method = "m_64566411", at = @At("HEAD"), cancellable = true)
   private void augustus$outlines(CallbackInfoReturnable<Boolean> cir) {
      C_24384787 self = (C_24384787)(Object)this;
      if ((augustus$vanillaEsp() || augustus$vanillaItemEsp()) && self.f_24475296 != null && self.f_47077656 != null) {
         cir.setReturnValue(true);
      }
   }

   @ModifyExpressionValue(
      method = "m_75596854",
      at = @At(value = "CONSTANT", args = "classValue=net/minecraft/entity/living/player/PlayerEntity", ordinal = 0),
      require = 0
   )
   private boolean augustus$outlineTargets(boolean isPlayer, @Local(ordinal = 1) C_42232651 entity) {
      if (!augustus$vanillaEsp() && !augustus$vanillaItemEsp()) {
         return isPlayer;
      } else {
         Minecraft mc = Minecraft.m_20213497();
         boolean spectator = isPlayer && mc.f_28396371 != null && mc.f_28396371.m_13836848() && mc.f_58088711.f_94002620.m_70603120();

         try {
            if (augustus$vanillaEsp() && entity instanceof C_74425583 && ClientManagers.moduleManager.esp.isValidTargetEntity((C_74425583)entity)) {
               return true;
            }

            if (augustus$vanillaItemEsp() && entity instanceof C_06774341 && ItemESP.isItemWhitelisted(((C_06774341)entity).m_93160078().m_23235460())) {
               return true;
            }
         } catch (Throwable e) {
         }

         return spectator;
      }
   }
}
