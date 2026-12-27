package net.augustus.modules.modes.jesus;

import net.augustus.ClientManagers;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.SettingGroup;
import net.minecraft.block.LiquidBlock;

public abstract class AbstractJesusMode extends AbstractSubMode {
   public AbstractJesusMode(Jesus jesus, SettingGroup doubleValue, String str) {
      super(jesus, doubleValue, str);
   }

   public boolean shouldApplyJesus() {
      return !ClientManagers.moduleManager.jesus.disableatsneakJump.getValue()
         || !mc.options.sneakKey.isPressed()
            && (!mc.options.jumpKey.isPressed() || !(mc.world.getBlockState(mc.player.x, mc.player.y + 1.0, mc.player.z).getBlock() instanceof LiquidBlock));
   }
}
