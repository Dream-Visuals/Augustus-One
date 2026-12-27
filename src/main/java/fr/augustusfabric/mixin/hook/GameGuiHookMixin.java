package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.augustusfabric.compat.Ctors;
import net.augustus.ClientManagers;
import net.augustus.events.RenderPassType;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.render.Hotbar;
import net.augustus.ui.GuiIngameHook;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97866173;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_97866173.class)
public abstract class GameGuiHookMixin {
   private boolean augustus$capturePaused;

   @Inject(method = "m_94668477", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_03140863;m_21822970()V", shift = Shift.AFTER))
   private void augustus$render2dPre(float tickDelta, CallbackInfo ci) {
      RenderListener.postRender(tickDelta, new C_43718703(Minecraft.m_20213497()), RenderPassType.RENDER2D_PRE);
   }

   @Inject(method = "m_94668477", at = @At("TAIL"))
   private void augustus$render2dPost(float tickDelta, CallbackInfo ci) {
      RenderListener.postRender(tickDelta, new C_43718703(Minecraft.m_20213497()), RenderPassType.RENDER2D_POST);
   }

   @Inject(method = "m_77930904", at = @At("HEAD"), cancellable = true)
   private void augustus$skipVignette(float brightness, C_43718703 window, CallbackInfo ci) {
      if (((C_97866173)(Object)this).disableVignette) {
         ci.cancel();
      }
   }

   @WrapWithCondition(
      method = "m_94668477",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/unmapped/C_97866173;m_68540463(Lnet/minecraft/unmapped/C_30593188;Lnet/minecraft/unmapped/C_43718703;)V"
      )
   )
   private boolean augustus$vanillaScoreboard(C_97866173 gui, C_30593188 objective, C_43718703 window) {
      return !augustus$on("scoreboard");
   }

   @WrapWithCondition(method = "m_94668477", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_51094326;m_16106529(I)V"))
   private boolean augustus$vanillaChat(C_51094326 chat, int ticks) {
      return !augustus$on("chat");
   }

   @WrapWithCondition(
      method = "m_94668477",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/unmapped/C_16311865;m_35336664(ILnet/minecraft/unmapped/C_73166169;Lnet/minecraft/unmapped/C_30593188;)V"
      )
   )
   private boolean augustus$vanillaTab(C_16311865 tab, int width, C_73166169 scoreboard, C_30593188 objective) {
      try {
         return !augustus$on("tabList") && !ClientManagers.moduleManager.antiStrike.shouldHideTabList();
      } catch (Throwable e) {
         return true;
      }
   }

   @WrapOperation(method = "m_94668477", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_54933694()Z"))
   private boolean augustus$crosshair(C_97866173 gui, Operation<Boolean> original) {
      return gui instanceof GuiIngameHook && augustus$crosshairModule() ? false : (Boolean)original.call(new Object[]{gui});
   }

   @Inject(method = "m_94668477", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_54933694()Z"))
   private void augustus$pauseCapture(float tickDelta, CallbackInfo ci) {
      this.augustus$capturePaused = false;
      if (BlurShadowManager.isHudCompositionActive()) {
         BlurShadowManager.endHudComposition();
         Minecraft.m_20213497().m_17688331().m_33031986(true);
         this.augustus$capturePaused = true;
      }
   }

   @Inject(method = "m_94668477", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_19807489()V"))
   private void augustus$resumeCapture(float tickDelta, CallbackInfo ci) {
      if (this.augustus$capturePaused) {
         this.augustus$capturePaused = false;
         BlurShadowManager.beginHudComposition();
         Minecraft.m_20213497().m_17688331().m_33031986(true);
      }
   }

   private static boolean augustus$crosshairModule() {
      try {
         return ClientManagers.moduleManager.crosshair.isToggled();
      } catch (Throwable e) {
         return false;
      }
   }

   private static Hotbar augustus$hotbar() {
      try {
         Hotbar h = ClientManagers.moduleManager.hotbar;
         return h != null && h.isToggled() ? h : null;
      } catch (Throwable e) {
         return null;
      }
   }

   private static C_43718703 augustus$beginScaled(Hotbar h, C_43718703 sr, boolean offsetY) {
      GL11.glPushMatrix();
      double scale = h.hotbarScale.getValue();
      GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
      GL11.glScaled(scale, scale, 1.0);
      if (offsetY) {
         GL11.glTranslated(0.0, h.getInventoryHudYOffset(), 0.0);
      }

      Minecraft mc = Minecraft.m_20213497();
      return Ctors.new_Window(mc.f_31800787 * (1.0 / scale), mc.f_74192110 * (1.0 / scale), (int)scale);
   }

   @WrapOperation(
      method = "m_94668477",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_17482805(Lnet/minecraft/unmapped/C_43718703;F)V")
   )
   private void augustus$hotbar(C_97866173 gui, C_43718703 sr, float tickDelta, Operation<Void> original) {
      Hotbar h = augustus$hotbar();
      if (h == null) {
         original.call(new Object[]{gui, sr, tickDelta});
      } else if (!h.isCustomHotbarActive()) {
         C_43718703 scaled = augustus$beginScaled(h, sr, false);

         try {
            original.call(new Object[]{gui, scaled, tickDelta});
         } finally {
            GL11.glPopMatrix();
         }
      }
   }

   @WrapOperation(method = "m_94668477", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_19807489()V"))
   private void augustus$bossBars(C_97866173 gui, Operation<Void> original) {
      Hotbar h = augustus$hotbar();
      if (h == null) {
         original.call(new Object[]{gui});
      } else {
         augustus$beginScaled(h, new C_43718703(Minecraft.m_20213497()), true);

         try {
            original.call(new Object[]{gui});
         } finally {
            GL11.glPopMatrix();
         }
      }
   }

   @WrapOperation(
      method = "m_94668477",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_24393454(Lnet/minecraft/unmapped/C_43718703;)V")
   )
   private void augustus$statusBars(C_97866173 gui, C_43718703 sr, Operation<Void> original) {
      Hotbar h = augustus$hotbar();
      if (h == null) {
         original.call(new Object[]{gui, sr});
      } else {
         C_43718703 scaled = augustus$beginScaled(h, sr, true);

         try {
            original.call(new Object[]{gui, scaled});
         } finally {
            GL11.glPopMatrix();
         }
      }
   }

   @WrapOperation(
      method = "m_94668477",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_33306183(Lnet/minecraft/unmapped/C_43718703;I)V")
   )
   private void augustus$xpBar(C_97866173 gui, C_43718703 sr, int x, Operation<Void> original) {
      Hotbar h = augustus$hotbar();
      if (h == null) {
         original.call(new Object[]{gui, sr, x});
      } else {
         C_43718703 scaled = augustus$beginScaled(h, sr, true);

         try {
            original.call(new Object[]{gui, scaled, scaled.m_39119333() / 2 - 91});
         } finally {
            GL11.glPopMatrix();
         }
      }
   }

   @WrapOperation(
      method = "m_94668477",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_97866173;m_40186702(Lnet/minecraft/unmapped/C_43718703;)V")
   )
   private void augustus$selectedItemName(C_97866173 gui, C_43718703 sr, Operation<Void> original) {
      try {
         if (ClientManagers.moduleManager.antiStrike.shouldHideTooltips()) {
            return;
         }
      } catch (Throwable e) {
      }

      Hotbar h = augustus$hotbar();
      if (h == null) {
         original.call(new Object[]{gui, sr});
      } else {
         C_43718703 scaled = augustus$beginScaled(h, sr, true);

         try {
            original.call(new Object[]{gui, scaled});
         } finally {
            GL11.glPopMatrix();
         }
      }
   }

   private static boolean augustus$on(String module) {
      try {
         if (ClientManagers.moduleManager == null) {
            return false;
         } else {
            switch (module) {
               case "scoreboard":
                  return ClientManagers.moduleManager.scoreboard.isToggled();
               case "chat":
                  return ClientManagers.moduleManager.chat.isToggled();
               case "tabList":
                  return ClientManagers.moduleManager.tabList.isToggled();
               default:
                  return false;
            }
         }
      } catch (Throwable e) {
         return false;
      }
   }
}
