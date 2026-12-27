package net.augustus.modules.modes.criticals;

import net.augustus.ClientManagers;
import net.augustus.modules.combat.Criticals;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.entity.living.effect.StatusEffect;

public abstract class CriticalsMode extends AbstractSubMode {
   public CriticalsMode(Criticals criticals, SettingGroup doubleValue, String str) {
      super(criticals, doubleValue, str);
   }

   public boolean shouldCrit() {
      return this.canPerformCrit()
         && (mc.player.input.jumping || !((Criticals)this.parentModule).onlyWhileJumpKeyPressed.getValue())
         && (
            ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || !((Criticals)this.parentModule).onlyWhileKillAuraTarget.getValue()
         )
         && (
            ((Criticals)this.parentModule).criticalsOnGround.getValue() && mc.player.onGround
               || ((Criticals)this.parentModule).criticalsInAir.getValue() && !mc.player.onGround
         );
   }

   public boolean canPerformCrit() {
      return !mc.interactionManager.isMiningBlock
         && !mc.player.isClimbing()
         && !mc.player.isInWater()
         && !mc.player.hasStatusEffect(StatusEffect.BLINDNESS)
         && mc.player.vehicle == null;
   }
}
