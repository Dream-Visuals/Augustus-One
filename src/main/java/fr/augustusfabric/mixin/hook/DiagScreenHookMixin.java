package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class DiagScreenHookMixin {
   @Inject(method = "m_52715402", at = @At("HEAD"), require = 0)
   private void augustus$diagScreen(C_85740840 screen, CallbackInfo ci) {
      try {
         C_85740840 cur = ((Minecraft)(Object)this).f_70816363;
         String a = cur == null ? "aucun" : cur.getClass().getSimpleName();
         String b = screen == null ? "aucun" : screen.getClass().getSimpleName();
         if ((a + b).contains("Inventory") || (a + b).contains("Chest") || (a + b).contains("Menu")) {
            if (screen == null) {
               DiagMenus.logWithStack("écran " + a + " -> " + b);
            } else {
               DiagMenus.log("écran " + a + " -> " + b);
            }
         }
      } catch (Throwable e) {
      }
   }
}
