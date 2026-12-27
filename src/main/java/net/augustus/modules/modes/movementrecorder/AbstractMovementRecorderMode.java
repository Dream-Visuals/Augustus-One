package net.augustus.modules.modes.movementrecorder;

import java.util.ArrayList;
import java.util.List;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.MovementRecorder;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_45510667;

public abstract class AbstractMovementRecorderMode extends AbstractSubMode {
   public AbstractMovementRecorderMode(MovementRecorder movementRecorder, SettingGroup doubleValue, String str) {
      super(movementRecorder, doubleValue, str);
   }

   public List captureSurroundingBlocks() {
      int n = C_45510667.m_80489169(mc.f_28396371.f_78826675);
      int n2 = C_45510667.m_80489169(mc.f_28396371.f_31030949);
      int n3 = C_45510667.m_80489169(mc.f_28396371.f_97691941);
      byte b = 6;
      ArrayList list = new ArrayList();

      for (int i = n - b; i < n + b; i++) {
         for (int j = n2 - b; j < n2 + b; j++) {
            for (int k = n3 - b; k < n3 + b; k++) {
               list.add(mc.f_26407825.getBlockState2(i, j, k).m_41958956().m_80741346());
            }
         }
      }

      return list;
   }
}
