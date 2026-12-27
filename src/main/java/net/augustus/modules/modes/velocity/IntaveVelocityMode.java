package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.AttackSlowdownListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatOptimizationUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class IntaveVelocityMode extends VelocityMode implements PacketListener, AttackSlowdownListener, PacketDelayListener, MoveInputListener, ClickListener {
   public final DoubleValue xzOnHit = new DoubleValue(this.parentModule, "XZOnHit", 0.6, -1.0, 1.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   public final DoubleValue xzonhitknockbackitem2 = new DoubleValue(this.parentModule, "XZOnHitKnockbackItem_2", 0.6, -1.0, 1.0, 2, this.modeSetting)
      .visibleWhen(() -> this.isSelected())
      .named("XZOnHitKnockbackItem");
   public final DoubleValue xzOnHitSprint = new DoubleValue(this.parentModule, "XZOnHitSprint", 0.6, -1.0, 1.0, 2, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final DoubleValue xzOnHitAtDoubleHit = new DoubleValue(this.parentModule, "XZOnHitAtDoubleHit", 1.0, -1.0, 1.0, 2, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final BooleanValue forceDoubleHit = (BooleanValue)new BooleanValue(this.parentModule, "ForceDoubleHit", false, this.modeSetting)
      .withVisibility(() -> this.isForceDoubleHitVisible());
   public final BooleanValue intaveSmart = (BooleanValue)new BooleanValue(this.parentModule, "IntaveSmart", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   public final BooleanValue intaveBoost = (BooleanValue)new BooleanValue(this.parentModule, "IntaveBoost", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   private final SettingGroup boostGroup = new SettingGroup(this.parentModule, "BoostGroup", true, this.modeSetting)
      .visibleWhen(() -> this.isBoostGroupVisible());
   public final DoubleValue intaveBoostDelay = new DoubleValue(this.parentModule, "IntaveBoostDelay", 2000.0, 0.0, 10000.0, 0, this.boostGroup)
      .visibleWhen(() -> this.isBoostDelayVisible());
   public final DoubleValue intaveBoostOnGroundTicks = new DoubleValue(this.parentModule, "IntaveBoostOnGroundTicks", 2.0, 0.0, 10.0, 0, this.boostGroup)
      .visibleWhen(() -> this.isBoostOnGroundTicksVisible());
   public final DoubleValue xzVelocityIntave = new DoubleValue(this.parentModule, "XZVelocityIntave", 100.0, -300.0, 300.0, 0, this.boostGroup)
      .named("XZVelocity")
      .visibleWhen(() -> this.isBoostXZVelocityVisible());
   public final DoubleValue yVelocityIntave = new DoubleValue(this.parentModule, "YVelocityIntave", 100.0, -100.0, 200.0, 0, this.boostGroup)
      .named("YVelocity")
      .visibleWhen(() -> this.isBoostYVelocityVisible());
   public final BooleanValue sneakInAir = (BooleanValue)new BooleanValue(this.parentModule, "SneakInAir", false, this.boostGroup)
      .withVisibility(() -> this.isSneakInAirVisible());
   private final TimeHelper timeHelper = new TimeHelper();
   private boolean boostPending;
   private boolean doubleHitTriggered = false;

   public IntaveVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Intave");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(2, 100);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(7, 1000);
   }

   @Override
   public void onEnable() {
      this.boostPending = false;
      this.timeHelper.reset();
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new IntaveVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onClick(EventClick event) {
      if (this.forceDoubleHit.getValue()
         && !this.doubleHitTriggered
         && mc.f_28396371.f_51635995 != 0
         && mc.f_81460813 != null
         && mc.f_81460813.f_38514196 instanceof C_74425583
         && event.getLeftClicks() + (event.isIgnoreVanillaClicks() ? 0 : mc.f_58088711.f_16700522.getPressTime()) == 1) {
         event.addLeftClicks(1);
         this.doubleHitTriggered = true;
      }

      if (mc.f_28396371.f_51635995 == 0) {
         this.doubleHitTriggered = false;
      }
   }

   @Override
   public void onAttackSlowdownSecond(EventAttackSlowdown event) {
      if (this.canApplyVelocity()) {
         boolean flag = true;
         if (this.intaveSmart.getValue() && mc.f_81460813.f_38514196 instanceof C_74425583) {
            double hitMotionMultiplier = this.getHitMotionMultiplier();
            float rotationYaw = mc.f_28396371.f_80130373;
            C_94584382 vec = PlayerUtil.predictNextTickWithAttack(true, mc.f_81460813.f_38514196, hitMotionMultiplier, rotationYaw)
               .m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
            float rotationYaw2 = mc.f_28396371.f_80130373;
            C_94584382 vec2 = PlayerUtil.predictNextTickWithAttack(false, mc.f_81460813.f_38514196, hitMotionMultiplier, rotationYaw2)
               .m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
            float collisionBorderSize = mc.f_81460813.f_38514196.m_27118460();
            C_82690114 box = EntityBoundsUtil.createPlayerBoundingBox(CombatOptimizationUtil.getPredictedEntityPosition(mc.f_81460813.f_38514196), false)
               .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            C_94584382 vec4 = RotationUtil.clampPointToBox(vec, box);
            C_94584382 vec5 = RotationUtil.clampPointToBox(vec2, box);
            if (vec.m_74339345(vec4) >= vec2.m_74339345(vec5)) {
               flag = false;
            }
         }

         if (mc.f_28396371.f_51635995 != 0 && flag && (((Velocity)this.parentModule).attackSlowdownCount == 0 || this.xzOnHitAtDoubleHit.getValue() != 1.0)) {
            double hitMotionMultiplier2 = this.getHitMotionMultiplier();
            event.setApplySecondStage(true);
            event.setSlowDownFactor(((Velocity)this.parentModule).attackSlowdownCount == 0 ? hitMotionMultiplier2 : this.xzOnHitAtDoubleHit.getValue());
            event.setSprint(false);
         }
      }
   }

   @Override
   public void onAttackSlowdownFirst(EventAttackSlowdown event) {
      if (this.canApplyVelocity() && mc.f_28396371.f_51635995 != 0 && ((Velocity)this.parentModule).attackSlowdownCount == 0) {
         event.setSlowDownFactor(this.xzOnHitSprint.getValue());
         event.setSprint(false);
         if (C_47465897.m_81396724(mc.f_28396371) > 0) {
            event.setSlowDownFactor(this.xzonhitknockbackitem2.getValue());
         }
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (this.canApplyVelocity()) {
         C_03562565 packet = event.getPacket();
         C_57778754 thePlayer = mc.f_28396371;
         if (packet instanceof C_27971442
            && thePlayer != null
            && thePlayer.f_47825615
            && MoveUtil.isMoving()
            && !thePlayer.f_76585361
            && this.intaveBoost.getValue()
            && thePlayer.onGroundTicks > this.intaveBoostOnGroundTicks.getValue()
            && ((C_27971442)packet).m_74342766() == thePlayer.m_27036738()
            && this.timeHelper.reached(this.intaveBoostDelay.getValue())) {
            this.timeHelper.reset();
            this.boostPending = true;
         }

         event.setDelayed(thePlayer != null && thePlayer.f_41909716 > 20 && this.boostPending && this.intaveBoost.getValue());
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.canApplyVelocity()) {
         if (!this.intaveBoost.getValue()) {
            this.boostPending = false;
         } else {
            if (this.boostPending) {
               if (mc.f_28396371.f_47825615) {
                  event.setSneak(true);
                  event.setMoveForward(0.0F);
               }

               this.boostPending = false;
            }

            if (this.sneakInAir.getValue() && mc.f_28396371.f_51635995 > 2) {
               event.setSneak(true);
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (!event.isCancelled()) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_27971442) {
            C_27971442 packet2 = (C_27971442)packet;
            if (mc.f_28396371 != null
               && packet2.m_74342766() == mc.f_28396371.m_27036738()
               && this.canApplyVelocity()
               && mc.f_28396371 != null
               && mc.f_28396371.f_47825615
               && MoveUtil.isMoving()
               && !mc.f_28396371.f_76585361
               && this.intaveBoost.getValue()
               && mc.f_28396371.onGroundTicks > this.intaveBoostOnGroundTicks.getValue()
               && packet2.m_74342766() == mc.f_28396371.m_27036738()
               && this.timeHelper.reached(this.intaveBoostDelay.getValue())) {
               if (this.xzVelocityIntave.getValue() == 0.0 && this.yVelocityIntave.getValue() == 0.0) {
                  event.cancel();
                  return;
               }

               packet2.setMotionX((int)(packet2.m_07745354() * this.xzVelocityIntave.getValue() / 100.0));
               packet2.setMotionY((int)(packet2.m_20197962() * this.yVelocityIntave.getValue() / 100.0));
               packet2.setMotionZ((int)(packet2.m_21923455() * this.xzVelocityIntave.getValue() / 100.0));
            }
         }
      }
   }

   private double getHitMotionMultiplier() {
      return mc.f_28396371 != null && C_47465897.m_81396724(mc.f_28396371) > 0 ? this.xzonhitknockbackitem2.getValue() : this.xzOnHit.getValue();
   }

   private boolean isSneakInAirVisible() {
      return this.isSelected() && this.intaveBoost.getValue();
   }

   private boolean isBoostYVelocityVisible() {
      return this.isSelected() && this.intaveBoost.getValue();
   }

   private boolean isBoostXZVelocityVisible() {
      return this.isSelected() && this.intaveBoost.getValue();
   }

   private boolean isBoostOnGroundTicksVisible() {
      return this.isSelected() && this.intaveBoost.getValue();
   }

   private boolean isBoostDelayVisible() {
      return this.isSelected() && this.intaveBoost.getValue();
   }

   private boolean isBoostGroupVisible() {
      return this.isSelected() && this.intaveBoost.getValue();
   }

   private boolean isForceDoubleHitVisible() {
      return this.isSelected() && this.xzOnHitAtDoubleHit.getValue() != 1.0;
   }
}
