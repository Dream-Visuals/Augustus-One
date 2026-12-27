package baritone.utils;

import baritone.Baritone;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;

public class ToolSet {
   private final Map breakStrengthCache = new HashMap();
   private final Function backendCalculation;
   private final C_57778754 player;

   public int getBestSlot(C_81592558 block, boolean flag) {
      return this.getBestSlot(block, flag, false);
   }

   public static double calculateSpeedVsBlock(C_88708284 stack, C_15815210 state) {
      if (stack == null) {
         return 0.0;
      } else {
         float blockHardness = state.m_41958956().m_01230849(null, null);
         if (blockHardness < 0.0F) {
            return -1.0;
         } else {
            float strVsBlock = stack.m_23235460().m_08058187(stack, state.m_41958956());
            if (strVsBlock > 1.0F) {
               int enchantmentLevel = C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack);
               if (enchantmentLevel > 0 && stack.m_23235460() != null) {
                  strVsBlock += enchantmentLevel * enchantmentLevel + 1;
               }
            }

            strVsBlock /= blockHardness;
            return !state.m_41958956().m_80029306().m_84337147() && (stack.m_23235460() == null || !stack.m_23136780(state.m_41958956()))
               ? strVsBlock / 100.0F
               : strVsBlock / 30.0F;
         }
      }
   }

   public boolean hasSilkTouch(C_88708284 stack) {
      return C_47465897.m_17657909(C_24720596.f_62021520.f_24269289, stack) > 0;
   }

   public int getBestSlot(C_81592558 block, boolean flag, boolean flag2) {
      if (!(Boolean)Baritone.settings().autoTool.value && flag2) {
         return this.player.f_29439708.f_13682807;
      } else {
         int n = 0;
         double negativeinfinity = Double.NEGATIVE_INFINITY;
         int minvalue = Integer.MIN_VALUE;
         boolean flag3 = false;
         C_15815210 defaultState = block.m_52891069();

         for (int i = 0; i < 9; i++) {
            C_88708284 stackInSlot = this.player.f_29439708.m_87969967(i);
            if (((Boolean)Baritone.settings().useSwordToMine.value || !(stackInSlot.m_23235460() instanceof C_64104387))
               && (
                  !(Boolean)Baritone.settings().itemSaver.value
                     || stackInSlot.m_30227787() + (Integer)Baritone.settings().itemSaverThreshold.value < stackInSlot.m_74550539()
                     || stackInSlot.m_74550539() <= 1
               )) {
               double d = calculateSpeedVsBlock(stackInSlot, defaultState);
               boolean flag4 = this.hasSilkTouch(stackInSlot);
               if (d > negativeinfinity) {
                  negativeinfinity = d;
                  n = i;
                  minvalue = this.getMaterialCost(stackInSlot);
                  flag3 = flag4;
               } else if (d == negativeinfinity) {
                  int materialCost = this.getMaterialCost(stackInSlot);
                  if (materialCost < minvalue && (flag4 || !flag3) || flag && !flag3 && flag4) {
                     negativeinfinity = d;
                     n = i;
                     minvalue = materialCost;
                     flag3 = flag4;
                  }
               }
            }
         }

         return n;
      }
   }

   public double getStrVsBlock(C_15815210 state) {
      return (Double)this.breakStrengthCache.computeIfAbsent(state.m_41958956(), this.backendCalculation);
   }

   private int getMaterialCost(C_88708284 stack) {
      if (stack == null) {
         return -1;
      } else {
         return stack.m_23235460() instanceof C_53672520 ? ((C_53672520)stack.m_23235460()).m_69993375().m_73635374() : -1;
      }
   }

   public ToolSet(C_57778754 player2) {
      this.player = player2;
      if ((Boolean)Baritone.settings().considerPotionEffects.value) {
         double d = this.potionAmplifier();
         Function<Double, Double> function = d2 -> d * d2;
         this.backendCalculation = function.compose(
            obj -> calculateSpeedVsBlock(this.player.f_29439708.m_87969967(this.getBestSlot((C_81592558)obj, false, true)), ((C_81592558)obj).m_52891069())
               * this.avoidanceMultiplier((C_81592558)obj)
         );
      } else {
         this.backendCalculation = obj2 -> calculateSpeedVsBlock(
               this.player.f_29439708.m_87969967(this.getBestSlot((C_81592558)obj2, false, true)), ((C_81592558)obj2).m_52891069()
            )
            * this.avoidanceMultiplier((C_81592558)obj2);
      }
   }

   private double avoidanceMultiplier(C_81592558 block) {
      return ((List)Baritone.settings().blocksToAvoidBreaking.value).contains(block) ? (Double)Baritone.settings().avoidBreakingMultiplier.value : 1.0;
   }

   private double potionAmplifier() {
      double d = 1.0;
      if (this.player.m_27258118(C_26934808.f_17080843)) {
         d *= 1.0 + (this.player.m_71815087(C_26934808.f_17080843).m_93377630() + 1) * 0.2;
      }

      if (this.player.m_27258118(C_26934808.f_69062312)) {
         switch (this.player.m_71815087(C_26934808.f_69062312).m_93377630()) {
            case 0:
               d *= 0.3;
               break;
            case 1:
               d *= 0.09;
               break;
            case 2:
               d *= 0.0027;
               break;
            default:
               d *= 8.1E-4;
         }
      }

      return d;
   }
}
