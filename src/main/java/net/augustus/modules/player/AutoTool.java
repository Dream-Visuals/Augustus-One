package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.KillAura;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_17309128;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_50456764;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_75759956;
import net.minecraft.unmapped.C_85721786;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class AutoTool extends Module implements SilentSlotListener, AttackEntityListener {
   private final BooleanValue tools = new BooleanValue(this, "Tools", true);
   private final BooleanValue sword = new BooleanValue(this, "Sword", false);
   private final RandomizedRangeSettings delayBeforeSwitch = new RandomizedRangeSettings(this, "DelayBeforeSwitch", 0.0, 0.0, 0.0, 5.0, 0);
   private final RandomizedRangeSettings delayAtItemSwitch = new RandomizedRangeSettings(this, "DelayAtItemSwitch", 0.0, 0.0, 0.0, 5.0, 0);
   private final RandomizedRangeSettings backSwitchDelay = new RandomizedRangeSettings(this, "BackSwitchDelay", 2.0, 3.0, 0.0, 20.0, 0);
   private final BooleanValue onlyAtSneak = new BooleanValue(this, "OnlyAtSneak", false);
   private final BooleanValue silent = new BooleanValue(this, "Silent", true);
   private int selectedSlot = 0;
   private int previousBestSlot = 0;
   private int ticksSinceToolNeeded = 0;
   private int ticksWithBestTool = 0;
   private int ticksSinceSlotChange = 0;
   private final TimeHelper lastAttackTimer = new TimeHelper();
   private final TimeHelper lastClickTimer = new TimeHelper();
   public static boolean forceToolSwitch = false;

   public AutoTool() {
      super("AutoTool", "AutoWerkzeug", new Color(237, 237, 0), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         this.selectedSlot = -1;
         this.ticksSinceToolNeeded = 0;
         this.ticksWithBestTool = 0;
         this.ticksSinceSlotChange = 0;
         this.delayBeforeSwitch.nextValue();
         this.delayAtItemSwitch.nextValue();
         this.backSwitchDelay.nextValue();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(1);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      this.lastAttackTimer.reset();
   }

   @Override
   public void onPostSilentSlot() {
      if (mc.f_58088711.f_16700522.getPressTime() > 0) {
         this.lastClickTimer.reset();
      }

      double d = 0.0;
      C_24654288 objectMouseOver = mc.f_81460813;
      C_24654288 hit = ClientManagers.moduleManager.fucker.overrideRayTraceResult(objectMouseOver);
      int n = -1;
      if (hit != null && mc.f_17639899.m_55852432()) {
         d = 1.0;
         C_88708284 stack = this.silent.getValue()
            ? SilentSlotManager.heldItemStack
            : mc.f_28396371.f_67740326.m_89372629(SilentSlotManager.clientHotbarSlot + 36).m_96527510();
         if (!mc.f_28396371.m_14571956()) {
            for (int i = 36; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
               C_88708284 stack2 = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
               if (stack2 != null) {
                  C_98888256 item = stack2.m_23235460();
                  if (hit.f_92820457 == C_25850426.f_13890456
                     && hit.m_76126067() != null
                     && this.tools.getValue()
                     && (forceToolSwitch || mc.f_58088711.f_16700522.m_70603120())
                     && (
                        item instanceof C_53672520
                           || item instanceof C_64104387 && mc.f_26407825.m_77852500(hit.m_76126067()).m_41958956().equals(C_53524147.f_45012908)
                           || item instanceof C_17309128
                     )) {
                     double d2 = this.scoreMiningTool(stack2, hit);
                     double d3 = this.scoreMiningTool(stack, hit);
                     if (d2 > 1.0 && d2 > d3 && d2 > d) {
                        n = i - 36;
                        d = d2;
                     }
                  }
               }
            }
         }

         if (this.shouldSwitchToWeapon(hit)) {
            for (int j = 36; j < mc.f_28396371.f_67740326.f_84566804.size(); j++) {
               C_88708284 stack3 = mc.f_28396371.f_67740326.m_89372629(j).m_96527510();
               if (stack3 != null) {
                  double d4 = this.scoreWeapon(stack3);
                  double d5 = this.scoreWeapon(stack) + 0.01;
                  if (d4 > 1.0 && d4 > d5 && d4 > d) {
                     n = j - 36;
                     d = d4;
                  }
               }
            }
         }
      }

      if (n < 0) {
         this.ticksWithBestTool = 0;
         if (this.previousBestSlot >= 0) {
            this.delayBeforeSwitch.nextValue();
         }
      } else {
         this.ticksWithBestTool++;
      }

      boolean flag = false;
      if (n != this.selectedSlot && this.selectedSlot > 0 && n > 0) {
         if (this.ticksSinceSlotChange < this.delayAtItemSwitch.getLastIntValue()) {
            flag = true;
         }

         this.ticksSinceSlotChange++;
      } else {
         if (this.ticksSinceSlotChange > 0) {
            this.delayAtItemSwitch.nextValue();
         }

         this.ticksSinceSlotChange = 0;
      }

      if (n != -1) {
         if (!flag) {
            this.selectedSlot = n;
         }

         this.resetBackSwitchTimer();
      }

      if (BlockUtil.isScaffoldActiveAndValid() || this.onlyAtSneak.getValue() && !mc.f_58088711.f_89071996.m_70603120()) {
         this.selectedSlot = -1;
      }

      if (n >= 0 && this.ticksWithBestTool < this.delayBeforeSwitch.getLastIntValue() + 1) {
         this.selectedSlot = -1;
      }

      if (n < 0 && this.ticksSinceToolNeeded > this.backSwitchDelay.getLastIntValue()) {
         this.selectedSlot = -1;
      }

      if (this.selectedSlot > -1 && this.selectedSlot < 9) {
         SilentSlotManager.requestSlot(this, 8, this.selectedSlot, this.silent.getValue());
      }

      this.ticksSinceToolNeeded++;
      this.previousBestSlot = n;
   }

   private boolean shouldSwitchToWeapon(C_24654288 hit) {
      if (this.sword.getValue()) {
         if (ClientManagers.moduleManager.killAura.isToggled()) {
            KillAura killAura = ClientManagers.moduleManager.killAura;
            if (ClientManagers.rotationController.isOwnedBy(killAura) && ClientManagers.moduleManager.killAura.target != null && !mc.f_28396371.m_14571956()) {
               return true;
            }
         }

         if (mc.f_58088711.f_16700522.getPressTime() <= 0
            && !mc.f_58088711.f_16700522.m_70603120()
            && this.lastAttackTimer.reached(650L)
            && this.lastClickTimer.reached(250L)) {
            return false;
         }

         if (hit == null || hit.f_92820457 != C_25850426.f_13890456) {
            Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
            double d = 1.0;
            double d2 = 6.0;
            C_24654288 hit2 = RayTraceUtil.rayTraceEntity(1.0F, previousRotation, d2, d);
            return hit2 != null && hit2.f_92820457 == C_25850426.f_19478796 && hit2.f_38514196 instanceof C_74425583;
         }
      }

      return false;
   }

   private void resetBackSwitchTimer() {
      if (this.ticksSinceToolNeeded > 1) {
         this.backSwitchDelay.nextValue();
      }

      this.ticksSinceToolNeeded = 0;
   }

   private double scoreMiningTool(C_88708284 stack, C_24654288 hit) {
      double d = 0.0;
      if (stack != null && (stack.m_23235460() instanceof C_53672520 || stack.m_23235460() instanceof C_64104387 || stack.m_23235460() instanceof C_17309128)) {
         double strVsBlock = stack.m_23235460().m_08058187(stack, mc.f_26407825.m_77852500(hit.m_76126067()).m_41958956());
         C_98888256 item = stack.m_23235460();
         if (!(item instanceof C_85721786) && !(item instanceof C_50456764) && !(stack.m_23235460() instanceof C_75759956)) {
            d = strVsBlock;
         } else {
            d += strVsBlock + (strVsBlock > 1.0 ? C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack) : 0);
         }

         d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_62021520.f_24269289, stack) / 11.0;
         d += C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) / 33.0;
         return d - stack.m_30227787() / 10000.0;
      } else {
         return 1.0;
      }
   }

   private double scoreWeapon(C_88708284 stack) {
      double d = 0.0;
      if (stack != null) {
         if (stack.m_23235460() instanceof C_64104387) {
            d += InventoryUtil.swordDamage((C_64104387)stack.m_23235460()) + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25F;
            d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 11.0;
            d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 11.0;
            d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
            d += 0.001;
         } else if (stack.m_23235460() instanceof C_53672520) {
            d += ((C_53672520)stack.m_23235460()).getDamageVsEntity() + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25F;
            d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 11.0;
            d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 11.0;
            d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
         }
      }

      return d;
   }
}
