package net.augustus.modules.player;

import java.awt.Color;
import java.util.Comparator;
import java.util.OptionalInt;
import net.augustus.ClientManagers;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;

public class CombatPearl extends Module implements TickListener, AttackEntityListener, LoadWorldListener, SilentSlotListener, ClickListener {
   private final DoubleValue minDistance = new DoubleValue(this, "MinDistance", 10.0, 0.0, 20.0, 0);
   private final DoubleValue minHealth = new DoubleValue(this, "MinHealth", 4.0, 0.0, 20.0, 0);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private LivingEntity lastAttackedTarget;
   private Rotation throwRotation = null;
   private int aimTicks = 0;
   private int pearlHotbarSlot;
   private EnderPearlEntity trackedEnemyPearl = null;

   public CombatPearl() {
      super("CombatPearl", "CombatPearl", new Color(238, 255, 194), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      this.resetPearlState();
   }

   @Override
   public void onDisable() {
      this.lastAttackedTarget = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(7);
   }

   @Override
   public void onEarlyTick() {
      this.pearlHotbarSlot = this.findPearlHotbarSlot();
      if (this.pearlHotbarSlot < 0) {
         this.resetPearlState();
      } else if (mc.isNotInGui() && !(mc.player.getCurrentHealth() < this.minHealth.getValue())) {
         if (this.throwRotation != null) {
            Rotation throwRotation2 = this.throwRotation;
            ClientManagers.rotationController.requestRotation(throwRotation2, 0, this);
            this.aimTicks++;
         } else {
            EnderPearlEntity entityEnderPearl = this.findEnemyThrownPearl();
            if (entityEnderPearl != null && this.trackedEnemyPearl == null) {
               this.trackedEnemyPearl = entityEnderPearl;
            }

            if (this.trackedEnemyPearl != null) {
               if (this.trackedEnemyPearl.ticks == 0
                  && mc.player.getDistanceToEntityBox(this.trackedEnemyPearl) < this.lastAttackedTarget.getDistanceToEntityBox(this.trackedEnemyPearl)) {
                  this.resetPearlState();
                  return;
               }

               if (this.trackedEnemyPearl.ticks == 3) {
                  ProjectileSimulator projectileSimulator = new ProjectileSimulator();
                  projectileSimulator.initFromThrowable(this.trackedEnemyPearl);
                  projectileSimulator.simulateThrowableTrajectory(300);
                  HitResult hitResult = projectileSimulator.getHitResult();
                  if (hitResult == null || hitResult.facePos == null) {
                     this.resetPearlState();
                     return;
                  }

                  Vec3d hitVec = hitResult.facePos;
                  if (mc.player.distanceTo(hitVec.x, hitVec.y, hitVec.z) < this.minDistance.getValue()) {
                     this.resetPearlState();
                     return;
                  }

                  Rotation rotation = this.calculateInterceptRotation(hitResult.facePos);
                  if (rotation.yaw == 0.0F && rotation.pitch == 0.0F) {
                     this.resetPearlState();
                     return;
                  }

                  this.throwRotation = RotationUtil.applyGcdFix(rotation, ClientManagers.rotationController.getPreviousRotation());
               }

               if (this.throwRotation != null) {
                  Rotation throwRotation3 = this.throwRotation;
                  ClientManagers.rotationController.requestRotation(throwRotation3, 0, this);
                  this.aimTicks++;
               }
            }
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (mc.isNotInGui() && this.throwRotation != null) {
         SilentSlotManager.requestSlot(this, 0, this.pearlHotbarSlot, this.silentSlotSwitching.getValue());
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.isNotInGui() && this.throwRotation != null && this.aimTicks > 2) {
         event.addRightClicks(1);
         this.resetPearlState();
      }
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      Entity target = event.getTarget();
      if (target instanceof LivingEntity) {
         this.lastAttackedTarget = (LivingEntity)target;
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.lastAttackedTarget = null;
   }

   private void resetPearlState() {
      this.throwRotation = null;
      this.aimTicks = 0;
      this.trackedEnemyPearl = null;
   }

   private int findPearlHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItemExact(Items.ENDER_PEARL).findFirstSlotIndex();
      return !optionalInt.isPresent() ? -1 : optionalInt.getAsInt() - 36;
   }

   private EnderPearlEntity findEnemyThrownPearl() {
      return this.lastAttackedTarget == null
         ? null
         : (EnderPearlEntity)((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream()
            .filter(obj -> obj instanceof EnderPearlEntity && obj.ticks == 0)
            .min(Comparator.comparingDouble(obj2 -> this.lastAttackedTarget.getDistanceToEntityBox((Entity)obj2)))
            .orElse(null);
   }

   private Rotation calculateInterceptRotation(Vec3d vec) {
      float f = 0.0F;
      float f2 = 0.0F;
      double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
      double d = vec.x - doubles[0];
      double d2 = vec.y - (doubles[1] + mc.player.getEyeHeight());
      double d3 = vec.z - doubles[2];
      float f3 = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
      float f4 = (float)(-(MathHelper.fastAtan2(d2, MathHelper.sqrt(d * d + d3 * d3)) * 180.0 / Math.PI));
      float f5 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f3, 180.0F);

      for (float i = 0.0F; i < 60.0F; i += 0.2F) {
         boolean flag = false;

         for (int j = -1; j < 2; j += 2) {
            float f6 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().pitch, f4 + i * j, 180.0F);
            ProjectileSimulator projectileSimulator = new ProjectileSimulator();
            projectileSimulator.initFromPosAndAngles(mc.player, new ItemStack(Items.ENDER_PEARL), f5, f6, doubles[0], doubles[1], doubles[2]);
            int n = projectileSimulator.simulateThrowableHitTick(
               200, this.lastAttackedTarget, new Box(vec.x - 0.5, vec.y - 1.0, vec.z - 0.5, vec.x + 0.5, vec.y + 1.0, vec.z + 0.5)
            );
            if (n != Integer.MAX_VALUE) {
               flag = true;
               f = f5;
               f2 = f6;
               break;
            }
         }

         if (flag) {
            break;
         }
      }

      return new Rotation(f, f2);
   }
}
