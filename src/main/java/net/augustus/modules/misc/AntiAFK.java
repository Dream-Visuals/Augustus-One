package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;

public class AntiAFK extends Module implements MoveInputListener {
   private final RandomizedRangeSettings afkDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "AFKDelay", 10000.0, 15000.0, 0.0, 20000.0, 0)
      .withoutNotInARow()
      .markAllVisualOnly();
   private final BooleanValue move = (BooleanValue)new BooleanValue(this, "Move", true).markVisualOnly();
   private final RandomizedRangeSettings moveDelay;
   private final RandomizedRangeSettings moveDuration;
   private final BooleanValue inInv;
   private final BooleanValue onlyIfAfk;
   private final DoubleValue delayToStartAntiAfkAfterBeingAFK;
   private final TimeHelper jumpTimer;
   private final TimeHelper moveTimer;
   private final TimeHelper activityTimer;
   private int moveDirectionIndex;
   private boolean isMoving;

   public AntiAFK() {
      super("AntiAFK", "NichtAbwesend", new Color(50, 168, 149), Categorys.MISC);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "MoveDelay", 4000.0, 6000.0, 0.0, 20000.0, 0).withoutNotInARow();
      BooleanValue move2 = this.move;
      BooleanValue booleanValue = move2;
      this.moveDelay = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> booleanValue.getValue()))
         .markAllVisualOnly();
      RandomizedRangeSettings randomizedRangeSettings2 = new RandomizedRangeSettings(this, "MoveDuration", 200.0, 400.0, 0.0, 1000.0, 0).withoutNotInARow();
      final BooleanValue move3 = this.move;
      this.moveDuration = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings2.withVisibility(() -> move3.getValue()))
         .markAllVisualOnly();
      this.inInv = (BooleanValue)new BooleanValue(this, "InInv", false).markVisualOnly();
      this.onlyIfAfk = (BooleanValue)new BooleanValue(this, "OnlyIfAfk", false).markVisualOnly();
      DoubleValue doubleSetting = new DoubleValue(this, "DelayToStartAntiAfkAfterBeingAFK", 10000.0, 0.0, 20000.0, 0);
      final BooleanValue onlyIfAfk2 = this.onlyIfAfk;
      this.delayToStartAntiAfkAfterBeingAFK = (DoubleValue)doubleSetting.visibleWhen(() -> onlyIfAfk2.getValue()).markVisualOnly();
      this.jumpTimer = new TimeHelper();
      this.moveTimer = new TimeHelper();
      this.activityTimer = new TimeHelper();
      this.moveDirectionIndex = 0;
      this.isMoving = false;
   }

   @Override
   public void onEnable() {
      this.moveDirectionIndex = 0;
      this.isMoving = false;
      this.afkDelay.nextValue();
      this.moveDelay.nextValue();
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
      if (!this.isPlayerActive(event) && (this.inInv.getValue() || mc.f_70816363 == null)) {
         if (!this.move.getValue() && (event.getMoveForward() != 0.0F || event.getMoveStrafe() != 0.0F)) {
            this.jumpTimer.reset();
         }

         TimeHelper jumpTimer2 = this.jumpTimer;
         if (jumpTimer2.reached((long)this.afkDelay.getLastIntValue())) {
            event.setJump(true);
            this.jumpTimer.reset();
         }

         jumpTimer2 = this.moveTimer;
         if (jumpTimer2.reached((long)(this.moveDelay.getLastIntValue() + this.moveDuration.getLastIntValue()))) {
            this.moveDirectionIndex++;
            this.moveDelay.nextValue();
            this.moveDuration.nextValue();
            this.moveTimer.reset();
            this.isMoving = false;
         }

         jumpTimer2 = this.moveTimer;
         if (jumpTimer2.reached((long)this.moveDelay.getLastIntValue())) {
            this.isMoving = true;
         }

         if (this.isMoving) {
            int n = this.moveDirectionIndex % 4;
            if (n < 2) {
               event.setMoveForward(n == 0 ? 1.0F : -1.0F);
            } else {
               event.setMoveStrafe(n == 2 ? 1.0F : -1.0F);
            }
         }
      }
   }

   private boolean isPlayerActive(EventMoveInput event) {
      if (event.getMoveForward() != 0.0F
         || event.getMoveStrafe() != 0.0F
         || event.isJump()
         || event.isSneak()
         || mc.f_28396371.f_80130373 != mc.f_28396371.f_65100635
         || mc.f_28396371.f_03549461 != mc.f_28396371.f_61765645) {
         this.activityTimer.reset();
      }

      return !this.activityTimer.reached(this.delayToStartAntiAfkAfterBeingAFK.getValue());
   }
}
