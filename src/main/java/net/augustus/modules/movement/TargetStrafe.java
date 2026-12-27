package net.augustus.modules.movement;

import java.awt.Color;
import java.util.Comparator;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;

public class TargetStrafe extends Module implements MoveListener, MoveInputListener {
   private final StringValue conditionsToTargetStrafe = new StringValue(
      this, "ConditionsToTargetStrafe", "Everytime", new String[]{"Everytime", "OnlyWhileFlyEnabled", "OnlyWhileSpeedEnabled", "OnlyWhileSpeedOrFlyEnabled"}
   );
   private final DoubleValue radius = new DoubleValue(this, "Radius", 2.5, 0.1, 6.0, 1);
   private final BooleanValue killAuraTarget = new BooleanValue(this, "KillAuraTarget", true);
   private final BooleanValue autoStrafe = new BooleanValue(this, "AutoStrafe", true);
   private final BooleanValue onlyWhileSpace = new BooleanValue(this, "OnlyWhileSpace", true);
   private final BooleanValue thirdPersonMode = new BooleanValue(this, "ThirdPersonMode", false);
   private final TimeHelper timeHelper = new TimeHelper();
   public float strafeYaw;
   public C_74425583 target = null;
   private Object[] sortedTargets;
   private boolean strafeLeft;
   private boolean active = false;
   private int previousThirdPersonView = 0;

   public TargetStrafe() {
      super("TargetStrafe", "Zielbeschuss", new Color(52, 0, 194), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.sortedTargets = null;
      this.target = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(28);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      this.target = null;
      boolean flag = this.conditionsToTargetStrafe.getSelectedValue().equals("Everytime");
      boolean flag2 = this.conditionsToTargetStrafe.getSelectedValue().equals("OnlyWhileFlyEnabled") && ClientManagers.moduleManager.fly.isToggled();
      boolean flag3 = this.conditionsToTargetStrafe.getSelectedValue().equals("OnlyWhileSpeedEnabled") && ClientManagers.moduleManager.speed.isToggled();
      boolean flag4 = this.conditionsToTargetStrafe.getSelectedValue().equals("OnlyWhileSpeedOrFlyEnabled")
         && (ClientManagers.moduleManager.speed.isToggled() || ClientManagers.moduleManager.fly.isToggled());
      if ((mc.f_58088711.f_94470987.m_70603120() || !this.onlyWhileSpace.getValue())
         && !ClientManagers.moduleManager.scaffold.isToggled()
         && (flag || flag4 || flag3 || flag2)) {
         if (this.killAuraTarget.getValue()) {
            this.target = CombatTargetUtil.getActiveTarget();
         } else {
            this.sortedTargets = mc.f_26407825
               .f_97717459
               .stream()
               .filter(
                  entity -> {
                     if (entity instanceof C_74425583) {
                        if (!mc.f_28396371.m_52308176(entity)) {
                           return false;
                        }

                        if (entity.m_69151229() || ((C_74425583)entity).f_74213954 > 1) {
                           return false;
                        }

                        if (entity.f_41909716 < 1) {
                           return false;
                        }

                        if (entity instanceof C_40996800 && ClientManagers.moduleManager.teams.isTeammate(entity)) {
                           return false;
                        }

                        if (entity instanceof C_40996800
                           && (entity.m_98997855().equals("§aShop") || entity.m_98997855().equals("SHOP") || entity.m_98997855().equals("UPGRADES"))) {
                           return false;
                        }

                        if (entity.f_42219270) {
                           return false;
                        }

                        if (entity instanceof C_40996800 && ClientManagers.moduleManager.antiBot.isBot(entity)) {
                           return false;
                        }

                        if (entity instanceof C_40996800
                           && !ClientManagers.moduleManager.midClick.autoUnfriendTriggered
                           && ClientManagers.moduleManager.midClick.isFriend(entity)) {
                           return false;
                        }
                     }

                     return entity instanceof C_74425583 && entity != mc.f_28396371 && mc.f_28396371.m_22973163(entity) < 7.0F;
                  }
               )
               .sorted(Comparator.comparingDouble(entity2 -> mc.f_28396371.m_22973163(entity2)))
               .toArray();
            if (this.sortedTargets.length > 0) {
               this.target = (C_74425583)this.sortedTargets[0];
            }
         }

         if (this.target != null && !mc.f_28396371.m_05676876()) {
            if (!this.active) {
               this.previousThirdPersonView = mc.f_58088711.f_33865429;
            }

            this.active = true;
            if (this.thirdPersonMode.getValue()) {
               mc.f_58088711.f_33865429 = 1;
            }

            if (mc.f_28396371.f_92990329.f_54482307 > 0.0F) {
               this.strafeLeft = false;
            } else if (mc.f_28396371.f_92990329.f_54482307 < 0.0F) {
               this.strafeLeft = true;
            }

            C_81592558 block = mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 2.0, mc.f_28396371.f_97691941).m_41958956();
            if (mc.f_28396371.f_76585361) {
               this.strafeLeft = !this.strafeLeft;
            }

            if (block instanceof C_63816781 && !mc.f_28396371.f_47825615 && this.timeHelper.reached(300L)) {
               this.strafeLeft = !this.strafeLeft;
               this.timeHelper.reset();
            }

            double value = this.radius.getValue();
            RotationUtil rotationUtil = new RotationUtil();
            float rotationPitch = mc.f_28396371.f_03549461;
            float rotationYaw = mc.f_28396371.f_80130373;
            double yaw = rotationUtil.faceEntityEyes(this.target, rotationYaw, rotationPitch, false).yaw;
            yaw += (this.strafeLeft ? -1 : 1) * 45;
            double d = Math.toRadians(yaw);
            double d2 = this.target.f_78826675 + Math.sin(d) * value;
            double d3 = this.target.f_97691941 - Math.cos(d) * value;
            float rotationPitch2 = mc.f_28396371.f_03549461;
            float rotationYaw2 = mc.f_28396371.f_80130373;
            this.strafeYaw = rotationUtil.faceCoordinates(d2, this.target.f_31030949, d3, rotationYaw2, rotationPitch2, false).yaw;
            if (this.autoStrafe.getValue()) {
               MoveUtil.strafe();
            }
         } else {
            this.restoreThirdPersonView();
            this.strafeYaw = Augustus.getInstance().getYawPitchHelper().realYaw;
         }
      } else {
         this.restoreThirdPersonView();
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (this.target != null && !BlockUtil.isScaffoldActiveAndValid()) {
         event.setYaw(this.strafeYaw);
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (this.target != null && !BlockUtil.isScaffoldActiveAndValid()) {
         event.setYaw(this.strafeYaw);
      }
   }

   private void restoreThirdPersonView() {
      if (this.active) {
         if (this.thirdPersonMode.getValue()) {
            mc.f_58088711.f_33865429 = this.previousThirdPersonView;
         }

         this.active = false;
      }
   }
}
