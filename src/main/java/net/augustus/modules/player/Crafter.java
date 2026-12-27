package net.augustus.modules.player;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.player.crafter.CraftingInventoryActions;
import net.augustus.modules.player.crafter.CraftingInventorySnapshot;
import net.augustus.modules.player.crafter.CraftingItemScorer;
import net.augustus.modules.player.crafter.CraftingRecipePlanner;
import net.augustus.modules.player.crafter.CraftingStepExecutor;
import net.augustus.modules.player.crafter.CraftingUpgradeCategory;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.gui.screen.game.inventory.CraftingTableScreen;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;

public class Crafter extends Module implements TickListener, RenderListener, CraftingInventoryActions {
   public final DoubleValue startDelay = new DoubleValue(this, "StartDelay", 100.0, 0.0, 1000.0, 0);
   public final RangeSetting delay = new RangeSetting(this, "Delay", 70.0, 120.0, 0.0, 400.0, 0);
   public final BooleanValue smartDelay = new BooleanValue(this, "SmartDelay", true);
   public final StringValue eventToClick = new StringValue(this, "EventToClick", "EventTick", new String[]{"EventTick", "EventRender"});
   public final StringValue clickMode = new StringValue(this, "ClickMode", "Basic", new String[]{"Basic"});
   private final TimeHelper clickTimer = new TimeHelper();
   private final TimeHelper openTimer = new TimeHelper();
   private int nextClickDelayMs = 0;
   private final List upgradeCategories = this.createUpgradeCategories();
   private int currentCategoryIndex = 0;
   private boolean completed = false;
   private final CraftingStepExecutor craftingStepExecutor = new CraftingStepExecutor();

   public Crafter() {
      super("Crafter", "Handwerker", new Color(123, 230, 10), Categorys.PLAYER);
   }

   private List createUpgradeCategories() {
      CraftingUpgradeCategory craftingUpgradeCategory = new CraftingUpgradeCategory(
         obj -> ((ItemStack)obj).getItem() instanceof ArmorItem && ((ArmorItem)((ItemStack)obj).getItem()).slot == 0,
         obj2 -> CraftingItemScorer.scoreArmor((ItemStack)obj2),
         new Item[]{Items.DIAMOND_HELMET, Items.IRON_HELMET, Items.GOLDEN_HELMET}
      );
      CraftingUpgradeCategory craftingUpgradeCategory2 = new CraftingUpgradeCategory(
         obj3 -> ((ItemStack)obj3).getItem() instanceof ArmorItem && ((ArmorItem)((ItemStack)obj3).getItem()).slot == 1,
         obj4 -> CraftingItemScorer.scoreArmor((ItemStack)obj4),
         new Item[]{Items.DIAMOND_CHESTPLATE, Items.IRON_CHESTPLATE, Items.GOLDEN_CHESTPLATE}
      );
      CraftingUpgradeCategory craftingUpgradeCategory3 = new CraftingUpgradeCategory(
         obj5 -> ((ItemStack)obj5).getItem() instanceof ArmorItem && ((ArmorItem)((ItemStack)obj5).getItem()).slot == 2,
         obj6 -> CraftingItemScorer.scoreArmor((ItemStack)obj6),
         new Item[]{Items.DIAMOND_LEGGINGS, Items.IRON_LEGGINGS, Items.GOLDEN_LEGGINGS}
      );
      CraftingUpgradeCategory craftingUpgradeCategory4 = new CraftingUpgradeCategory(
         obj7 -> ((ItemStack)obj7).getItem() instanceof ArmorItem && ((ArmorItem)((ItemStack)obj7).getItem()).slot == 3,
         obj8 -> CraftingItemScorer.scoreArmor((ItemStack)obj8),
         new Item[]{Items.DIAMOND_BOOTS, Items.IRON_BOOTS, Items.GOLDEN_BOOTS}
      );
      CraftingUpgradeCategory craftingUpgradeCategory5 = new CraftingUpgradeCategory(
         obj9 -> ((ItemStack)obj9).getItem() instanceof SwordItem,
         obj10 -> CraftingItemScorer.scoreSword((ItemStack)obj10),
         new Item[]{Items.DIAMOND_SWORD, Items.IRON_SWORD, Items.GOLDEN_SWORD, Items.STONE_SWORD, Items.WOODEN_SWORD}
      );
      return Arrays.asList(
         craftingUpgradeCategory5,
         craftingUpgradeCategory,
         craftingUpgradeCategory2,
         craftingUpgradeCategory3,
         craftingUpgradeCategory4,
         new CraftingUpgradeCategory(obj11 -> ((ItemStack)obj11).getItem() instanceof FishingRodItem, obj12 -> 1.0, new Item[]{Items.FISHING_ROD})
      );
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.eventToClick.getSelectedValue().equals("EventRender")) {
         this.processCrafting();
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.eventToClick.getSelectedValue().equals("EventTick")) {
         this.processCrafting();
      }
   }

   private void processCrafting() {
      if (!(mc.screen instanceof CraftingTableScreen)) {
         this.resetCraftingState();
      } else if (!this.completed) {
         CraftingTableScreen currentScreen = (CraftingTableScreen)mc.screen;
         if (this.openTimer.reached(this.startDelay.getValue())) {
            long nextClickDelayMs2 = this.nextClickDelayMs;
            if (this.clickTimer.reached(nextClickDelayMs2)) {
               boolean flag;
               if (!this.craftingStepExecutor.isFinished()) {
                  flag = this.craftingStepExecutor.executeNextStep(this, currentScreen);
               } else {
                  this.planNextUpgrade(currentScreen);
                  flag = true;
               }

               if (flag) {
                  this.clickTimer.reset();
                  this.nextClickDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
               }

               return;
            }
         }
      }
   }

   private void planNextUpgrade(CraftingTableScreen guiCrafting) {
      if (this.hasHeldCursorStack()) {
         int n = this.findInventorySlot(guiCrafting, (Item)null, 0);
         if (n >= 0) {
            this.performPickupClick(guiCrafting, n);
         }
      } else {
         CraftingInventorySnapshot snapshot = CraftingInventorySnapshot.capture(guiCrafting);

         while (this.currentCategoryIndex < this.upgradeCategories.size()) {
            CraftingUpgradeCategory craftingUpgradeCategory = (CraftingUpgradeCategory)this.upgradeCategories.get(this.currentCategoryIndex);
            this.currentCategoryIndex++;
            double bestCurrentScore = this.getBestCurrentScore(craftingUpgradeCategory);
            double d = -1.0;
            List list = null;

            for (Item item : (Iterable<Item>)(Iterable)craftingUpgradeCategory.getCandidateItems()) {
               double d2 = craftingUpgradeCategory.score(new ItemStack(item, 1, 0));
               if (!(d2 <= bestCurrentScore) && !(d2 <= d)) {
                  List list2 = CraftingRecipePlanner.planCraftingSteps(item, snapshot);
                  if (list2 != null && !list2.isEmpty()) {
                     d = d2;
                     list = list2;
                  }
               }
            }

            if (list != null) {
               this.craftingStepExecutor.setSteps(list);
               return;
            }
         }

         this.completed = true;
      }
   }

   private double getBestCurrentScore(CraftingUpgradeCategory craftingUpgradeCategory) {
      double d = -1.0;

      for (int i = 0; i < mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null && craftingUpgradeCategory.matches(stack)) {
            d = Math.max(d, craftingUpgradeCategory.score(stack));
         }
      }

      return d;
   }

   private void resetCraftingState() {
      this.craftingStepExecutor.reset();
      this.currentCategoryIndex = 0;
      this.completed = false;
      this.openTimer.reset();
   }

   @Override
   public boolean pickupFromSlot(CraftingTableScreen guiCrafting, int n) {
      return n < 0 ? false : this.performPickupClick(guiCrafting, n);
   }

   @Override
   public boolean placeOneInSlot(CraftingTableScreen guiCrafting, int n) {
      return this.performPlaceClick(guiCrafting, n);
   }

   @Override
   public boolean takeResultSlot(CraftingTableScreen guiCrafting, int n) {
      return this.performShiftClick(guiCrafting, n);
   }

   @Override
   public int findInventorySlot(CraftingTableScreen guiCrafting, Item item, int n) {
      for (int i = 10; i < guiCrafting.menu.slots.size(); i++) {
         ItemStack stack = ((net.minecraft.inventory.slot.InventorySlot)guiCrafting.menu.slots.get(i)).getItem();
         if (item == null) {
            if (stack == null) {
               return i;
            }
         } else if (stack != null && stack.getItem().equals(item) && stack.size >= n) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean hasHeldCursorStack() {
      return mc.player.inventory.getCursorItem() != null;
   }

   private boolean performPickupClick(CraftingTableScreen guiCrafting, int n) {
      InventorySlot slot = (InventorySlot)guiCrafting.menu.slots.get(n);
      if (!this.isSmartDelayElapsed(guiCrafting, slot)) {
         return false;
      }

      guiCrafting.centerPos = this.getSlotCenterPosition(guiCrafting, slot);
      switch (this.clickMode.getSelectedValue()) {
         case "Basic":
            mc.interactionManager.clickSlot(guiCrafting.menu.networkId, n, 0, 0, mc.player);
         case "Other":
         case "Exploit":
         default:
            this.scheduleNextClickDelay();
            return true;
      }
   }

   private boolean performPlaceClick(CraftingTableScreen guiCrafting, int n) {
      if (!this.hasHeldCursorStack()) {
         return false;
      }

      int stackSize = mc.player.inventory.getCursorItem().size;
      InventorySlot slot = (InventorySlot)guiCrafting.menu.slots.get(n);
      if (!this.isSmartDelayElapsed(guiCrafting, slot)) {
         return false;
      }

      guiCrafting.centerPos = this.getSlotCenterPosition(guiCrafting, slot);
      switch (this.clickMode.getSelectedValue()) {
         case "Basic":
            mc.interactionManager.clickSlot(guiCrafting.menu.networkId, n, stackSize == 1 ? 0 : 1, 0, mc.player);
         case "Other":
         case "Exploit":
         default:
            this.scheduleNextClickDelay();
            return true;
      }
   }

   private boolean performShiftClick(CraftingTableScreen guiCrafting, int n) {
      InventorySlot slot = guiCrafting.menu.getSlot(n);
      if (!this.isSmartDelayElapsed(guiCrafting, slot)) {
         return false;
      }

      guiCrafting.centerPos = this.getSlotCenterPosition(guiCrafting, slot);
      switch (this.clickMode.getSelectedValue()) {
         case "Basic":
         case "Other":
            mc.interactionManager.clickSlot(guiCrafting.menu.networkId, n, 0, 1, mc.player);
         case "Exploit":
         default:
            this.scheduleNextClickDelay();
            return true;
      }
   }

   private boolean isSmartDelayElapsed(CraftingTableScreen guiCrafting, InventorySlot slot) {
      if (!this.smartDelay.getValue()) {
         return true;
      } else {
         double d = Math.abs(slot.x + 2 + guiCrafting.x - guiCrafting.centerPos[0]);
         double d2 = Math.abs(slot.y + 2 + guiCrafting.y - guiCrafting.centerPos[1]);
         double d3 = Math.sqrt(d * d + d2 * d2);
         if (d3 > 36.0) {
            long l = (long)((this.delay.getMinValue() + this.delay.getMaxValue()) / 2.0 * (d3 / 30.0));
            return this.clickTimer.reached(l);
         } else {
            return true;
         }
      }
   }

   private double[] getSlotCenterPosition(CraftingTableScreen guiCrafting, InventorySlot slot) {
      return new double[]{slot.x + 2 + guiCrafting.x, slot.y + 2 + guiCrafting.y};
   }

   private void scheduleNextClickDelay() {
      this.clickTimer.reset();
      this.nextClickDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
   }
}
