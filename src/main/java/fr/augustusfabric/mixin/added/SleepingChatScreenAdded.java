package fr.augustusfabric.mixin.added;

import java.io.IOException;
import net.minecraft.unmapped.C_95740812;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_95740812.class)
public abstract class SleepingChatScreenAdded extends C_95740812 {
   @Shadow protected abstract void m_45929298();

   public void augustus$patch$SleepingChatScreen$keyPressed(char typedChar, int keyCode) throws IOException {
      if (keyCode == 1) {
         this.m_45929298();
      } else if (keyCode != 28 && keyCode != 156) {
         super.m_29116903(typedChar, keyCode);
      } else {
         String str = super.f_48091600.m_79292215().trim();
         if (!str.isEmpty()) {
            super.f_78495264.f_28396371.m_83442988(str);
         }

         super.f_48091600.m_31911570("");
         super.f_78495264.ingameGUI.m_20387035().m_72776213();
      }
   }

   @Inject(method = "m_29116903(CI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$keyPressed$0(char c, int n, CallbackInfo ci) {
      try {
         this.augustus$patch$SleepingChatScreen$keyPressed(c, n);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
