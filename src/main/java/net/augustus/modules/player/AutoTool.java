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
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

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
      if (mc.player != null && mc.world != null) {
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
      if (mc.options.attackKey.getPressTime() > 0) {
         this.lastClickTimer.reset();
      }

      double d = 0.0;
      HitResult objectMouseOver = mc.crosshairTarget;
      HitResult hit = ClientManagers.moduleManager.fucker.overrideRayTraceResult(objectMouseOver);
      int n = -1;
      if (hit != null && mc.interactionManager.hasAttackCooldown()) {
         d = 1.0;
         ItemStack stack = this.silent.getValue()
            ? SilentSlotManager.heldItemStack
            : mc.player.playerMenu.getSlot(SilentSlotManager.clientHotbarSlot + 36).getItem();
         if (!mc.player.hasItemInUse()) {
            for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
               ItemStack stack2 = mc.player.playerMenu.getSlot(i).getItem();
               if (stack2 != null) {
                  Item item = stack2.getItem();
                  if (hit.type == Type.BLOCK
                     && hit.getPos() != null
                     && this.tools.getValue()
                     && (forceToolSwitch || mc.options.attackKey.isPressed())
                     && (
                        item instanceof ToolItem
                           || item instanceof SwordItem && mc.world.getBlockState(hit.getPos()).getBlock().equals(Blocks.WEB)
                           || item instanceof ShearsItem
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
            for (int j = 36; j < mc.player.playerMenu.slots.size(); j++) {
               ItemStack stack3 = mc.player.playerMenu.getSlot(j).getItem();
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

      if (BlockUtil.isScaffoldActiveAndValid() || this.onlyAtSneak.getValue() && !mc.options.sneakKey.isPressed()) {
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

   private boolean shouldSwitchToWeapon(HitResult hit) {
      if (this.sword.getValue()) {
         if (ClientManagers.moduleManager.killAura.isToggled()) {
            KillAura killAura = ClientManagers.moduleManager.killAura;
            if (ClientManagers.rotationController.isOwnedBy(killAura) && ClientManagers.moduleManager.killAura.target != null && !mc.player.hasItemInUse()) {
               return true;
            }
         }

         if (mc.options.attackKey.getPressTime() <= 0
            && !mc.options.attackKey.isPressed()
            && this.lastAttackTimer.reached(650L)
            && this.lastClickTimer.reached(250L)) {
            return false;
         }

         if (hit == null || hit.type != Type.BLOCK) {
            Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
            double d = 1.0;
            double d2 = 6.0;
            HitResult hit2 = RayTraceUtil.rayTraceEntity(1.0F, previousRotation, d2, d);
            return hit2 != null && hit2.type == Type.ENTITY && hit2.entity instanceof LivingEntity;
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

   private double scoreMiningTool(ItemStack stack, HitResult hit) {
      double d = 0.0;
      if (stack != null && (stack.getItem() instanceof ToolItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem)) {
         double strVsBlock = stack.getItem().getMiningSpeed(stack, mc.world.getBlockState(hit.getPos()).getBlock());
         Item item = stack.getItem();
         if (!(item instanceof AxeItem) && !(item instanceof PickaxeItem) && !(stack.getItem() instanceof ShovelItem)) {
            d = strVsBlock;
         } else {
            d += strVsBlock + (strVsBlock > 1.0 ? EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack) : 0);
         }

         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.SILK_TOUCH.id, stack) / 11.0;
         d += EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) / 33.0;
         return d - stack.getDamage() / 10000.0;
      } else {
         return 1.0;
      }
   }

   private double scoreWeapon(ItemStack stack) {
      double d = 0.0;
      if (stack != null) {
         if (stack.getItem() instanceof SwordItem) {
            d += net.augustus.utils.player.InventoryUtil.swordDamage((net.minecraft.item.SwordItem)stack.getItem()) + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25F;
            d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 11.0;
            d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 11.0;
            d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
            d += 0.001;
         } else if (stack.getItem() instanceof ToolItem) {
            d += ((ToolItem)stack.getItem()).getDamageVsEntity() + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25F;
            d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 11.0;
            d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 11.0;
            d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
         }
      }

      return d;
   }
}
