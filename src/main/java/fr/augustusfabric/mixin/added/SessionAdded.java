package fr.augustusfabric.mixin.added;

import net.augustus.ui.account.AccountEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_87604186;
import net.raphimc.minecraftauth.step.java.StepPlayerCertificates.PlayerCertificates;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_87604186.class)
public abstract class SessionAdded extends C_87604186 {
   protected SessionAdded() {
      super((java.lang.String)null, (java.lang.String)null, (java.lang.String)null, (java.lang.String)null);
   }

   public AccountEntry accountEntry;
   public PlayerCertificates playerCertificates;

   public AccountEntry getAccountEntry() {
      return this.accountEntry;
   }

   public void updatePlayTime(boolean flag) {
      if (this.accountEntry != null) {
         if (flag
            && Minecraft.m_20213497() != null
            && Minecraft.m_20213497().m_73689431() != null
            && Minecraft.m_20213497().m_73689431().f_01631523 != null
            && !Minecraft.m_20213497().m_10057689()) {
            this.accountEntry.markUnbannedOnServer(Minecraft.m_20213497().m_73689431().f_01631523);
         }

         if (flag && this.accountEntry.getSessionStartTime() <= 0L) {
            this.accountEntry.setSessionStartTime(System.currentTimeMillis());
         } else if (!flag && this.accountEntry.getSessionStartTime() > 0L) {
            this.accountEntry.addPlayTime(System.currentTimeMillis() - this.accountEntry.getSessionStartTime());
            this.accountEntry.setSessionStartTime(-1L);
         }
      }
   }
}
