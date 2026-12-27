package net.augustus.modules.legit;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoWater extends Module implements ClickListener, SilentSlotListener {
   private final BooleanValue autoSlot = (BooleanValue)new BooleanValue(this, "AutoSlot", true).markVisualOnly();
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private int bucketHotbarSlot = -1;
   private int ticksSinceLastUse;
   private C_32594356 lastAimedBlockPos = null;

   public AutoWater() {
      super("AutoWater", "AutomatischesWasser", new Color(66, 135, 245), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPostSilentSlot() {
      this.bucketHotbarSlot = -1;
      this.ticksSinceLastUse++;
      if (mc.f_28396371 != null
         && ClientManagers.rotationController.hasNoActiveOwner()
         && mc.f_81460813 != null
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         && this.lastAimedBlockPos != null
         && this.lastAimedBlockPos.equalsPos(mc.f_81460813.m_76126067())) {
         C_32594356 pos = mc.f_81460813.m_76126067().m_39481470(mc.f_81460813.f_72698539);
         C_82690114 box = new C_82690114(
            pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), pos.m_32364273() + 1, pos.m_62825721() + 0.9, pos.m_23514936() + 1
         );
         if (box.m_39770760(mc.f_28396371.m_41837471().m_76425512(-0.1, 0.0, -0.1)) && mc.f_28396371.m_52552341()) {
            int n;
            if (this.autoSlot.getValue()) {
               n = this.findBucketHotbarSlot();
            } else {
               n = this.checkBucketSlot(mc.f_28396371.f_29439708.f_13682807 + 36);
            }

            this.bucketHotbarSlot = n;
         }

         boolean flag = false;
         C_15815210 blockState = mc.f_26407825.m_77852500(pos);
         if (blockState.m_41958956() instanceof C_13709197) {
            flag = (Integer)blockState.m_55588988(C_13709197.f_64120905) == 0;
         }

         boolean flag2 = false;
         box = new C_82690114(pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), pos.m_32364273() + 1, pos.m_62825721() + 4.5, pos.m_23514936() + 1);
         if (box.m_39770760(mc.f_28396371.m_41837471())) {
            flag2 = true;
         }

         if ((
               mc.f_28396371.f_80036488 > 3.0F && mc.f_81460813.f_72698539 == C_28786548.f_59813843 && flag2
                  || mc.f_28396371.f_80036488 == 0.0F && mc.f_28396371.m_26067036() && flag
            )
            && mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
            int n4;
            if (this.autoSlot.getValue()) {
               n4 = this.findBucketHotbarSlot();
            } else {
               n4 = this.checkBucketSlot(mc.f_28396371.f_29439708.f_13682807 + 36);
            }

            this.bucketHotbarSlot = n4;
         }
      }

      this.lastAimedBlockPos = mc.f_81460813 == null ? null : mc.f_81460813.m_76126067();
      if (this.autoSlot.getValue() && this.bucketHotbarSlot != -1) {
         SilentSlotManager.requestSlot(this, 5, this.bucketHotbarSlot, this.silentSlotSwitching.getValue());
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.bucketHotbarSlot != -1 && this.ticksSinceLastUse > 2) {
         event.addRightClicks(1);
         this.ticksSinceLastUse = 0;
      }
   }

   private int findBucketHotbarSlot() {
      for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null
            && (
               stack.m_23235460() == C_98888256.m_06629599(326) && !mc.f_28396371.m_26067036()
                  || stack.m_23235460() == C_98888256.m_06629599(325) && mc.f_28396371.f_80036488 < 1.0F && mc.f_28396371.m_26067036()
            )) {
            return i - 36;
         }
      }

      return -1;
   }

   private int checkBucketSlot(int n) {
      C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(n).m_96527510();
      return stack == null
            || (stack.m_23235460() != C_98888256.m_06629599(326) || mc.f_28396371.m_26067036())
               && (stack.m_23235460() != C_98888256.m_06629599(325) || !(mc.f_28396371.f_80036488 < 1.0F) || !mc.f_28396371.m_26067036())
         ? -1
         : n - 36;
   }
}
