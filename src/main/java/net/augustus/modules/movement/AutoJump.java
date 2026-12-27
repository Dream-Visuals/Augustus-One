package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.options.AutoJumpBlockOption;
import net.minecraft.unmapped.C_15815210;

public class AutoJump extends Module implements MoveInputListener {
   private final BooleanValue inInv = new BooleanValue(this, "InInv", false);
   private final MultiOptionSetting blocksToAutoJump = new MultiOptionSetting(this, "BlocksToAutoJump", AutoJumpBlockOption.values());

   public AutoJump() {
      super("AutoJump", "AutomatischerSprung", new Color(35, 52, 45), Categorys.MOVEMENT);

      for (AutoJumpBlockOption autoJumpBlockOption : AutoJumpBlockOption.values()) {
         SettingGroup settingGroup = new SettingGroup(this, autoJumpBlockOption.getName(), true).visibleWhen(autoJumpBlockOption::isSelected);
         AutoJumpBlockOption.setOnlyWhileMovingSetting(
            autoJumpBlockOption,
            (BooleanValue)new BooleanValue(
                  this, autoJumpBlockOption.getName() + "OnlyWhileMove", autoJumpBlockOption == AutoJumpBlockOption.STAIRS, settingGroup
               )
               .withDisplayName("OnlyWhileMove")
         );
         AutoJumpBlockOption.setOnlyWhileSprintingSetting(
            autoJumpBlockOption,
            (BooleanValue)new BooleanValue(
                  this, autoJumpBlockOption.getName() + "OnlyAtSprint", autoJumpBlockOption == AutoJumpBlockOption.STAIRS, settingGroup
               )
               .withDisplayName("OnlyAtSprint")
         );
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if ((mc.f_70816363 == null || this.inInv.getValue()) && mc.f_28396371.f_47825615) {
         C_15815210 blockState = mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.5, mc.f_28396371.f_97691941);

         for (AutoJumpBlockOption autoJumpBlockOption : AutoJumpBlockOption.values()) {
            if (autoJumpBlockOption.isSelected() && autoJumpBlockOption.shouldAutoJump(blockState)) {
               event.setJump(true);
               break;
            }
         }
      }
   }
}
