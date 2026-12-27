package net.augustus.modules.modes.jesus;

import net.augustus.ClientManagers;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_13709197;

public abstract class AbstractJesusMode extends AbstractSubMode {
   public AbstractJesusMode(Jesus jesus, SettingGroup doubleValue, String str) {
      super(jesus, doubleValue, str);
   }

   public boolean shouldApplyJesus() {
      return !ClientManagers.moduleManager.jesus.disableatsneakJump.getValue()
         || !mc.f_58088711.f_89071996.m_70603120()
            && (
               !mc.f_58088711.f_94470987.m_70603120()
                  || !(
                     mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 1.0, mc.f_28396371.f_97691941).m_41958956() instanceof C_13709197
                  )
            );
   }
}
