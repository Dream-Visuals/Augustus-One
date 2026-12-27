package net.augustus.modules.modes.fastladder;

import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.FastLadder;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;

public abstract class FastLadderMode extends AbstractSubMode {
   public FastLadderMode(FastLadder fastLadder, SettingGroup doubleValue, String str) {
      super(fastLadder, doubleValue, str);
   }

   public boolean isClimbableAtYOffset(double d) {
      int n = C_45510667.m_80489169(mc.f_28396371.f_78826675);
      int n2 = C_45510667.m_80489169(mc.f_28396371.m_41837471().f_80314167 + d);
      int n3 = C_45510667.m_80489169(mc.f_28396371.f_97691941);
      C_81592558 block = mc.f_28396371.f_94306729.getBlockState2(n, n2, n3).m_41958956();
      return block == C_53524147.f_29789050 || block == C_53524147.f_30632547 && ((FastLadder)this.parentModule).vines.getValue();
   }
}
