package net.augustus.modules.combat;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventClick;
import net.augustus.events.EventKey;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.helper.DisplacementTargetBinding;
import net.augustus.modules.combat.helper.KnockbackTrajectoryUtil;
import net.augustus.modules.modes.kbdisplacement.ConstantKBDisplacementMode;
import net.augustus.modules.modes.kbdisplacement.DynamicKBDisplacementMode;
import net.augustus.modules.modes.kbdisplacement.KBDisplacementMode;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.DynamicSettingList;
import net.augustus.settings.KeybindSetting;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;
import java.util.List;

public class KBDisplacement extends Module implements ClickListener, AttackEntityListener, RenderListener, TickListener, KeyListener {
   public final ModeSetting mode;
   private final DynamicSettingList directionForceKeys;
   private final RandomizedRangeSettings pitchOffset;
   private final BooleanValue forceAttack;
   private final BooleanValue onlyAtKillAuraTarget;
   private final DoubleValue maxHurtTime;
   public final SettingGroup hud;
   public final BooleanValue showCompass;
   public final DoubleValue posX;
   public final DoubleValue posY;
   public final ColorSetting hudSelectedColor;
   public final BooleanValue debug;
   public DisplacementTargetBinding displacementTargetBinding;
   private boolean displacing;
   private boolean pendingForceAttack;
   private Rotation savedRotation;
   private final TimeHelper timeHelper;
   private final int hudBoxBackgroundColor;
   private final int hudBoxBorderColor;

   public KBDisplacement() {
      super("KBDisplacement", "KnockbackVerschiebung", new Color(255, 140, 0), Categorys.COMBAT);
      BiFunction[] biFunctions = new BiFunction[]{ConstantKBDisplacementMode.factory(), DynamicKBDisplacementMode.factory()};
      this.mode = new ModeSetting(this, "Mode", "Constant", biFunctions);
      this.directionForceKeys = new DynamicSettingList(this, "DirectionForceKeys", n -> {
         KBDisplacementHotkeyGroup group = new KBDisplacementHotkeyGroup(this, "Hotkey_" + n, true);
         group.setKeybind(new KeybindSetting(this, "Key_" + n, group));
         group.setDegreeRange(new RandomizedRangeSettings(this, "Degree_" + n, 80.0, 100.0, -180.0, 180.0, 2, group));
         return group;
      }, 0, 6);
      this.pitchOffset = new RandomizedRangeSettings(this, "PitchOffset", -5.0, 5.0, -90.0, 90.0, 2);
      this.forceAttack = new BooleanValue(this, "ForceAttack", true);
      this.onlyAtKillAuraTarget = new BooleanValue(this, "OnlyAtKillAuraTarget", false);
      this.maxHurtTime = new DoubleValue(this, "MaxHurtTime", 0.0, 0.0, 4.0, 0);
      this.hud = new SettingGroup(this, "HUD", true);
      this.showCompass = new BooleanValue(this, "ShowCompass", true, this.hud);
      DoubleValue posXSetting = new DoubleValue(this, "PosX", 50.0, 0.0, 100.0, 2, this.hud);
      BooleanValue showCompass2 = this.showCompass;
      BooleanValue booleanValue = showCompass2;
      this.posX = posXSetting.visibleWhen(() -> booleanValue.getValue());
      DoubleValue posYSetting = new DoubleValue(this, "PosY", 50.0, 0.0, 100.0, 2, this.hud);
      final BooleanValue showCompass3 = this.showCompass;
      this.posY = posYSetting.visibleWhen(() -> showCompass3.getValue());
      Color color2 = new Color(125, 211, 252, 220);
      SettingGroup hud2 = this.hud;
      String str = "HudSelectedColor";
      ColorSetting colorSetting = new ColorSetting(this, str, color2, hud2);
      final BooleanValue showCompass4 = this.showCompass;
      this.hudSelectedColor = (ColorSetting)colorSetting.withVisibility(() -> showCompass4.getValue());
      this.debug = new BooleanValue(this, "Debug", false);
      this.displacementTargetBinding = null;
      this.displacing = false;
      this.pendingForceAttack = false;
      this.timeHelper = new TimeHelper();
      this.hudBoxBackgroundColor = new Color(20, 23, 28, 235).getRGB();
      this.hudBoxBorderColor = new Color(48, 48, 48, 255).getRGB();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.displacementTargetBinding = null;
      this.displacing = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40, 100000);
      this.toggleEventSubscription(7, 100010);
      this.toggleEventSubscription(14);
   }

   @Override
   public void onEarlyTick() {
      if (!this.displacing) {
         if (!mc.f_28396371.m_27780286()) {
            return;
         }

         C_74425583 entity = this.findTargetEntity();
         if (entity == null || entity.f_51635995 > this.maxHurtTime.getValue()) {
            return;
         }

         C_94584382 predictedPosition = entity.getPredictedPosition();
         Float f;
         if (this.displacementTargetBinding != null) {
            f = ClientManagers.rotationController.getCurrentRotation().yaw + this.displacementTargetBinding.degreeOffset;
         } else {
            f = ((KBDisplacementMode)this.mode.getAbstractSubMode()).computeDisplacementYaw(entity, predictedPosition);
         }

         if (f == null) {
            return;
         }

         C_57778754 thePlayer = mc.f_28396371;
         float f2 = f;
         double[] doubles = PlayerUtil.predictPlayerPosition(0, thePlayer, f2);
         C_94584382 vec2 = new C_94584382(doubles[0], doubles[1], doubles[2]).m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
         if (RotationUtil.getNearestPointOnEntityAt(vec2, entity, predictedPosition).m_74339345(vec2) <= this.getEffectiveAttackRange()) {
            this.savedRotation = ClientManagers.rotationController.getCurrentRotation();
            ClientManagers.rotationController
               .requestRotation(
                  RotationUtil.applyGcdFix(
                     f,
                     (float)(ClientManagers.rotationController.getCurrentRotation().pitch + this.pitchOffset.nextValue()),
                     ClientManagers.rotationController.getPreviousRotation()
                  ),
                  -100,
                  this
               );
            this.displacing = true;
            this.displacementTargetBinding = null;
            if (this.debug.getValue()) {
               StringBuilder sb = new StringBuilder().append("Displaced knockback by: ");
               float f3 = f;
               this.sendChatMessage(sb.append(KnockbackTrajectoryUtil.calculateKnockbackAngleDelta(predictedPosition, f3)).toString());
            }
         }
      } else {
         Rotation savedRotation2 = this.savedRotation;
         ClientManagers.rotationController.requestRotation(savedRotation2, -100, this);
         this.displacing = false;
      }
   }

   @Override
   public void onClick(EventClick event) {
      int n = mc.f_58088711.f_16700522.getPressTime() + event.getLeftClicks();
      if (n > 0) {
         this.timeHelper.reset();
      }

      if (this.pendingForceAttack) {
         if (mc.f_81460813 != null && mc.f_81460813.f_38514196 instanceof C_74425583 && n == 0 && this.forceAttack.getValue()) {
            event.addLeftClicks(1);
         }

         this.pendingForceAttack = false;
      }

      if (this.displacing) {
         this.pendingForceAttack = true;
      }
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
   }

   @Override
   public void onToggleKey(EventKey event) {
      if (mc.f_26407825 != null && mc.f_28396371 != null && event.getKeyCode() != 0) {
         for (KBDisplacementHotkeyGroup group : (Iterable<KBDisplacementHotkeyGroup>)(List)this.directionForceKeys.getEntries()) {
            if (event.getKeyCode() == group.keybind.getKeyCode()) {
               if (this.displacementTargetBinding != null && this.displacementTargetBinding.kbDisplacementHotkeyGroup == group) {
                  this.displacementTargetBinding = null;
               } else {
                  this.displacementTargetBinding = new DisplacementTargetBinding(group, (float)KBDisplacementHotkeyGroup.getDegreeRange(group).nextValue());
               }
               break;
            }
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (this.showCompass.getValue()) {
         int n = (int)(32.0 + (sr.m_39119333() - 64) * this.posX.getValue() / 100.0);
         int n2 = (int)(32.0 + (sr.m_16103615() - 64) * this.posY.getValue() / 100.0);
         C_37925375.m_55305366();
         C_37925375.m_36201038(n, n2, 0.0F);
         C_37925375.m_55521633(1.0 / sr.m_51467571(), 1.0 / sr.m_51467571(), 1.0);
         boolean flag = false;

         for (KBDisplacementHotkeyGroup group : (Iterable<KBDisplacementHotkeyGroup>)(List)this.directionForceKeys.getEntries()) {
            KeybindSetting keybind = group.keybind;
            RandomizedRangeSettings degreeRange = KBDisplacementHotkeyGroup.getDegreeRange(group);
            int keyCode = keybind.getKeyCode();
            if (keyCode > 0) {
               if (!flag) {
                  C_37925375.m_94088189();
                  C_37925375.m_55656894(770, 771, 1, 0);
                  C_37925375.m_52015173();
                  C_37925375.m_34926523();
                  RenderUtil.drawRoundedRectOutline(-64.0F, -64.0F, 64.0F, 64.0F, 64.0F, 1, 2, -2894893);
                  C_37925375.m_65692258();
                  C_37925375.m_33736929();
                  flag = true;
               }

               float lastValue = (float)degreeRange.getLastValue();
               double d = Math.toRadians(lastValue);
               int n3 = (int)Math.round(64.0 * Math.sin(d));
               int n4 = (int)Math.round(-64.0 * Math.cos(d));
               boolean flag2 = this.displacementTargetBinding != null && this.displacementTargetBinding.degreeOffset == lastValue;
               RenderUtil.drawRoundedRect(n3 - 18, n4 - 18, n3 + 18, n4 + 18, 6.0F, 1, this.hudBoxBackgroundColor);
               int n5;
               if (flag2) {
                  n5 = this.hudSelectedColor.getColorInt(0);
               } else {
                  n5 = this.hudBoxBorderColor;
               }

               RenderUtil.drawRoundedRectOutline(n3 - 20, n4 - 20, n3 + 20, n4 + 20, 6.0F, 1, 4, n5);
               String str = KeyboardInputUtil.getKeyDisplayName(keyCode).toUpperCase();
               if (str.length() > 5) {
                  str = str.substring(0, 5);
               }

               int stringWidth = mc.f_21497584.m_09235706(str);
               float f2 = stringWidth <= 16 ? 2.0F : 1.0F;
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               C_37925375.m_55305366();
               C_37925375.m_36201038(n3, n4, 0.0F);
               C_37925375.m_77345436(f2, f2, 1.0F);
               mc.f_21497584
                  .m_11445413(str, f2 == 1.0F ? (int)(-stringWidth / 2.0F + 0.5F) : -stringWidth / 2.0F + 0.5F, f2 == 1.0F ? -3.0F : -3.5F, -788741, false);
               C_37925375.m_23590488();
            }
         }

         C_37925375.m_23590488();
         RenderUtil.resetGlColorState();
      }
   }

   private C_74425583 findTargetEntity() {
      if (this.onlyAtKillAuraTarget.getValue()) {
         return CombatTargetUtil.getActiveTarget();
      } else if (!this.timeHelper.reached(250L)) {
         return null;
      } else {
         Rotation currentRotation = ClientManagers.rotationController.getCurrentRotation();
         double d = 0.0;
         double d2 = 4.0;
         C_24654288 hit = RayTraceUtil.rayTraceEntity(1.0F, currentRotation, d2, d);
         return hit != null && hit.f_38514196 instanceof C_74425583 ? CombatTargetUtil.getActiveTargetOrDefault((C_74425583)hit.f_38514196) : null;
      }
   }

   private double getEffectiveAttackRange() {
      return ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         ? ClientManagers.moduleManager.killAura.currentRange
         : (
            ClientManagers.moduleManager.range.isCombatRangeActive()
               ? ClientManagers.moduleManager.range.getCurrentRange()
               : (mc.f_17639899.m_87073809() ? 4.5 : 3.0)
         );
   }
}
