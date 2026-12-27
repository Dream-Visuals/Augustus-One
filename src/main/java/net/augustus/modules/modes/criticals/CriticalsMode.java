package net.augustus.modules.modes.criticals;

import net.augustus.ClientManagers;
import net.augustus.modules.combat.Criticals;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_26934808;

public abstract class CriticalsMode extends AbstractSubMode {
   public CriticalsMode(Criticals criticals, SettingGroup doubleValue, String str) {
      super(criticals, doubleValue, str);
   }

   public boolean shouldCrit() {
      return this.canPerformCrit()
         && (mc.f_28396371.f_92990329.f_92317429 || !((Criticals)this.parentModule).onlyWhileJumpKeyPressed.getValue())
         && (
            ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || !((Criticals)this.parentModule).onlyWhileKillAuraTarget.getValue()
         )
         && (
            ((Criticals)this.parentModule).criticalsOnGround.getValue() && mc.f_28396371.f_47825615
               || ((Criticals)this.parentModule).criticalsInAir.getValue() && !mc.f_28396371.f_47825615
         );
   }

   public boolean canPerformCrit() {
      return !mc.f_17639899.f_02920086
         && !mc.f_28396371.m_05676876()
         && !mc.f_28396371.m_26067036()
         && !mc.f_28396371.m_27258118(C_26934808.f_80991810)
         && mc.f_28396371.f_03824457 == null;
   }
}
