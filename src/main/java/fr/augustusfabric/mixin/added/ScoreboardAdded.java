package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_73166169.class)
public abstract class ScoreboardAdded extends C_73166169 {
   @Shadow @Final private java.util.Map f_11158612;

   public void augustus$patch$Scoreboard$removeMemberFromTeam(String str, C_97595263 scorePlayerTeam) {
      if (this.m_42132668(str) != scorePlayerTeam) {
         if (!ClientManagers.moduleManager.exploitFixer.hycraft.getValue()) {
            throw new IllegalStateException(
               "Player is either on another team or not on any team. Cannot remove from team '" + scorePlayerTeam.m_76154159() + "'."
            );
         }
      } else {
         this.f_11158612.remove(str);
         scorePlayerTeam.m_97938750().remove(str);
      }
   }

   @Inject(method = "m_33489863(Ljava/lang/String;Lnet/minecraft/unmapped/C_97595263;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$removeMemberFromTeam$0(String str, C_97595263 value, CallbackInfo ci) {
      this.augustus$patch$Scoreboard$removeMemberFromTeam(str, value);
      ci.cancel();
   }
}
