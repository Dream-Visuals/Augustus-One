package net.augustus.modules.player;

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
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.DeathScreen;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Status;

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
         if (this.isValidKeyCode(mc.options.forwardKey.getKeyCode())) {
            KeyBinding.set(mc.options.forwardKey.getKeyCode(), this.isKeyDownSafe(mc.options.forwardKey.getKeyCode()));
         }

         if (this.isValidKeyCode(mc.options.backKey.getKeyCode())) {
            KeyBinding.set(mc.options.backKey.getKeyCode(), this.isKeyDownSafe(mc.options.backKey.getKeyCode()));
         }

         if (this.isValidKeyCode(mc.options.rightKey.getKeyCode())) {
            KeyBinding.set(mc.options.rightKey.getKeyCode(), this.isKeyDownSafe(mc.options.rightKey.getKeyCode()));
         }

         if (this.isValidKeyCode(mc.options.leftKey.getKeyCode())) {
            KeyBinding.set(mc.options.leftKey.getKeyCode(), this.isKeyDownSafe(mc.options.leftKey.getKeyCode()));
         }

         if (this.isSneakEnabled() && this.isValidKeyCode(mc.options.sneakKey.getKeyCode())) {
            KeyBinding.set(mc.options.sneakKey.getKeyCode(), this.isKeyDownSafe(mc.options.sneakKey.getKeyCode()));
         }

         if (this.isJumpEnabled() && this.isValidKeyCode(mc.options.jumpKey.getKeyCode())) {
            KeyBinding.set(mc.options.jumpKey.getKeyCode(), this.isKeyDownSafe(mc.options.jumpKey.getKeyCode()));
         } else if (this.isValidKeyCode(mc.options.jumpKey.getKeyCode())) {
            KeyBinding.set(mc.options.jumpKey.getKeyCode(), false);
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
      this.activeScreenOption = this.resolveScreenOption(mc.screen);
      if (!this.canMoveInGui()) {
         this.timeHelper.reset();
      } else {
         switch (this.getMode()) {
            case "Intave":
               if (!this.timeHelper.reached(300L)) {
                  break;
               }
            case "Basic":
               if (this.isValidKeyCode(mc.options.forwardKey.getKeyCode())) {
                  KeyBinding keyBindForward = mc.options.forwardKey;
                  int n = mc.options.forwardKey.getKeyCode();
                  keyBindForward.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.options.backKey.getKeyCode())) {
                  KeyBinding keyBindBack = mc.options.backKey;
                  int n = mc.options.backKey.getKeyCode();
                  keyBindBack.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.options.rightKey.getKeyCode())) {
                  KeyBinding keyBindRight = mc.options.rightKey;
                  int n = mc.options.rightKey.getKeyCode();
                  keyBindRight.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.options.leftKey.getKeyCode())) {
                  KeyBinding keyBindLeft = mc.options.leftKey;
                  int n = mc.options.leftKey.getKeyCode();
                  keyBindLeft.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.options.sprintKey.getKeyCode())) {
                  KeyBinding keyBindSprint = mc.options.sprintKey;
                  int n = mc.options.sprintKey.getKeyCode();
                  keyBindSprint.setPressed(this.isKeyDownSafe(n));
               }

               if (this.isValidKeyCode(mc.options.jumpKey.getKeyCode())) {
                  if (this.isJumpEnabled()) {
                     KeyBinding keyBindJump = mc.options.jumpKey;
                     int n = mc.options.jumpKey.getKeyCode();
                     keyBindJump.setPressed(this.isKeyDownSafe(n));
                  } else {
                     mc.options.jumpKey.setPressed(false);
                  }
               }

               if (this.isSneakEnabled() && this.isValidKeyCode(mc.options.sneakKey.getKeyCode())) {
                  KeyBinding keyBindSneak = mc.options.sneakKey;
                  int n = mc.options.sneakKey.getKeyCode();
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
      Packet packet = event.getPacket();
      if (packet instanceof ClientStatusC2SPacket
         && this.noInvPacket.getValue()
         && ((ClientStatusC2SPacket)packet).getStatus() == Status.OPEN_INVENTORY_ACHIEVEMENT) {
         event.cancel();
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (this.canMoveInGui() && mc.screen != null) {
         double d;
         if (RotationUtil.isNearCardinalYaw(mc.player.yaw)) {
            d = this.getForwardMotionMultiplier();
         } else {
            d = this.getDiagonalMotionMultiplier();
         }

         double d2 = d;
         if (this.getMode().equals("Intave") && this.timeHelper.reached(300L) && mc.player.onGround) {
            d2 = RotationUtil.isNearCardinalYaw((float)Math.toDegrees(MoveUtil.getDirection(mc.player.yaw))) ? 2.72 : 1.0;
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
      return mc.screen != null
         && (mc.player != null && mc.player.onGround || !this.isMoveOnlyOnGround())
         && (
            !Screen.NO_TOGGLE_SCREENS.contains(mc.screen) && !(mc.screen instanceof ClickGuiScreen)
               || mc.screen instanceof ClickGuiScreen && !TextFieldComponent.anyFieldFocused
         )
         && this.activeScreenOption != null
         && this.activeScreenOption.isSelected();
   }

   private GuiMoveScreenOption resolveScreenOption(Screen screen) {
      return screen == null
         ? null
         : (
            screen instanceof SurvivalInventoryScreen
               ? GuiMoveScreenOption.INVENTORY
               : (
                  screen instanceof InventoryMenuScreen
                     ? GuiMoveScreenOption.CONTAINER
                     : (screen instanceof DeathScreen ? GuiMoveScreenOption.DEATH_SCREEN : GuiMoveScreenOption.OTHER_SCREENS)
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
