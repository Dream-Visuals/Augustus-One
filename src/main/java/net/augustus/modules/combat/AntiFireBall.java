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
import net.minecraft.unmapped.C_34253829;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_94816707.C_11587539;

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
   private C_42232651 targetFireball;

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
      this.sortedFireballs = mc.f_26407825
         .f_97717459
         .stream()
         .filter(obj -> this.isValidFireball((C_42232651)obj))
         .sorted(Comparator.comparingDouble(obj2 -> mc.f_28396371.m_22973163((C_42232651)obj2)))
         .toArray();
      if (this.sortedFireballs.length > 0) {
         this.targetFireball = (C_42232651)this.sortedFireballs[0];
      }

      if (!this.noRotate.getValue()) {
         if (this.canTargetFireball() && !BlockUtil.isScaffoldActiveAndValid() && ClientManagers.moduleManager.killAura.target == null) {
            Rotation rotation = this.calculateRotationToEntity(this.targetFireball);
            ClientManagers.rotationController.requestRotation(rotation, -1, this);
         }
      } else if (this.targetFireball != null && (!mc.f_17639899.f_02920086 || !this.notWhileDigging.getValue()) && mc.isNotInGui()) {
         double attackRange = mc.f_28396371.m_52308176(this.targetFireball) ? this.range.getValue() : Math.min(3.0, this.range.getValue());
         if (mc.f_28396371.m_22973163(this.targetFireball) < attackRange) {
            long delayMs = this.delay.getValue() != 0.0 ? (long)(this.delay.getValue() + DefaultRandomGenerator.instance.nextSecureInt(0, 60)) : 0L;
            if (this.timeHelper.reached(delayMs)) {
               mc.f_28396371.m_68509015();
               mc.f_17639899.m_41462154(mc.f_28396371, this.targetFireball);
               this.timeHelper.reset();
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      this.rotating = this.canTargetFireball() && !this.noRotate.getValue() && ClientManagers.rotationController.isOwnedBy(this);
      if (this.canTargetFireball() && !this.noRotate.getValue() && mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796) {
         long delayMs = this.delay.getValue() != 0.0 ? (long)(this.delay.getValue() + DefaultRandomGenerator.instance.nextSecureInt(0, 60)) : 0L;
         if (this.timeHelper.reached(delayMs)) {
            if (this.slowDown.getValue()) {
               event.addLeftClicks(1);
            } else {
               event.addLeftClicks(1);
               event.setLeftClickAction(() -> {
                  mc.f_28396371.m_68509015();
                  if (mc.f_81460813.f_38514196 != null) {
                     mc.f_28396371.f_92520382.m_43500316(new C_94816707(mc.f_81460813.f_38514196, C_11587539.f_13181237));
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
         && (!mc.f_17639899.f_02920086 || !this.notWhileDigging.getValue());
   }

   private boolean isValidFireball(C_42232651 entity) {
      return entity instanceof C_34253829
         && entity.f_41909716 > this.ticksExisted.getValue()
         && mc.f_28396371.m_22973163(entity) < this.preAimRange.getValue()
         && mc.f_28396371.m_22973163(entity) <= mc.f_28396371.m_65039111(entity.f_59999765, entity.f_90348373, entity.f_88346412);
   }

   private static boolean isNoRotateEnabled() {
      return ClientManagers.moduleManager.antiFireBall.noRotate.getValue();
   }

   private static boolean isRotateEnabled() {
      return !ClientManagers.moduleManager.antiFireBall.noRotate.getValue();
   }
}
