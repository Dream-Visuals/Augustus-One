package net.augustus.modules.modes.spider;

import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.SettingGroup;

public abstract class AbstractSpiderMode extends AbstractSubMode {
   public AbstractSpiderMode(Spider spider, SettingGroup doubleValue, String str) {
      super(spider, doubleValue, str);
   }

   public boolean canClimbWall() {
      return mc.f_28396371 != null && mc.f_28396371.f_76585361 && !mc.f_28396371.m_05676876() && !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760();
   }
}
