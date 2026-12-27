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
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;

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
      showCompass2 = this.showCompass;
      BooleanValue booleanValue2 = showCompass2;
      this.posY = posYSetting.visibleWhen(() -> booleanValue2.getValue());
      Color color2 = new Color(125, 211, 252, 220);
      SettingGroup hud2 = this.hud;
      String str = "HudSelectedColor";
      ColorSetting colorSetting = new ColorSetting(this, str, color2, hud2);
      showCompass2 = this.showCompass;
      BooleanValue booleanValue3 = showCompass2;
      this.hudSelectedColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue3.getValue());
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
         if (!mc.player.isSprinting()) {
            return;
         }

         LivingEntity entity = this.findTargetEntity();
         if (entity == null || entity.damagedTimer > this.maxHurtTime.getValue()) {
            return;
         }

         Vec3d predictedPosition = entity.getPredictedPosition();
         Float f;
         if (this.displacementTargetBinding != null) {
            f = ClientManagers.rotationController.getCurrentRotation().yaw + this.displacementTargetBinding.degreeOffset;
         } else {
            f = ((KBDisplacementMode)this.mode.getAbstractSubMode()).computeDisplacementYaw(entity, predictedPosition);
         }

         if (f == null) {
            return;
         }

         LocalClientPlayerEntity thePlayer = mc.player;
         float f2 = f;
         double[] doubles = PlayerUtil.predictPlayerPosition(0, thePlayer, f2);
         Vec3d vec2 = new Vec3d(doubles[0], doubles[1], doubles[2]).add(0.0, mc.player.getEyeHeight(), 0.0);
         if (RotationUtil.getNearestPointOnEntityAt(vec2, entity, predictedPosition).distanceTo(vec2) <= this.getEffectiveAttackRange()) {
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
      int n = mc.options.attackKey.getPressTime() + event.getLeftClicks();
      if (n > 0) {
         this.timeHelper.reset();
      }

      if (this.pendingForceAttack) {
         if (mc.crosshairTarget != null && mc.crosshairTarget.entity instanceof LivingEntity && n == 0 && this.forceAttack.getValue()) {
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
      if (mc.world != null && mc.player != null && event.getKeyCode() != 0) {
         for (KBDisplacementHotkeyGroup group : (Iterable<KBDisplacementHotkeyGroup>)(Iterable)this.directionForceKeys.getEntries()) {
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
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.showCompass.getValue()) {
         int n = (int)(32.0 + (sr.getWidth() - 64) * this.posX.getValue() / 100.0);
         int n2 = (int)(32.0 + (sr.getHeight() - 64) * this.posY.getValue() / 100.0);
         GlStateManager.pushMatrix();
         GlStateManager.translatef(n, n2, 0.0F);
         GlStateManager.scaled(1.0 / sr.getScale(), 1.0 / sr.getScale(), 1.0);
         boolean flag = false;

         for (KBDisplacementHotkeyGroup group : (Iterable<KBDisplacementHotkeyGroup>)(Iterable)this.directionForceKeys.getEntries()) {
            KeybindSetting keybind = group.keybind;
            RandomizedRangeSettings degreeRange = KBDisplacementHotkeyGroup.getDegreeRange(group);
            int keyCode = keybind.getKeyCode();
            if (keyCode > 0) {
               if (!flag) {
                  GlStateManager.enableBlend();
                  GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                  GlStateManager.disableTexture();
                  GlStateManager.disableAlphaTest();
                  RenderUtil.drawRoundedRectOutline(-64.0F, -64.0F, 64.0F, 64.0F, 64.0F, 1, 2, -2894893);
                  GlStateManager.enableAlphaTest();
                  GlStateManager.enableTexture();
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

               int n6 = n5;
               RenderUtil.drawRoundedRectOutline(n3 - 20, n4 - 20, n3 + 20, n4 + 20, 6.0F, 1, 4, n6);
               String str = KeyboardInputUtil.getKeyDisplayName(keyCode).toUpperCase();
               if (str.length() > 5) {
                  str = str.substring(0, 5);
               }

               int stringWidth = mc.textRenderer.getWidth(str);
               float f2 = stringWidth <= 16 ? 2.0F : 1.0F;
               GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.pushMatrix();
               GlStateManager.translatef(n3, n4, 0.0F);
               GlStateManager.scalef(f2, f2, 1.0F);
               mc.textRenderer
                  .draw(str, f2 == 1.0F ? (int)(-stringWidth / 2.0F + 0.5F) : -stringWidth / 2.0F + 0.5F, f2 == 1.0F ? -3.0F : -3.5F, -788741, false);
               GlStateManager.popMatrix();
            }
         }

         GlStateManager.popMatrix();
         RenderUtil.resetGlColorState();
      }
   }

   private LivingEntity findTargetEntity() {
      if (this.onlyAtKillAuraTarget.getValue()) {
         return CombatTargetUtil.getActiveTarget();
      }

      if (!this.timeHelper.reached(250L)) {
         return null;
      }

      Rotation currentRotation = ClientManagers.rotationController.getCurrentRotation();
      double d = 0.0;
      double d2 = 4.0;
      HitResult hit = RayTraceUtil.rayTraceEntity(1.0F, currentRotation, d2, d);
      return hit != null && hit.entity instanceof LivingEntity ? CombatTargetUtil.getActiveTargetOrDefault((LivingEntity)hit.entity) : null;
   }

   private double getEffectiveAttackRange() {
      return ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         ? ClientManagers.moduleManager.killAura.currentRange
         : (
            ClientManagers.moduleManager.range.isCombatRangeActive()
               ? ClientManagers.moduleManager.range.getCurrentRange()
               : (mc.interactionManager.hasCreativeInventory() ? 4.5 : 3.0)
         );
   }
}
