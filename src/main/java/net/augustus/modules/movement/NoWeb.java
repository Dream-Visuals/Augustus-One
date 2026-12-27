package net.augustus.modules.movement;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.modes.noweb.IgnoreNoWebMode;
import net.augustus.modules.modes.noweb.Intave1473b2NoWebMode;
import net.augustus.modules.modes.noweb.Intave1477NoWebMode;
import net.augustus.modules.modes.noweb.Intave2NoWebMode;
import net.augustus.modules.modes.noweb.Intave3NoWebMode;
import net.augustus.modules.modes.noweb.IntaveNoWebMode;
import net.augustus.modules.modes.noweb.IntaveOldNoWebMode;
import net.augustus.modules.modes.noweb.MotionModifierNoWebMode;
import net.augustus.modules.modes.noweb.Polar1NoWebMode;
import net.augustus.modules.modes.noweb.SolidNoWebMode;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_71827890;

public class NoWeb extends Module implements MoveEntityListener, MoveInputListener, UpdateListener, PacketListener {
   public final ModeSetting modes;
   public final BooleanValue noDown;
   private final BooleanValue noNoDownWhileVelocity;
   public final BooleanValue upDown;
   private final BooleanValue noHorizontalMoveWhileUpAndDown;
   public final DoubleValue upSpeed;
   public final DoubleValue downSpeed;
   public final TimeHelper blockPlaceTimer;
   private final TimeHelper inWebTimer;

   public NoWeb() {
      super("NoWeb", "KeineSpinnenweben", new Color(179, 252, 255), Categorys.MOVEMENT);
      BiFunction[] biFunctions = new BiFunction[]{
         (obj, obj2) -> new Intave1477NoWebMode((NoWeb)obj, (SettingGroup)obj2),
         (obj3, obj4) -> new Intave1473b2NoWebMode((NoWeb)obj3, (SettingGroup)obj4),
         (obj5, obj6) -> new Intave3NoWebMode((NoWeb)obj5, (SettingGroup)obj6),
         (obj7, obj8) -> new Intave2NoWebMode((NoWeb)obj7, (SettingGroup)obj8),
         (obj9, obj10) -> new IntaveNoWebMode((NoWeb)obj9, (SettingGroup)obj10),
         (obj11, obj12) -> new IntaveOldNoWebMode((NoWeb)obj11, (SettingGroup)obj12),
         (obj13, obj14) -> new IgnoreNoWebMode((NoWeb)obj13, (SettingGroup)obj14),
         (obj15, obj16) -> new SolidNoWebMode((NoWeb)obj15, (SettingGroup)obj16),
         (obj17, obj18) -> new Polar1NoWebMode((NoWeb)obj17, (SettingGroup)obj18)
      };
      this.modes = new ModeSetting(this, "Modes", "Intave", biFunctions)
         .enableCustomModes((obj19, obj20, obj21) -> new MotionModifierNoWebMode((NoWeb)obj19, (SettingGroup)obj20, (String)obj21));
      BooleanValue booleanValue = new BooleanValue(this, "NoDown", false);
      SettingVisibilityCondition condition = () -> !this.modes.getSelectedValue().equals("Ignore") && !this.modes.getSelectedValue().equals("Solid");
      this.noDown = (BooleanValue)booleanValue.withVisibility(condition);
      this.noNoDownWhileVelocity = (BooleanValue)new BooleanValue(this, "NoNoDownWhileVelocity", false)
         .withVisibility(() -> this.isNoNoDownWhileVelocityVisible());
      this.upDown = (BooleanValue)new BooleanValue(this, "UpDown", false).withVisibility(() -> this.isUpDownVisible());
      BooleanValue booleanValue4 = new BooleanValue(this, "NoHorizontalMoveWhileUpAndDown", false);
      SettingVisibilityCondition condition4 = () -> this.upDown.getValue() && this.upDown.isVisible();
      this.noHorizontalMoveWhileUpAndDown = (BooleanValue)booleanValue4.withVisibility(condition4);
      this.upSpeed = new DoubleValue(this, "UpSpeed", 2.4, 0.01, 4.0, 2).visibleWhen(() -> this.isUpSpeedVisible());
      DoubleValue downSpeedSetting = new DoubleValue(this, "DownSpeed", 2.4, 0.01, 4.0, 2);
      SettingVisibilityCondition condition6 = () -> this.upDown.getValue()
         && !this.modes.getSelectedValue().equals("Ignore")
         && !this.modes.getSelectedValue().equals("Solid");
      this.downSpeed = downSpeedSetting.visibleWhen(condition6);
      this.blockPlaceTimer = new TimeHelper();
      this.inWebTimer = new TimeHelper();
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         mc.f_28396371.setSpeedInAir(0.02F);
         mc.f_28396371.setSpeedOnGround(0.1F);
      }
   }

   @Override
   public void onDisable() {
      if (mc.f_28396371 != null) {
         mc.f_28396371.setSpeedInAir(0.02F);
         mc.f_28396371.setSpeedOnGround(0.1F);
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPreUpdate() {
      this.setSuffix(this.modes.getSelectedValue());
      if (!mc.f_28396371.isInWeb()) {
         this.inWebTimer.reset();
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.noHorizontalMoveWhileUpAndDown.getValue() && this.upDown.getValue() && this.inWebTimer.reached(200L) && (event.isJump() || event.isSneak())) {
         event.setMoveForward(0.0F);
         event.setMoveStrafe(0.0F);
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (mc.f_28396371.isInWeb()
         && this.noDown.getValue()
         && mc.f_28396371.f_35148123 < 0.0
         && (!this.upDown.getValue() || !mc.f_58088711.f_89071996.m_70603120())
         && (mc.f_28396371.f_51635995 <= 0 || !this.noNoDownWhileVelocity.getValue())) {
         event.setY(0.0);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_18902094) {
         C_18902094 packet2 = (C_18902094)packet;
         if (packet2.m_16292275() < 5 && packet2.m_52538235() != null && packet2.m_52538235().m_23235460() instanceof C_71827890) {
            this.blockPlaceTimer.reset();
         }
      }
   }

   private boolean isUpSpeedVisible() {
      return this.upDown.getValue() && !this.modes.getSelectedValue().equals("Ignore") && !this.modes.getSelectedValue().equals("Solid");
   }

   private boolean isUpDownVisible() {
      return !this.modes.getSelectedValue().equals("Ignore") && !this.modes.getSelectedValue().equals("Solid");
   }

   private boolean isNoNoDownWhileVelocityVisible() {
      return this.noDown.isVisible() && this.noDown.getValue();
   }
}
