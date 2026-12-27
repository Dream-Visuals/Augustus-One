package net.augustus.modules.modes.movementrecorder;

import java.util.ArrayList;
import java.util.List;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.MovementRecorder;
import net.augustus.settings.SettingGroup;
import net.minecraft.util.math.MathHelper;

public abstract class AbstractMovementRecorderMode extends AbstractSubMode {
   public AbstractMovementRecorderMode(MovementRecorder movementRecorder, SettingGroup doubleValue, String str) {
      super(movementRecorder, doubleValue, str);
   }

   public List captureSurroundingBlocks() {
      int n = MathHelper.floor(mc.player.x);
      int n2 = MathHelper.floor(mc.player.y);
      int n3 = MathHelper.floor(mc.player.z);
      byte b = 6;
      ArrayList list = new ArrayList();

      for (int i = n - b; i < n + b; i++) {
         for (int j = n2 - b; j < n2 + b; j++) {
            for (int k = n3 - b; k < n3 + b; k++) {
               list.add(mc.world.getBlockState2(i, j, k).getBlock().isOpaque());
            }
         }
      }

      return list;
   }
}
