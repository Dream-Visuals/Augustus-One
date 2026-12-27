package net.augustus.modules.legit;

import java.awt.Color;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMouseMove;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.EntityRotationModule;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.LookDownDisableSettings;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.settings.WeaponFilterSettings;
import net.augustus.utils.TickCounter;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.math.RandomNumberGenerator;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AimBot extends EntityRotationModule implements LoadWorldListener, TickListener, MouseMoveListener {
   public final DoubleValue preAimRange = new DoubleValue(this, "PreAimRange", 5.0, 0.0, 10.0, 1);
   public final DoubleValue ownYawMul = new DoubleValue(this, "OwnYawMul", 1.0, 0.0, 1.0, 2);
   public final DoubleValue ownPitchMul = new DoubleValue(this, "OwnPitchMul", 1.0, 0.0, 1.0, 2);
   public final DoubleValue assistYawMul = new DoubleValue(this, "AssistYawMul", 0.5, 0.0, 1.0, 2);
   public final DoubleValue assistPitchMul = new DoubleValue(this, "AssistPitchMul", 0.5, 0.0, 1.0, 2);
   public final DoubleValue yawFov = (DoubleValue)new DoubleValue(this, "YawFov", 45.0, 0.0, 180.0, 0).markVisualOnly();
   public final DoubleValue pitchFov = (DoubleValue)new DoubleValue(this, "PitchFov", 26.0, 0.0, 180.0, 0).markVisualOnly();
   public final BooleanValue click = (BooleanValue)new BooleanValue(this, "Click", true).markVisualOnly();
   public final BooleanValue diggingCheck = (BooleanValue)new BooleanValue(this, "DiggingCheck", true).markVisualOnly();
   private final DoubleValue aimTickDelayAfterDigging;
   private final TargetSelectionSettings targetSelectionSettings;
   private final BooleanValue selectTargetThroughWalls;
   private final WeaponFilterSettings weaponFilterSettings;
   private final LookDownDisableSettings lookDownDisableSettings;
   private final TickCounter tickCounter;
   public C_74425583 target;
   private long lastFrameTimeMs;
   private long lastTickTimeMs;
   private int tickDurationMs;
   private final double[] assistDeltaRemainder;
   private final double[] ownDeltaRemainder;
   private final double[] accumulatedMouseDelta;
   private final int[] appliedMouseDelta;
   private int[] targetMouseDelta;

   public AimBot() {
      super("AimBot", "Ziehlhilfe", new Color(66, 135, 245), Categorys.LEGIT);
      DoubleValue aimTickDelayAfterDigging2 = new DoubleValue(this, "Aim tick delay after digging", 0.0, 0.0, 20.0, 0);
      BooleanValue diggingCheck2 = this.diggingCheck;
      this.aimTickDelayAfterDigging = (DoubleValue)aimTickDelayAfterDigging2.visibleWhen(() -> diggingCheck2.getValue()).markVisualOnly();
      this.targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter()).withSorting();
      this.selectTargetThroughWalls = new BooleanValue(this, "SelectTargetThroughWalls", true);
      this.weaponFilterSettings = new WeaponFilterSettings(this);
      this.lookDownDisableSettings = new LookDownDisableSettings(this);
      this.tickCounter = new TickCounter();
      this.target = null;
      this.lastFrameTimeMs = 0L;
      this.lastTickTimeMs = 0L;
      this.tickDurationMs = 0;
      this.assistDeltaRemainder = new double[2];
      this.ownDeltaRemainder = new double[2];
      this.accumulatedMouseDelta = new double[2];
      this.appliedMouseDelta = new int[2];
      this.targetMouseDelta = new int[2];
   }

   @Override
   public void onEnable() {
      this.moveFixInRotationModule.setValue(true);
      this.moveFixInRotationModule.withVisibility(() -> false);
      String str = "None";
      this.silentMoveFix.setSelectedValue(str);
      this.rotating = true;
      super.onEnable();
      this.target = null;
      this.lastFrameTimeMs = System.currentTimeMillis();
      this.lastTickTimeMs = System.currentTimeMillis();
      this.targetMouseDelta[0] = 0;
      this.targetMouseDelta[1] = 0;
      this.appliedMouseDelta[0] = this.appliedMouseDelta[1] = 0;
      this.accumulatedMouseDelta[0] = this.accumulatedMouseDelta[1] = 0.0;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.target = null;
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(19);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
      if (ClientManagers.moduleManager.freelook.isToggled()) {
         event.setDeltaX(0);
         event.setDeltaY(0);
      }

      if (mc.f_28396371 != null
         && !mc.f_28396371.f_42219270
         && mc.f_28396371.f_41909716 > 20
         && this.target != null
         && mc.isNotInGui()
         && (!this.click.getValue() || mc.f_58088711.f_16700522.m_70603120())) {
         AutoRod autoRod = ClientManagers.moduleManager.autoRod;
         if (!ClientManagers.rotationController.isOwnedBy(autoRod) && this.passesDiggingCheck()) {
            int n = (int)(System.currentTimeMillis() - this.lastFrameTimeMs);
            C_74425583 target2 = this.target;
            float wrappedYaw = this.getWrappedYaw();
            Rotation rotation = new Rotation(wrappedYaw, this.getPitch());
            float partialTicks = event.getPartialTicks();
            float f = 180.0F;
            Rotation rotation3 = this.calculateSmoothRotationToEntity(target2, rotation, partialTicks, 180.0F, f);
            if (rotation3 == null) {
               return;
            }

            float yaw = rotation3.yaw;
            float pitch = rotation3.pitch;
            partialTicks = this.getWrappedYaw();
            int[] ints = RotationUtil.computeMouseDeltas(yaw, pitch, partialTicks, this.getPitch());
            double d = (double)this.targetMouseDelta[0] / this.tickDurationMs * n;
            double d2 = (double)this.targetMouseDelta[1] / this.tickDurationMs * n;
            this.accumulatedMouseDelta[0] = this.accumulatedMouseDelta[0] + d;
            this.accumulatedMouseDelta[1] = this.accumulatedMouseDelta[1] + d2;
            int n2 = (int)Math.round(this.accumulatedMouseDelta[0] - this.appliedMouseDelta[0]);
            int n3 = (int)Math.round(this.accumulatedMouseDelta[1] - this.appliedMouseDelta[1]);
            this.appliedMouseDelta[0] = this.appliedMouseDelta[0] + n2;
            this.appliedMouseDelta[1] = this.appliedMouseDelta[1] + n3;
            if (event.getDeltaX() != 0) {
               int n4 = ints[0];
               if (n4 < 0) {
                  if (n4 - event.getDeltaX() <= n4) {
                     double d4 = event.getDeltaX() * this.assistYawMul.getValue() + this.assistDeltaRemainder[0];
                     int n5 = (int)Math.round(d4);
                     event.setDeltaX(n5);
                     this.assistDeltaRemainder[0] = d4 - n5;
                  }
               } else if (n4 - event.getDeltaX() >= n4) {
                  double d6 = event.getDeltaX() * this.assistYawMul.getValue() + this.assistDeltaRemainder[0];
                  int n6 = (int)Math.round(d6);
                  event.setDeltaX(n6);
                  this.assistDeltaRemainder[0] = d6 - n6;
               }
            }

            if (event.getDeltaY() != 0) {
               int n7 = ints[1];
               if (n7 < 0) {
                  if (n7 - event.getDeltaY() <= n7) {
                     double d8 = event.getDeltaY() * this.assistPitchMul.getValue() + this.assistDeltaRemainder[1];
                     int n8 = (int)Math.round(d8);
                     event.setDeltaY(n8);
                     this.assistDeltaRemainder[1] = d8 - n8;
                  }
               } else if (n7 - event.getDeltaY() >= n7) {
                  double d10 = event.getDeltaY() * this.assistPitchMul.getValue() + this.assistDeltaRemainder[1];
                  int n9 = (int)Math.round(d10);
                  event.setDeltaY(n9);
                  this.assistDeltaRemainder[1] = d10 - n9;
               }
            }

            double d12 = event.getDeltaX() * this.ownYawMul.getValue() + this.ownDeltaRemainder[0];
            int n10 = (int)Math.round(d12);
            event.setDeltaX(n10);
            this.ownDeltaRemainder[0] = d12 - n10;
            double d14 = event.getDeltaY() * this.ownPitchMul.getValue() + this.ownDeltaRemainder[1];
            int n11 = (int)Math.round(d14);
            event.setDeltaY(n11);
            this.ownDeltaRemainder[1] = d14 - n11;
            event.setDeltaX(n2 + event.getDeltaX());
            event.setDeltaY(n3 + event.getDeltaY());
         }
      }

      this.lastFrameTimeMs = System.currentTimeMillis();
   }

   @Override
   public void onPreTick() {
      this.tickDurationMs = (int)Math.abs(this.lastTickTimeMs - System.currentTimeMillis());
      this.lastTickTimeMs = System.currentTimeMillis();
      this.appliedMouseDelta[0] = this.appliedMouseDelta[1] = 0;
      this.accumulatedMouseDelta[0] = this.accumulatedMouseDelta[1] = 0.0;
      this.firstRotationTick = true;
   }

   @Override
   public void onLateTick() {
      this.tickCounter.increment();
      C_74425583 target2 = this.target;
      this.targetSelectionSettings.setCurrentTarget(target2);
      this.target = null;
      if (mc.isNotInGui()
         && (!this.click.getValue() || mc.f_58088711.f_16700522.m_70603120())
         && this.weaponFilterSettings.isHeldItemAllowed()
         && !this.lookDownDisableSettings.shouldDisable()) {
         this.target = this.findTarget();
         if (this.target != null) {
            RandomNumberGenerator instance = DefaultRandomGenerator.instance;
            float f = instance.nextSecureFloat(this.yawSpeedInRotationModule.getMinValue(), this.yawSpeedInRotationModule.getMaxValue()) / 2.0F;
            instance = DefaultRandomGenerator.instance;
            float f2 = instance.nextSecureFloat(this.pitchSpeedInRotationModule.getMinValue(), this.pitchSpeedInRotationModule.getMaxValue()) / 2.0F;
            C_74425583 target3 = this.target;
            float wrappedYaw = this.getWrappedYaw();
            Rotation rotation3 = this.calculateSmoothRotationToEntity(target3, new Rotation(wrappedYaw, this.getPitch()), 1.0F, f, f2);
            float yaw = rotation3.yaw;
            float pitch = rotation3.pitch;
            wrappedYaw = this.getWrappedYaw();
            this.targetMouseDelta = RotationUtil.computeMouseDeltas(yaw, pitch, wrappedYaw, this.getPitch());
            System.out.println(Arrays.toString(this.targetMouseDelta));
            return;
         }
      }

      this.targetMouseDelta[0] = 0;
      this.targetMouseDelta[1] = 1;
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.target = null;
      this.targetSelectionSettings.setCurrentTarget((C_42232651)null);
   }

   private float getWrappedYaw() {
      float realYaw = Augustus.getInstance().getYawPitchHelper().realYaw;

      while (mc.f_28396371.f_80130373 - realYaw >= 180.0F) {
         realYaw += 360.0F;
      }

      while (mc.f_28396371.f_80130373 - realYaw < -180.0F) {
         realYaw -= 360.0F;
      }

      return realYaw;
   }

   private float getPitch() {
      return Augustus.getInstance().getYawPitchHelper().realPitch;
   }

   private boolean passesDiggingCheck() {
      boolean flag = this.diggingCheck.getValue()
         && mc.f_58088711.f_16700522.m_70603120()
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456;
      if (flag) {
         this.tickCounter.reset();
      }

      return this.tickCounter.hasReached(this.aimTickDelayAfterDigging.getValue()) && !flag;
   }

   private C_74425583 findTarget() {
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.f_26407825.f_97717459);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelectionSettings.getTargetFilter());
      entityTargetSelector = entityTargetSelector.throughWalls(this.selectTargetThroughWalls.getValue());
      entityTargetSelector = entityTargetSelector.maxDistance(this.preAimRange.getValue());
      entityTargetSelector = entityTargetSelector.withinFov(this.yawFov.getValue(), this.pitchFov.getValue()).filterFocus();
      ToDoubleFunction toDoubleFunction = this.targetSelectionSettings
         .createTargetComparatorKey(
            new Rotation(mc.f_28396371.f_80130373, mc.f_28396371.f_03549461),
            ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0
         );
      Optional optional = entityTargetSelector.sortBy(toDoubleFunction).findBest();
      return optional.isPresent() && optional.get() instanceof C_74425583 ? (C_74425583)optional.get() : null;
   }
}
