package baritone.utils;

import baritone.Baritone;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;

public class ToolSet {
   private final Map breakStrengthCache = new HashMap();
   private final Function backendCalculation;
   private final LocalClientPlayerEntity player;

   public int getBestSlot(Block block, boolean flag) {
      return this.getBestSlot(block, flag, false);
   }

   public static double calculateSpeedVsBlock(ItemStack stack, BlockState state) {
      if (stack == null) {
         return 0.0;
      }

      float blockHardness = state.getBlock().getMiningTime(null, null);
      if (blockHardness < 0.0F) {
         return -1.0;
      }

      float strVsBlock = stack.getItem().getMiningSpeed(stack, state.getBlock());
      if (strVsBlock > 1.0F) {
         int enchantmentLevel = EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack);
         if (enchantmentLevel > 0 && stack.getItem() != null) {
            strVsBlock += enchantmentLevel * enchantmentLevel + 1;
         }
      }

      strVsBlock /= blockHardness;
      return state.getBlock().getMaterial().isToolNotRequired() || stack.getItem() != null && stack.canMineBlock(state.getBlock())
         ? strVsBlock / 30.0F
         : strVsBlock / 100.0F;
   }

   public boolean hasSilkTouch(ItemStack stack) {
      return EnchantmentHelper.getLevel(Enchantment.SILK_TOUCH.id, stack) > 0;
   }

   public int getBestSlot(Block block, boolean flag, boolean flag2) {
      if (!(Boolean)Baritone.settings().autoTool.value && flag2) {
         return this.player.inventory.selectedSlot;
      }

      int n = 0;
      double negativeinfinity = Double.NEGATIVE_INFINITY;
      int minvalue = Integer.MIN_VALUE;
      boolean flag3 = false;
      BlockState defaultState = block.defaultState();

      for (int i = 0; i < 9; i++) {
         ItemStack stackInSlot = this.player.inventory.getItem(i);
         if (((Boolean)Baritone.settings().useSwordToMine.value || !(stackInSlot.getItem() instanceof SwordItem))
            && (
               !(Boolean)Baritone.settings().itemSaver.value
                  || stackInSlot.getDamage() + (Integer)Baritone.settings().itemSaverThreshold.value < stackInSlot.getMaxDamage()
                  || stackInSlot.getMaxDamage() <= 1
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

   public double getStrVsBlock(BlockState state) {
      return (Double)this.breakStrengthCache.computeIfAbsent(state.getBlock(), this.backendCalculation);
   }

   private int getMaterialCost(ItemStack stack) {
      if (stack == null) {
         return -1;
      } else {
         return stack.getItem() instanceof ToolItem ? ((ToolItem)stack.getItem()).getTier().getLevel() : -1;
      }
   }

   public ToolSet(LocalClientPlayerEntity player2) {
      this.player = player2;
      if ((Boolean)Baritone.settings().considerPotionEffects.value) {
         double d = this.potionAmplifier();
         Function<Double, Double> function = d2 -> d * d2;
         this.backendCalculation = function.compose(
            obj -> calculateSpeedVsBlock(this.player.inventory.getItem(this.getBestSlot((Block)obj, false, true)), ((Block)obj).defaultState())
               * this.avoidanceMultiplier((Block)obj)
         );
      } else {
         this.backendCalculation = obj2 -> calculateSpeedVsBlock(
               this.player.inventory.getItem(this.getBestSlot((Block)obj2, false, true)), ((Block)obj2).defaultState()
            )
            * this.avoidanceMultiplier((Block)obj2);
      }
   }

   private double avoidanceMultiplier(Block block) {
      return ((List)Baritone.settings().blocksToAvoidBreaking.value).contains(block) ? (Double)Baritone.settings().avoidBreakingMultiplier.value : 1.0;
   }

   private double potionAmplifier() {
      double d = 1.0;
      if (this.player.hasStatusEffect(StatusEffect.HASTE)) {
         d *= 1.0 + (this.player.getEffectInstance(StatusEffect.HASTE).getAmplifier() + 1) * 0.2;
      }

      if (this.player.hasStatusEffect(StatusEffect.MINING_FATIGUE)) {
         switch (this.player.getEffectInstance(StatusEffect.MINING_FATIGUE).getAmplifier()) {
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
