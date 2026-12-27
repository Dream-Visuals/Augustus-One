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
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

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
   public LivingEntity target = null;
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
      if ((mc.options.jumpKey.isPressed() || !this.onlyWhileSpace.getValue())
         && !ClientManagers.moduleManager.scaffold.isToggled()
         && (flag || flag4 || flag3 || flag2)) {
         if (this.killAuraTarget.getValue()) {
            this.target = CombatTargetUtil.getActiveTarget();
         } else {
            this.sortedTargets = ((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream()
               .filter(
                  entity -> {
                     if (entity instanceof LivingEntity) {
                        if (!mc.player.canSee((Entity)entity)) {
                           return false;
                        }

                        if (entity.isInvisible() || ((LivingEntity)entity).deathTicks > 1) {
                           return false;
                        }

                        if (entity.ticks < 1) {
                           return false;
                        }

                        if (entity instanceof PlayerEntity && ClientManagers.moduleManager.teams.isTeammate((Entity)entity)) {
                           return false;
                        }

                        if (entity instanceof PlayerEntity
                           && (entity.getName().equals("§aShop") || entity.getName().equals("SHOP") || entity.getName().equals("UPGRADES"))) {
                           return false;
                        }

                        if (entity.removed) {
                           return false;
                        }

                        if (entity instanceof PlayerEntity && ClientManagers.moduleManager.antiBot.isBot((Entity)entity)) {
                           return false;
                        }

                        if (entity instanceof PlayerEntity
                           && !ClientManagers.moduleManager.midClick.autoUnfriendTriggered
                           && ClientManagers.moduleManager.midClick.isFriend(entity)) {
                           return false;
                        }
                     }

                     return entity instanceof LivingEntity && entity != mc.player && mc.player.distanceTo((Entity)entity) < 7.0F;
                  }
               )
               .sorted(Comparator.comparingDouble(entity2 -> mc.player.distanceTo((Entity)entity2)))
               .toArray();
            if (this.sortedTargets.length > 0) {
               this.target = (LivingEntity)this.sortedTargets[0];
            }
         }

         if (this.target != null && !mc.player.isClimbing()) {
            if (!this.active) {
               this.previousThirdPersonView = mc.options.perspective;
            }

            this.active = true;
            if (this.thirdPersonMode.getValue()) {
               mc.options.perspective = 1;
            }

            if (mc.player.input.movementSideways > 0.0F) {
               this.strafeLeft = false;
            } else if (mc.player.input.movementSideways < 0.0F) {
               this.strafeLeft = true;
            }

            Block block = mc.world.getBlockState(mc.player.x, mc.player.y - 2.0, mc.player.z).getBlock();
            if (mc.player.collidingHorizontally) {
               this.strafeLeft = !this.strafeLeft;
            }

            if (block instanceof AirBlock && !mc.player.onGround && this.timeHelper.reached(300L)) {
               this.strafeLeft = !this.strafeLeft;
               this.timeHelper.reset();
            }

            double value = this.radius.getValue();
            RotationUtil rotationUtil = new RotationUtil();
            float rotationPitch = mc.player.pitch;
            float rotationYaw = mc.player.yaw;
            double yaw = rotationUtil.faceEntityEyes(this.target, rotationYaw, rotationPitch, false).yaw;
            yaw += (this.strafeLeft ? -1 : 1) * 45;
            double d = Math.toRadians(yaw);
            double d2 = this.target.x + Math.sin(d) * value;
            double d3 = this.target.z - Math.cos(d) * value;
            float rotationPitch2 = mc.player.pitch;
            float rotationYaw2 = mc.player.yaw;
            this.strafeYaw = rotationUtil.faceCoordinates(d2, this.target.y, d3, rotationYaw2, rotationPitch2, false).yaw;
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
            mc.options.perspective = this.previousThirdPersonView;
         }

         this.active = false;
      }
   }
}
