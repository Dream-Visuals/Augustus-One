package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.UnaryFunction;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_13231860;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_35870192;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_60248056.C_85190492;

public enum AutoJumpBlockOption implements SelectableOption {
   SLIME_BLOCKS("SlimeBlocks", false, obj -> ((C_15815210)obj).m_41958956() instanceof C_35870192),
   STAIRS(
      "Stairs", true, obj -> ((C_15815210)obj).m_41958956() instanceof C_13231860 && (MC.mc.f_28396371.f_31030949 % 1.0 != 0.0 || MC.mc.f_28396371.f_76585361)
   ),
   HALF_SLABS(
      "HalfSlabs",
      false,
      obj -> ((C_15815210)obj).m_41958956() instanceof C_60248056
         && ((C_15815210)obj).m_41958956().m_34246495() == 0.5
         && ((C_15815210)obj).m_55588988(C_60248056.f_86254594) == C_85190492.f_93683456
   );

   private final String name;
   private boolean selected = true;
   private BooleanValue onlyWhileMovingSetting;
   private BooleanValue onlyWhileSprintingSetting;
   private UnaryFunction blockMatcher;

   private AutoJumpBlockOption(String str, boolean flag, UnaryFunction unaryFunction) {
      this.name = str;
      this.selected = flag;
      this.blockMatcher = unaryFunction;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isSelected() {
      return this.selected;
   }

   @Override
   public void setSelected(boolean flag) {
      this.selected = flag;
   }

   public boolean shouldAutoJump(C_15815210 state) {
      if (!(Boolean)this.blockMatcher.apply(state)) {
         return false;
      } else if (!MoveUtil.isMoving() && this.onlyWhileMovingSetting.getValue()) {
         return false;
      } else {
         return MC.mc.f_28396371.m_27780286() ? true : !this.onlyWhileSprintingSetting.getValue();
      }
   }

   public static BooleanValue setOnlyWhileMovingSetting(AutoJumpBlockOption autoJumpBlockOption, BooleanValue booleanValue) {
      return autoJumpBlockOption.onlyWhileMovingSetting = booleanValue;
   }

   public static BooleanValue setOnlyWhileSprintingSetting(AutoJumpBlockOption autoJumpBlockOption, BooleanValue booleanValue) {
      return autoJumpBlockOption.onlyWhileSprintingSetting = booleanValue;
   }
}
