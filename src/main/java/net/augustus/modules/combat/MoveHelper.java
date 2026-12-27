package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSound;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SoundListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.MoveHelperModeOption;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult.Type;

public class MoveHelper extends Module implements LoadWorldListener, MoveInputListener, AttackEntityListener, TickListener, SoundListener {
   private boolean shouldHitSelect = false;
   public final MultiOptionSetting modes = (MultiOptionSetting)new MultiOptionSetting(this, "Modes", MoveHelperModeOption.values()).markVisualOnly();
   public final DoubleValue combos = (DoubleValue)new DoubleValue(this, "Combos", 1.0, 0.0, 4.0, 0)
      .visibleWhen(() -> MoveHelperModeOption.isOptionSelected(MoveHelperModeOption.COMBO_BREAKER))
      .markVisualOnly();
   private final BooleanValue doNotBreakCombosWhilePlayerHasJumpboost = (BooleanValue)((BooleanValue)new BooleanValue(
            this, "Do not break combos while player has jumpboost", true
         )
         .withVisibility(() -> MoveHelperModeOption.isOptionSelected(MoveHelperModeOption.COMBO_BREAKER)))
      .markVisualOnly();
   private int incomingComboHits = 0;
   private int hitSelectTicks = 0;
   private final TickCounter tickCounter = new TickCounter();
   private LivingEntity currentTarget = null;
   private LivingEntity lastTarget = null;
   private final TimeHelper playerFallHurtTimer = new TimeHelper();
   private final TimeHelper targetFallHurtTimer = new TimeHelper();
   private boolean previousShouldHitSelect = false;

   public MoveHelper() {
      super("MoveHelper", "BewegungsHelfer", new Color(50, 168, 82), Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.lastTarget = null;
      this.currentTarget = null;
      this.hitSelectTicks = 0;
      this.incomingComboHits = 0;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(21, 1000);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(35);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onEarlyTick() {
      LivingEntity entity = this.findTarget();
      if (entity != null) {
         this.currentTarget = entity;
      }

      if (this.lastTarget != this.currentTarget) {
         this.incomingComboHits = 0;
      }

      this.lastTarget = this.currentTarget;
      if (MoveHelperModeOption.HIT_SELECTION.isSelected()) {
         this.updateHitSelection();
      }
   }

   @Override
   public void onSound(EventSound event) {
      if (MathStatisticsUtil.isWithinTolerance(event.getX(), mc.player.x, 0.01)
         && MathStatisticsUtil.isWithinTolerance(event.getY(), mc.player.y, 0.01)
         && MathStatisticsUtil.isWithinTolerance(event.getZ(), mc.player.z, 0.01)) {
         if (event.getSoundName().equals("game.player.hurt.fall.small") || event.getSoundName().equals("game.player.hurt.fall.big")) {
            this.playerFallHurtTimer.reset();
         }

         if (event.getSoundName().equals("game.player.hurt") && this.playerFallHurtTimer.reached(100L)) {
            this.incomingComboHits++;
         }
      } else if (this.currentTarget != null
         && MathStatisticsUtil.isWithinTolerance(event.getX(), this.currentTarget.realPosX, 0.7)
         && MathStatisticsUtil.isWithinTolerance(event.getY(), this.currentTarget.realPosY, 2.0)
         && MathStatisticsUtil.isWithinTolerance(event.getZ(), this.currentTarget.realPosZ, 0.7)) {
         if (event.getSoundName().equals("game.player.hurt.fall.small") || event.getSoundName().equals("game.player.hurt.fall.big")) {
            this.targetFallHurtTimer.reset();
         }

         if (event.getSoundName().equals("game.player.hurt") && this.targetFallHurtTimer.reached(100L)) {
            this.incomingComboHits = 0;
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (MoveHelperModeOption.COMBO_BREAKER.isSelected()) {
         this.applyComboBreaker(event);
      }
   }

   @Override
   public void onLateTick() {
      this.tickCounter.increment();
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (event.getTarget() instanceof LivingEntity) {
         this.lastTarget = (LivingEntity)event.getTarget();
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.lastTarget = null;
      this.currentTarget = null;
   }

   private void updateHitSelection() {
      if (this.currentTarget != null
         && mc.player != null
         && mc.player.getSmoothedServerPos() != null
         && this.currentTarget.rawServerPos != null
         && mc.player.ticks >= 10) {
         Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(this.currentTarget);
         double distance = mc.player.getEyePosition(1.0F).distanceTo(nearestPointOnEntity);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
         double[] interpolatedEntityPosition = PlayerUtil.getInterpolatedEntityPosition(this.currentTarget);
         Vec3d vec = new Vec3d(doubles[0], doubles[1] + this.currentTarget.getEyeHeight(), doubles[2]);
         double d2 = interpolatedEntityPosition[0];
         double d3 = interpolatedEntityPosition[1];
         double d4 = interpolatedEntityPosition[2];
         double d5 = d3;
         double d6 = d2;
         double d7 = vec.distanceTo(RotationUtil.getNearestPointOnEntityAt(vec, this.currentTarget, d6, d5, d4));
         Vec3d positionEyes = mc.player.getEyePosition(1.0F);
         d2 = interpolatedEntityPosition[0];
         d3 = interpolatedEntityPosition[1];
         double d8 = interpolatedEntityPosition[2];
         double d9 = d3;
         double d10 = d2;
         double d11 = RotationUtil.getNearestPointOnEntityAt(positionEyes, this.currentTarget, d10, d9, d8).distanceToXZ(mc.player.getEyePosition(1.0F));
         double d12 = mc.player.getEyePosition(1.0F).distanceToXZ(nearestPointOnEntity);
         this.hitSelectTicks = this.currentTarget.damagedTimer == this.currentTarget.prevHurtTime
               && (mc.player.damagedTimer == mc.player.prevHurtTime || d7 < 2.9 && distance < 3.0 && mc.player.damagedTimer > 8)
            ? this.hitSelectTicks + 1
            : 0;
         this.previousShouldHitSelect = this.shouldHitSelect;
         this.shouldHitSelect = d12 > d11 && d7 < 2.9 && distance > 2.0 && this.hitSelectTicks > 3;
      } else {
         this.shouldHitSelect = false;
      }
   }

   private void applyComboBreaker(EventMoveInput event) {
      if (this.incomingComboHits > this.combos.getValue() && mc.player.damagedTimer == 9 && mc.player.onGround) {
         if (this.doNotBreakCombosWhilePlayerHasJumpboost.getValue() && mc.player.getEffectInstance(StatusEffect.JUMP_BOOST) != null) {
            return;
         }

         event.setJump(true);
         this.incomingComboHits = 0;
      }
   }

   public boolean shouldHitSelect() {
      return this.shouldHitSelect;
   }

   public boolean isPreviousShouldHitSelect() {
      return this.previousShouldHitSelect;
   }

   private LivingEntity findTarget() {
      LivingEntity entity = null;
      if (mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY && mc.crosshairTarget.entity instanceof LivingEntity) {
         entity = (LivingEntity)mc.crosshairTarget.entity;
      }

      return CombatTargetUtil.getActiveTargetOrDefault(entity);
   }
}
