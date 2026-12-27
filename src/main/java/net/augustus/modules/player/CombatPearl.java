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
import net.minecraft.unmapped.C_05003382;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;

public class CombatPearl extends Module implements TickListener, AttackEntityListener, LoadWorldListener, SilentSlotListener, ClickListener {
   private final DoubleValue minDistance = new DoubleValue(this, "MinDistance", 10.0, 0.0, 20.0, 0);
   private final DoubleValue minHealth = new DoubleValue(this, "MinHealth", 4.0, 0.0, 20.0, 0);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private C_74425583 lastAttackedTarget;
   private Rotation throwRotation = null;
   private int aimTicks = 0;
   private int pearlHotbarSlot;
   private C_05003382 trackedEnemyPearl = null;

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
      } else if (mc.isNotInGui() && !(mc.f_28396371.getCurrentHealth() < this.minHealth.getValue())) {
         if (this.throwRotation != null) {
            Rotation throwRotation2 = this.throwRotation;
            ClientManagers.rotationController.requestRotation(throwRotation2, 0, this);
            this.aimTicks++;
         } else {
            C_05003382 entityEnderPearl = this.findEnemyThrownPearl();
            if (entityEnderPearl != null && this.trackedEnemyPearl == null) {
               this.trackedEnemyPearl = entityEnderPearl;
            }

            if (this.trackedEnemyPearl != null) {
               if (this.trackedEnemyPearl.f_41909716 == 0
                  && mc.f_28396371.getDistanceToEntityBox(this.trackedEnemyPearl) < this.lastAttackedTarget.getDistanceToEntityBox(this.trackedEnemyPearl)) {
                  this.resetPearlState();
                  return;
               }

               if (this.trackedEnemyPearl.f_41909716 == 3) {
                  ProjectileSimulator projectileSimulator = new ProjectileSimulator();
                  projectileSimulator.initFromThrowable(this.trackedEnemyPearl);
                  projectileSimulator.simulateThrowableTrajectory(300);
                  C_24654288 hitResult = projectileSimulator.getHitResult();
                  if (hitResult == null || hitResult.f_94083482 == null) {
                     this.resetPearlState();
                     return;
                  }

                  C_94584382 hitVec = hitResult.f_94083482;
                  if (mc.f_28396371.m_65039111(hitVec.f_96140729, hitVec.f_95060918, hitVec.f_88390642) < this.minDistance.getValue()) {
                     this.resetPearlState();
                     return;
                  }

                  Rotation rotation = this.calculateInterceptRotation(hitResult.f_94083482);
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
      C_42232651 target = event.getTarget();
      if (target instanceof C_74425583) {
         this.lastAttackedTarget = (C_74425583)target;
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
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItemExact(C_97448347.f_77023302).findFirstSlotIndex();
      return !optionalInt.isPresent() ? -1 : optionalInt.getAsInt() - 36;
   }

   private C_05003382 findEnemyThrownPearl() {
      return this.lastAttackedTarget == null
         ? null
         : mc.f_26407825
            .f_97717459
            .stream()
            .filter(obj -> obj instanceof C_05003382 && obj.f_41909716 == 0)
            .map(obj3 -> (C_05003382)obj3)
            .min(Comparator.comparingDouble(obj2 -> this.lastAttackedTarget.getDistanceToEntityBox(obj2)))
            .orElse(null);
   }

   private Rotation calculateInterceptRotation(C_94584382 vec) {
      float f = 0.0F;
      float f2 = 0.0F;
      double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
      double d = vec.f_96140729 - doubles[0];
      double d2 = vec.f_95060918 - (doubles[1] + mc.f_28396371.m_75246573());
      double d3 = vec.f_88390642 - doubles[2];
      float f3 = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
      float f4 = (float)(-(C_45510667.m_25598974(d2, C_45510667.m_14578936(d * d + d3 * d3)) * 180.0 / Math.PI));
      float f5 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().yaw, f3, 180.0F);

      for (float i = 0.0F; i < 60.0F; i += 0.2F) {
         boolean flag = false;

         for (int j = -1; j < 2; j += 2) {
            float f6 = RotationUtil.updateAngle(ClientManagers.rotationController.getPreviousRotation().pitch, f4 + i * j, 180.0F);
            ProjectileSimulator projectileSimulator = new ProjectileSimulator();
            projectileSimulator.initFromPosAndAngles(mc.f_28396371, new C_88708284(C_97448347.f_77023302), f5, f6, doubles[0], doubles[1], doubles[2]);
            int n = projectileSimulator.simulateThrowableHitTick(
               200,
               this.lastAttackedTarget,
               new C_82690114(
                  vec.f_96140729 - 0.5, vec.f_95060918 - 1.0, vec.f_88390642 - 0.5, vec.f_96140729 + 0.5, vec.f_95060918 + 1.0, vec.f_88390642 + 0.5
               )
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
