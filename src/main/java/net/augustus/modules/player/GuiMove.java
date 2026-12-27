package net.augustus.modules.player;

import fr.augustusfabric.added.ScreenStatics;
import java.awt.Color;
import java.util.Locale;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.clickgui.components.TextFieldComponent;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.EventSprint;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.events.listeners.SprintListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.GuiMoveScreenOption;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_43232316;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_43232316.C_83211847;

public class GuiMove extends Module implements SprintListener, MoveInputListener, UpdateListener, PacketListener, MoveEntityListener, SafeWalkListener {
   private final MultiOptionSetting guis = new MultiOptionSetting(this, "Guis", GuiMoveScreenOption.values());
   public BooleanValue noInvPacket;
   private final TimeHelper timeHelper = new TimeHelper();
   private GuiMoveScreenOption activeScreenOption = null;

   public GuiMove() {
      super("GuiMove", "BenutzeroberflächenBewegung", new Color(11, 143, 125), Categorys.PLAYER);

      for (GuiMoveScreenOption guiMoveScreenOption : GuiMoveScreenOption.values()) {
         String str = guiMoveScreenOption.getName().toLowerCase(Locale.ROOT);
         SettingGroup settingGroup = new SettingGroup(this, guiMoveScreenOption.getName()).visibleWhen(guiMoveScreenOption::isSelected);
         GuiMoveScreenOption.setModeSetting(
            guiMoveScreenOption,
            (StringValue)new StringValue(this, guiMoveScreenOption.getName() + "Mode", "Basic", new String[]{"Basic", "Resprint", "Intave"}, settingGroup)
               .withDisplayName("Mode")
         );
         GuiMoveScreenOption.setSneakSetting(
            guiMoveScreenOption,
            (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "Sneak", false, settingGroup).withDisplayName("Sneak in " + str)
         );
         GuiMoveScreenOption.setJumpSetting(
            guiMoveScreenOption,
            (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "Jump", false, settingGroup).withDisplayName("Jump in " + str)
         );
         if (guiMoveScreenOption == GuiMoveScreenOption.INVENTORY) {
            this.noInvPacket = (BooleanValue)new BooleanValue(this, "NoInvPacket", false, settingGroup).withDisplayName("No inventory open packet");
         }

         GuiMoveScreenOption.setRotateSetting(
            guiMoveScreenOption,
            (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "Rotate", false, settingGroup).withDisplayName("Rotate in " + str)
         );
         BooleanValue booleanValue9 = (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "RotateOnlyAtClick", false, settingGroup)
            .withDisplayName("Rotate only while click in " + str);
         BooleanValue rotateSetting = GuiMoveScreenOption.getRotateSetting(guiMoveScreenOption);
         GuiMoveScreenOption.setRotateOnlyAtClickSetting(guiMoveScreenOption, (BooleanValue)booleanValue9.withVisibility(() -> rotateSetting.getValue()));
         GuiMoveScreenOption.setMoveOnlyOnGroundSetting(
            guiMoveScreenOption,
            (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "MoveOnlyOnGround", false, settingGroup)
               .withDisplayName("Move only on ground in " + str)
         );
         GuiMoveScreenOption.setSneakMotionWhileMovingSetting(
            guiMoveScreenOption,
            (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "SneakMotionWhileMovement", false, settingGroup)
               .withDisplayName("Sneak motion while moving in " + str)
         );
         StringValue setting = (StringValue)new StringValue(
               this, guiMoveScreenOption.getName() + "Sprint mode", "None", new String[]{"None", "Legit", "AllDirection", "AllDirectionMotion"}, settingGroup
            )
            .withDisplayName("Sprint mode");
         GuiMoveScreenOption.setSprintModeSetting(guiMoveScreenOption, setting);
         GuiMoveScreenOption.setSprintJumpBoostSetting(
            guiMoveScreenOption,
            (BooleanValue)new BooleanValue(this, guiMoveScreenOption.getName() + "Jump sprint", false, settingGroup)
               .withDisplayName("Sprint jump boost motion")
         );
         GuiMoveScreenOption.setForwardMotionMultiplierSetting(
            guiMoveScreenOption,
            new DoubleValue(this, guiMoveScreenOption.getName() + "MotionMultiplierForward", 1.0, 0.0, 2.0, 2, settingGroup)
               .named("Motion multiplier forward in " + str)
         );
         GuiMoveScreenOption.setDiagonalMotionMultiplierSetting(
            guiMoveScreenOption,
            new DoubleValue(this, guiMoveScreenOption.getName() + "MotionMultiplierDiagonal", 1.0, 0.0, 2.0, 2, settingGroup)
               .named("Motion multiplier diagonal in " + str)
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
      this.toggleEventSubscription(36);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(33);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.activeScreenOption == GuiMoveScreenOption.OTHER_SCREENS) {
         GuiMoveScreenOption.getRotateOnlyAtClickSetting(this.activeScreenOption).setValue(true);
      }

      if (this.getMode().equals("Resprint") && this.canMoveInGui()) {
         if (this.isValidKeyCode(mc.f_58088711.f_15607202.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_15607202.m_31350030(), this.isKeyDownSafe(mc.f_58088711.f_15607202.m_31350030()));
         }

         if (this.isValidKeyCode(mc.f_58088711.f_46759128.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_46759128.m_31350030(), this.isKeyDownSafe(mc.f_58088711.f_46759128.m_31350030()));
         }

         if (this.isValidKeyCode(mc.f_58088711.f_25268871.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_25268871.m_31350030(), this.isKeyDownSafe(mc.f_58088711.f_25268871.m_31350030()));
         }

         if (this.isValidKeyCode(mc.f_58088711.f_20678369.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_20678369.m_31350030(), this.isKeyDownSafe(mc.f_58088711.f_20678369.m_31350030()));
         }

         if (this.isSneakEnabled() && this.isValidKeyCode(mc.f_58088711.f_89071996.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_89071996.m_31350030(), this.isKeyDownSafe(mc.f_58088711.f_89071996.m_31350030()));
         }

         if (this.isJumpEnabled() && this.isValidKeyCode(mc.f_58088711.f_94470987.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_94470987.m_31350030(), this.isKeyDownSafe(mc.f_58088711.f_94470987.m_31350030()));
         } else if (this.isValidKeyCode(mc.f_58088711.f_94470987.m_31350030())) {
            C_23708450.m_57566831(mc.f_58088711.f_94470987.m_31350030(), false);
         }
      }

      if (this.canMoveInGui() && this.isSneakMotionWhileMoving()) {
         event.setMoveForward((float)(event.getMoveForward() * 0.3));
         event.setMoveStrafe((float)(event.getMoveStrafe() * 0.3));
      }

      if (this.canMoveInGui() && this.getMode().equals("Intave")) {
         event.setSneak(true);
      }
   }

   @Override
   public void onPreUpdate() {
      this.activeScreenOption = this.resolveScreenOption(mc.f_70816363);
      if (!this.canMoveInGui()) {
         this.timeHelper.reset();
      } else {
         String str = this.getMode();
         switch (str) {
            case "Intave":
               if (!this.timeHelper.reached(300L)) {
                  break;
               }
            case "Basic":
               if (this.isValidKeyCode(mc.f_58088711.f_15607202.m_31350030())) {
                  C_23708450 keyBindForward = mc.f_58088711.f_15607202;
                  int n = mc.f_58088711.f_15607202.m_31350030();
                  keyBindForward.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.f_58088711.f_46759128.m_31350030())) {
                  C_23708450 keyBindBack = mc.f_58088711.f_46759128;
                  int n = mc.f_58088711.f_46759128.m_31350030();
                  keyBindBack.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.f_58088711.f_25268871.m_31350030())) {
                  C_23708450 keyBindRight = mc.f_58088711.f_25268871;
                  int n = mc.f_58088711.f_25268871.m_31350030();
                  keyBindRight.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.f_58088711.f_20678369.m_31350030())) {
                  C_23708450 keyBindLeft = mc.f_58088711.f_20678369;
                  int n = mc.f_58088711.f_20678369.m_31350030();
                  keyBindLeft.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.f_58088711.f_50204069.m_31350030())) {
                  C_23708450 keyBindSprint = mc.f_58088711.f_50204069;
                  int n = mc.f_58088711.f_50204069.m_31350030();
                  keyBindSprint.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.f_58088711.f_94470987.m_31350030())) {
                  if (this.isJumpEnabled()) {
                     C_23708450 keyBindJump = mc.f_58088711.f_94470987;
                     int n = mc.f_58088711.f_94470987.m_31350030();
                     keyBindJump.setPressed(this.isKeyDownSafe(n));
                  } else {
                     mc.f_58088711.f_94470987.setPressed(false);
                  }
               }

               if (this.isSneakEnabled() && this.isValidKeyCode(mc.f_58088711.f_89071996.m_31350030())) {
                  C_23708450 keyBindSneak = mc.f_58088711.f_89071996;
                  int n = mc.f_58088711.f_89071996.m_31350030();
                  keyBindSneak.setPressed(this.isKeyDownSafe(n));
               }
         }
      }
   }

   private boolean isValidKeyCode(int n) {
      return n > 0 && n < 256;
   }

   private boolean isKeyDownSafe(int n) {
      try {
         return KeyboardInputUtil.isKeyDown(n);
      } catch (Exception e) {
         return false;
      }
   }

   @Override
   public void onSprint(EventSprint event) {
      if (this.canMoveInGui()) {
         event.setSprintKeyDown(!this.getSprintMode().equals("None"));
         event.setForceSprint(this.getSprintMode().equals("AllDirection") && (!this.getMode().equals("Resprint") || mc.previousScreen != null));
      }
   }

   @Override
   public void onJumpSprint(EventSprint event) {
      if (this.canMoveInGui()) {
         event.setOmniJumpSprint(this.isSprintJumpBoostEnabled() && MoveUtil.isMoving());
      }
   }

   @Override
   public void onMotionSprint(EventSprint event) {
      if (this.canMoveInGui()) {
         event.setMotionSprint(this.getSprintMode().equals("AllDirectionMotion") && (!this.getMode().equals("Resprint") || mc.previousScreen != null));
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_43232316 && this.noInvPacket.getValue() && ((C_43232316)packet).m_16524218() == C_83211847.f_80764515) {
         event.cancel();
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (this.canMoveInGui() && mc.f_70816363 != null) {
         double d;
         if (RotationUtil.isNearCardinalYaw(mc.f_28396371.f_80130373)) {
            d = this.getForwardMotionMultiplier();
         } else {
            d = this.getDiagonalMotionMultiplier();
         }

         double d2 = d;
         if (this.getMode().equals("Intave") && this.timeHelper.reached(300L) && mc.f_28396371.f_47825615) {
            d2 = RotationUtil.isNearCardinalYaw((float)Math.toDegrees(MoveUtil.getDirection(mc.f_28396371.f_80130373))) ? 2.72 : 1.0;
         }

         event.setX(event.getX() * d2);
         event.setZ(event.getZ() * d2);
      }
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
      if (this.canMoveInGui() && this.getMode().equals("Intave")) {
         event.setDisableSneakSafeWalk(true);
      }
   }

   public boolean canRotateInGui() {
      return this.isRotateEnabled() && this.canMoveInGui();
   }

   public boolean canMoveInGui() {
      return mc.f_70816363 != null
         && (mc.f_28396371 != null && mc.f_28396371.f_47825615 || !this.isMoveOnlyOnGround())
         && (
            !ScreenStatics.NO_TOGGLE_SCREENS.contains(mc.f_70816363) && !(mc.f_70816363 instanceof ClickGuiScreen)
               || mc.f_70816363 instanceof ClickGuiScreen && !TextFieldComponent.anyFieldFocused
         )
         && this.activeScreenOption != null
         && this.activeScreenOption.isSelected();
   }

   private GuiMoveScreenOption resolveScreenOption(C_85740840 screen) {
      return screen == null
         ? null
         : (
            screen instanceof C_85589673
               ? GuiMoveScreenOption.INVENTORY
               : (
                  screen instanceof C_87711245
                     ? GuiMoveScreenOption.CONTAINER
                     : (screen instanceof C_72377497 ? GuiMoveScreenOption.DEATH_SCREEN : GuiMoveScreenOption.OTHER_SCREENS)
               )
         );
   }

   private boolean isMoveOnlyOnGround() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getMoveOnlyOnGroundSetting(this.activeScreenOption).getValue();
   }

   private String getMode() {
      return this.activeScreenOption == null ? "" : GuiMoveScreenOption.getModeSetting(this.activeScreenOption).getSelectedValue();
   }

   private boolean isSneakEnabled() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getSneakSetting(this.activeScreenOption).getValue();
   }

   private boolean isJumpEnabled() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getJumpSetting(this.activeScreenOption).getValue();
   }

   private boolean isRotateEnabled() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getRotateSetting(this.activeScreenOption).getValue();
   }

   public boolean isRotateOnlyWhileClicking() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getRotateOnlyAtClickSetting(this.activeScreenOption).getValue();
   }

   private boolean isSneakMotionWhileMoving() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getSneakMotionWhileMovingSetting(this.activeScreenOption).getValue();
   }

   private String getSprintMode() {
      return this.activeScreenOption == null ? "" : GuiMoveScreenOption.getSprintModeSetting(this.activeScreenOption).getSelectedValue();
   }

   private boolean isSprintJumpBoostEnabled() {
      return this.activeScreenOption != null && GuiMoveScreenOption.getSprintJumpBoostSetting(this.activeScreenOption).getValue();
   }

   private double getForwardMotionMultiplier() {
      return this.activeScreenOption == null ? 1.0 : GuiMoveScreenOption.getForwardMotionMultiplierSetting(this.activeScreenOption).getValue();
   }

   private double getDiagonalMotionMultiplier() {
      return this.activeScreenOption == null ? 1.0 : GuiMoveScreenOption.getDiagonalMotionMultiplierSetting(this.activeScreenOption).getValue();
   }
}
