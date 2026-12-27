package net.augustus.modules.movement;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.MoveInputStage;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.minecraft.unmapped.C_29057998;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class ArrowDodger extends Module implements MoveInputListener, ClickListener, SilentSlotListener {
   private final BooleanValue doge = (BooleanValue)new BooleanValue(this, "Doge", true).markVisualOnly();
   private final DoubleValue arrowHitboxExpand;
   private final BooleanValue releaseItemAtCollisionIncoming;
   private final BooleanValue notWhileEating;
   private final BooleanValue inInv;
   private int dodgeForward;
   private int dodgeStrafe;
   private boolean arrowIncoming;

   public ArrowDodger() {
      super("ArrowDodger", "PfeilAusweicher", new Color(49, 234, 247), Categorys.MOVEMENT);
      DoubleValue arrowHitboxExpandSetting = new DoubleValue(this, "Arrow hitbox expand", 0.2, 0.0, 2.0, 2);
      BooleanValue doge2 = this.doge;
      this.arrowHitboxExpand = (DoubleValue)arrowHitboxExpandSetting.visibleWhen(() -> doge2.getValue()).markVisualOnly();
      this.releaseItemAtCollisionIncoming = (BooleanValue)new BooleanValue(this, "Release item at collision incoming", true).markVisualOnly();
      this.notWhileEating = (BooleanValue)new BooleanValue(this, "NotWhileEating", false).markVisualOnly();
      this.inInv = (BooleanValue)new BooleanValue(this, "InInv", false).markVisualOnly();
      this.dodgeForward = -2;
      this.dodgeStrafe = -2;
      this.arrowIncoming = false;
   }

   @Override
   public void onEnable() {
      this.arrowIncoming = false;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.dodgeForward != -2 && this.doge.getValue()) {
         event.setMoveStrafe(this.dodgeStrafe);
         event.setMoveForward(this.dodgeForward);
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.releaseItemAtCollisionIncoming.getValue() && this.arrowIncoming && mc.f_28396371.m_01577449() != null && !SilentSlotManager.isOwnedBy(this)) {
         event.setAllowRightClick(false);
         event.setRightMouseDown(false);
      }
   }

   @Override
   public void onPostSilentSlot() {
      if ((!this.notWhileEating.getValue() || !mc.f_28396371.m_96360515()) && (this.inInv.getValue() || mc.isNotInGui())) {
         this.dodgeForward = -2;
         this.dodgeStrafe = -2;
         int maxvalue = Integer.MAX_VALUE;
         ArrayList<ArrayList> list = new ArrayList();

         for (C_42232651 entity : mc.f_26407825.f_97717459) {
            if (entity instanceof C_29057998 && entity.f_41909716 >= 1) {
               ProjectileSimulator projectileSimulator = new ProjectileSimulator();
               projectileSimulator.initFromArrow((C_29057998)entity);
               ArrayList list2 = projectileSimulator.simulateArrowTrajectoryWithExpand(200, (float)this.arrowHitboxExpand.getValue());
               if (projectileSimulator.getHitResult() != null && projectileSimulator.getHitResult().f_38514196 instanceof C_57778754) {
                  list.add(list2);
                  if (projectileSimulator.hitTick < maxvalue) {
                     maxvalue = projectileSimulator.hitTick;
                  }
               }
            }
         }

         if (!list.isEmpty() && this.doge.getValue()) {
            list.sort(Comparator.comparingDouble(obj -> ((ArrayList)obj).size()));
            double minvalue = Double.MIN_VALUE;

            for (int i = -1; i < 2; i++) {
               for (int j = -1; j < 2; j++) {
                  double[] doubles = PlayerUtil.predictPlayerPosition(
                     maxvalue,
                     mc.f_28396371,
                     mc.f_28396371.f_78826675,
                     mc.f_28396371.f_31030949,
                     mc.f_28396371.f_97691941,
                     mc.f_28396371.f_80130373,
                     new EventMoveInput(j, i, mc.f_28396371.f_92990329.f_92317429, mc.f_28396371.f_92990329.f_28813338, MoveInputStage.PRE)
                  );
                  float f3 = mc.f_28396371.f_89295741 / 2.0F + 0.1F;
                  C_82690114 box = new C_82690114(
                     doubles[0] - f3, doubles[1] - 0.1F, doubles[2] - f3, doubles[0] + f3, doubles[1] + mc.f_28396371.f_80245663 + 0.1F, doubles[2] + f3
                  );
                  double d4 = 0.0;

                  for (ArrayList<C_94584382> list3 : list) {
                     C_94584382 vec = list3.stream()
                        .min(Comparator.comparingDouble(obj2 -> obj2.m_74339345(RotationUtil.clampPointToBox(obj2, box))))
                        .orElse(null);
                     if (vec != null) {
                        d4 += vec.m_74339345(RotationUtil.clampPointToBox(vec, box));
                     }
                  }

                  if (d4 > minvalue) {
                     this.dodgeForward = i;
                     this.dodgeStrafe = j;
                     minvalue = d4;
                  }
               }
            }
         }

         this.arrowIncoming = !list.isEmpty();
         if (this.releaseItemAtCollisionIncoming.getValue() && this.arrowIncoming && mc.f_28396371.m_01577449() != null && mc.f_28396371.m_91163182() > 0) {
            SilentSlotManager.requestSlot(
               this, 6, mc.f_28396371.f_29439708.f_13682807 == 8 ? mc.f_28396371.f_29439708.f_13682807 - 1 : mc.f_28396371.f_29439708.f_13682807 + 1
            );
         }
      } else {
         this.arrowIncoming = false;
         this.dodgeForward = -2;
      }
   }
}
