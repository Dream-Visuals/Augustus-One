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
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;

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
   private C_74425583 currentTarget = null;
   private C_74425583 lastTarget = null;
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
      C_74425583 entity = this.findTarget();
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
      if (MathStatisticsUtil.isWithinTolerance(event.getX(), mc.f_28396371.f_78826675, 0.01)
         && MathStatisticsUtil.isWithinTolerance(event.getY(), mc.f_28396371.f_31030949, 0.01)
         && MathStatisticsUtil.isWithinTolerance(event.getZ(), mc.f_28396371.f_97691941, 0.01)) {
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
      if (event.getTarget() instanceof C_74425583) {
         this.lastTarget = (C_74425583)event.getTarget();
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.lastTarget = null;
      this.currentTarget = null;
   }

   private void updateHitSelection() {
      if (this.currentTarget != null
         && mc.f_28396371 != null
         && mc.f_28396371.getSmoothedServerPos() != null
         && this.currentTarget.rawServerPos != null
         && mc.f_28396371.f_41909716 >= 10) {
         C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(this.currentTarget);
         double distance = mc.f_28396371.m_53162711(1.0F).m_74339345(nearestPointOnEntity);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
         double[] interpolatedEntityPosition = PlayerUtil.getInterpolatedEntityPosition(this.currentTarget);
         C_94584382 vec = new C_94584382(doubles[0], doubles[1] + this.currentTarget.m_75246573(), doubles[2]);
         double d2 = interpolatedEntityPosition[0];
         double d3 = interpolatedEntityPosition[1];
         double d4 = interpolatedEntityPosition[2];
         double d7 = vec.m_74339345(RotationUtil.getNearestPointOnEntityAt(vec, this.currentTarget, d2, d3, d4));
         C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
         d2 = interpolatedEntityPosition[0];
         d3 = interpolatedEntityPosition[1];
         double d8 = interpolatedEntityPosition[2];
         double d11 = RotationUtil.getNearestPointOnEntityAt(positionEyes, this.currentTarget, d2, d3, d8).distanceToXZ(mc.f_28396371.m_53162711(1.0F));
         double d12 = mc.f_28396371.m_53162711(1.0F).distanceToXZ(nearestPointOnEntity);
         this.hitSelectTicks = this.currentTarget.f_51635995 != this.currentTarget.prevHurtTime
               || mc.f_28396371.f_51635995 != mc.f_28396371.prevHurtTime && (!(d7 < 2.9) || !(distance < 3.0) || mc.f_28396371.f_51635995 <= 8)
            ? 0
            : this.hitSelectTicks + 1;
         this.previousShouldHitSelect = this.shouldHitSelect;
         this.shouldHitSelect = d12 > d11 && d7 < 2.9 && distance > 2.0 && this.hitSelectTicks > 3;
      } else {
         this.shouldHitSelect = false;
      }
   }

   private void applyComboBreaker(EventMoveInput event) {
      if (this.incomingComboHits > this.combos.getValue() && mc.f_28396371.f_51635995 == 9 && mc.f_28396371.f_47825615) {
         if (this.doNotBreakCombosWhilePlayerHasJumpboost.getValue() && mc.f_28396371.m_71815087(C_26934808.f_92758341) != null) {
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

   private C_74425583 findTarget() {
      C_74425583 entity = null;
      if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583) {
         entity = (C_74425583)mc.f_81460813.f_38514196;
      }

      return CombatTargetUtil.getActiveTargetOrDefault(entity);
   }
}
