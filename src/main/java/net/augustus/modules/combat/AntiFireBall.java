package net.augustus.modules.combat;

import java.awt.Color;
import java.util.Comparator;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.EntityRotationModule;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.world.HitResult.Type;

public class AntiFireBall extends EntityRotationModule implements ClickListener, TickListener {
   public final BooleanValue noRotate = new BooleanValue(this, "NoRotate", true);
   public final DoubleValue preAimRange = new DoubleValue(this, "PreAimRange", 4.0, 0.0, 15.0, 1).visibleWhen(() -> isRotateEnabled());
   public final DoubleValue delay = new DoubleValue(this, "Delay", 60.0, 0.0, 400.0, 0);
   public final DoubleValue range = new DoubleValue(this, "Range", 4.0, 0.0, 6.0, 2).visibleWhen(() -> isNoRotateEnabled());
   public final BooleanValue slowDown = new BooleanValue(this, "SlowDown", true);
   public final DoubleValue ticksExisted = new DoubleValue(this, "TicksExisted", 10.0, 0.0, 20.0, 0);
   public final BooleanValue notWhileDigging = new BooleanValue(this, "NotWhileDigging", false);
   private final TimeHelper timeHelper = new TimeHelper();
   private Object[] sortedFireballs;
   private Entity targetFireball;

   public AntiFireBall() {
      super("AntiFireBall", "GegenFeuerbälle", new Color(232, 147, 0), Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.targetFireball = null;
      this.sortedFireballs = null;
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEarlyTick() {
      this.sortedFireballs = null;
      this.targetFireball = null;
      this.sortedFireballs = mc.world
         .entities
         .stream()
         .filter(obj -> this.isValidFireball((Entity)obj))
         .sorted(Comparator.comparingDouble(obj2 -> mc.player.distanceTo((Entity)obj2)))
         .toArray();
      if (this.sortedFireballs.length > 0) {
         this.targetFireball = (Entity)this.sortedFireballs[0];
      }

      if (!this.noRotate.getValue()) {
         if (this.canTargetFireball() && !BlockUtil.isScaffoldActiveAndValid() && ClientManagers.moduleManager.killAura.target == null) {
            Rotation rotation = this.calculateRotationToEntity(this.targetFireball);
            ClientManagers.rotationController.requestRotation(rotation, -1, this);
         }
      } else if (this.targetFireball != null && (!mc.interactionManager.isMiningBlock || !this.notWhileDigging.getValue()) && mc.isNotInGui()) {
         double attackRange = mc.player.canSee(this.targetFireball) ? this.range.getValue() : Math.min(3.0, this.range.getValue());
         if (mc.player.distanceTo(this.targetFireball) < attackRange) {
            long delayMs = this.delay.getValue() != 0.0 ? (long)(this.delay.getValue() + DefaultRandomGenerator.instance.nextSecureInt(0, 60)) : 0L;
            if (this.timeHelper.reached(delayMs)) {
               mc.player.swingArm();
               mc.interactionManager.attackEntity(mc.player, this.targetFireball);
               this.timeHelper.reset();
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.rotating = this.canTargetFireball() && !this.noRotate.getValue() && ClientManagers.rotationController.isOwnedBy(this);
      if (this.canTargetFireball() && !this.noRotate.getValue() && mc.crosshairTarget != null && mc.crosshairTarget.type == Type.ENTITY) {
         long delayMs = this.delay.getValue() != 0.0 ? (long)(this.delay.getValue() + DefaultRandomGenerator.instance.nextSecureInt(0, 60)) : 0L;
         if (this.timeHelper.reached(delayMs)) {
            if (this.slowDown.getValue()) {
               event.addLeftClicks(1);
            } else {
               event.addLeftClicks(1);
               event.setLeftClickAction(() -> {
                  mc.player.swingArm();
                  if (mc.crosshairTarget.entity != null) {
                     mc.player.networkHandler.sendPacket(new PlayerInteractEntityC2SPacket(mc.crosshairTarget.entity, Action.ATTACK));
                  }
               });
            }

            this.timeHelper.reset();
         }
      }
   }

   private boolean canTargetFireball() {
      return this.targetFireball != null
         && ClientManagers.moduleManager.killAura.target == null
         && !BlockUtil.isScaffoldActiveAndValid()
         && mc.isNotInGui()
         && (!mc.interactionManager.isMiningBlock || !this.notWhileDigging.getValue());
   }

   private boolean isValidFireball(Entity entity) {
      return entity instanceof ProjectileEntity
         && entity.ticks > this.ticksExisted.getValue()
         && mc.player.distanceTo(entity) < this.preAimRange.getValue()
         && mc.player.distanceTo(entity) <= mc.player.distanceTo(entity.lastX, entity.lastY, entity.lastZ);
   }

   private static boolean isNoRotateEnabled() {
      return ClientManagers.moduleManager.antiFireBall.noRotate.getValue();
   }

   private static boolean isRotateEnabled() {
      return !ClientManagers.moduleManager.antiFireBall.noRotate.getValue();
   }
}
