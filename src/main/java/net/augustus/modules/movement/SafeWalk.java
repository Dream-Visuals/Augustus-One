package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;

public class SafeWalk extends Module implements SafeWalkListener, MoveInputListener {
   private final StringValue mode = new StringValue(this, "Mode", "Basic", new String[]{"Basic", "Sneak"});
   private final BooleanValue inAir = (BooleanValue)new BooleanValue(this, "InAir", true).withDisplayName("In air");
   private final BooleanValue edgeCheck;
   private final BooleanValue activateOnlyIfLookingDown;
   private final DoubleValue pitchToActivate;

   public SafeWalk() {
      super("SafeWalk", "SichererWeg", new Color(115, 135, 26), Categorys.MOVEMENT);
      BooleanValue booleanValue2 = new BooleanValue(this, "EdgeCheck", true);
      BooleanValue inAir2 = this.inAir;
      this.edgeCheck = (BooleanValue)((BooleanValue)booleanValue2.withVisibility(() -> inAir2.getValue())).withDisplayName("Edge Check");
      this.activateOnlyIfLookingDown = new BooleanValue(this, "Activate only if looking down", false);
      this.pitchToActivate = new DoubleValue(this, "Pitch to activate", 70.0, 0.0, 90.0, 0);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(33);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
      if (this.passesPitchCondition()) {
         C_81592558 block = mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 1.0, mc.f_28396371.f_97691941).m_41958956();
         C_81592558 block2 = mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 2.0, mc.f_28396371.f_97691941).m_41958956();
         if (mc.f_28396371.f_47825615) {
            if (this.mode.getSelectedValue().equals("Basic")) {
               event.setSafeWalk(true);
            }
         } else if (this.inAir.getValue() && (block instanceof C_63816781 && block2 instanceof C_63816781 || !this.edgeCheck.getValue())) {
            event.setSafeWalk(true);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.mode.getSelectedValue().equals("Sneak") && !this.passesPitchCondition()) {
         C_81592558 block = mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 1.0, mc.f_28396371.f_97691941).m_41958956();
         C_81592558 block2 = mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 2.0, mc.f_28396371.f_97691941).m_41958956();
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
         float f = mc.f_28396371.f_89295741 / 2.0F;
         C_82690114 box = new C_82690114(doubles[0] - f, doubles[1], doubles[2] - f, doubles[0] + f, doubles[1] + mc.f_28396371.f_80245663, doubles[2] + f);
         boolean flag = false;
         if (!mc.f_28396371.f_47825615 && block instanceof C_63816781 && block2 instanceof C_63816781 || !this.edgeCheck.getValue()) {
            box.m_64578311(0.0, mc.f_28396371.lastGroundY - mc.f_28396371.m_41837471().f_80314167, 0.0);
            flag = true;
         }

         if (mc.f_28396371.f_47825615) {
            flag = true;
         }

         if (flag && mc.f_26407825.m_96987242(mc.f_28396371, box.m_64578311(0.0, -0.51, 0.0).m_76425512(-0.22, 0.0, -0.22)).isEmpty()) {
            event.setSneak(true);
         }
      }
   }

   private boolean passesPitchCondition() {
      return !this.activateOnlyIfLookingDown.getValue() || mc.f_28396371.f_03549461 <= this.pitchToActivate.getValue();
   }
}
