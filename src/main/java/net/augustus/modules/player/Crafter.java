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
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;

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
         obj -> ((C_88708284)obj).m_23235460() instanceof C_97645581 && ((C_97645581)((C_88708284)obj).m_23235460()).f_17168120 == 0,
         obj2 -> CraftingItemScorer.scoreArmor((C_88708284)obj2),
         new C_98888256[]{C_97448347.f_79843933, C_97448347.f_03425956, C_97448347.f_21812242}
      );
      CraftingUpgradeCategory craftingUpgradeCategory2 = new CraftingUpgradeCategory(
         obj3 -> ((C_88708284)obj3).m_23235460() instanceof C_97645581 && ((C_97645581)((C_88708284)obj3).m_23235460()).f_17168120 == 1,
         obj4 -> CraftingItemScorer.scoreArmor((C_88708284)obj4),
         new C_98888256[]{C_97448347.f_28179182, C_97448347.f_58688586, C_97448347.f_94137654}
      );
      CraftingUpgradeCategory craftingUpgradeCategory3 = new CraftingUpgradeCategory(
         obj5 -> ((C_88708284)obj5).m_23235460() instanceof C_97645581 && ((C_97645581)((C_88708284)obj5).m_23235460()).f_17168120 == 2,
         obj6 -> CraftingItemScorer.scoreArmor((C_88708284)obj6),
         new C_98888256[]{C_97448347.f_96083412, C_97448347.f_38604565, C_97448347.f_03865408}
      );
      CraftingUpgradeCategory craftingUpgradeCategory4 = new CraftingUpgradeCategory(
         obj7 -> ((C_88708284)obj7).m_23235460() instanceof C_97645581 && ((C_97645581)((C_88708284)obj7).m_23235460()).f_17168120 == 3,
         obj8 -> CraftingItemScorer.scoreArmor((C_88708284)obj8),
         new C_98888256[]{C_97448347.f_26066323, C_97448347.f_01813703, C_97448347.f_66461850}
      );
      CraftingUpgradeCategory craftingUpgradeCategory5 = new CraftingUpgradeCategory(
         obj9 -> ((C_88708284)obj9).m_23235460() instanceof C_64104387,
         obj10 -> CraftingItemScorer.scoreSword((C_88708284)obj10),
         new C_98888256[]{C_97448347.f_77207181, C_97448347.f_14704983, C_97448347.f_43951133, C_97448347.f_83523079, C_97448347.f_47519497}
      );
      return Arrays.asList(
         craftingUpgradeCategory5,
         craftingUpgradeCategory,
         craftingUpgradeCategory2,
         craftingUpgradeCategory3,
         craftingUpgradeCategory4,
         new CraftingUpgradeCategory(obj11 -> ((C_88708284)obj11).m_23235460() instanceof C_90405103, obj12 -> 1.0, new C_98888256[]{C_97448347.f_52156681})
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
      if (!(mc.f_70816363 instanceof C_28000924)) {
         this.resetCraftingState();
      } else if (!this.completed) {
         C_28000924 currentScreen = (C_28000924)mc.f_70816363;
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

   private void planNextUpgrade(C_28000924 guiCrafting) {
      if (this.hasHeldCursorStack()) {
         int n = this.findInventorySlot(guiCrafting, (C_98888256)null, 0);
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

            for (C_98888256 item : craftingUpgradeCategory.getCandidateItems()) {
               double d2 = craftingUpgradeCategory.score(new C_88708284(item, 1, 0));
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

      for (int i = 0; i < mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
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
   public boolean pickupFromSlot(C_28000924 guiCrafting, int n) {
      return n < 0 ? false : this.performPickupClick(guiCrafting, n);
   }

   @Override
   public boolean placeOneInSlot(C_28000924 guiCrafting, int n) {
      return this.performPlaceClick(guiCrafting, n);
   }

   @Override
   public boolean takeResultSlot(C_28000924 guiCrafting, int n) {
      return this.performShiftClick(guiCrafting, n);
   }

   @Override
   public int findInventorySlot(C_28000924 guiCrafting, C_98888256 item, int n) {
      for (int i = 10; i < guiCrafting.f_76651046.f_84566804.size(); i++) {
         C_88708284 stack = ((C_12356698)guiCrafting.f_76651046.f_84566804.get(i)).m_96527510();
         if (item == null) {
            if (stack == null) {
               return i;
            }
         } else if (stack != null && stack.m_23235460().equals(item) && stack.f_60602012 >= n) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public boolean hasHeldCursorStack() {
      return mc.f_28396371.f_29439708.m_54140007() != null;
   }

   private boolean performPickupClick(C_28000924 guiCrafting, int n) {
      C_12356698 slot = (C_12356698)guiCrafting.f_76651046.f_84566804.get(n);
      if (!this.isSmartDelayElapsed(guiCrafting, slot)) {
         return false;
      } else {
         guiCrafting.centerPos = this.getSlotCenterPosition(guiCrafting, slot);
         String str = this.clickMode.getSelectedValue();
         switch (str) {
            case "Basic":
               mc.f_17639899.m_01117962(guiCrafting.f_76651046.f_66294390, n, 0, 0, mc.f_28396371);
            case "Other":
            case "Exploit":
            default:
               this.scheduleNextClickDelay();
               return true;
         }
      }
   }

   private boolean performPlaceClick(C_28000924 guiCrafting, int n) {
      if (!this.hasHeldCursorStack()) {
         return false;
      } else {
         int stackSize = mc.f_28396371.f_29439708.m_54140007().f_60602012;
         C_12356698 slot = (C_12356698)guiCrafting.f_76651046.f_84566804.get(n);
         if (!this.isSmartDelayElapsed(guiCrafting, slot)) {
            return false;
         } else {
            guiCrafting.centerPos = this.getSlotCenterPosition(guiCrafting, slot);
            String str = this.clickMode.getSelectedValue();
            switch (str) {
               case "Basic":
                  mc.f_17639899.m_01117962(guiCrafting.f_76651046.f_66294390, n, stackSize == 1 ? 0 : 1, 0, mc.f_28396371);
               case "Other":
               case "Exploit":
               default:
                  this.scheduleNextClickDelay();
                  return true;
            }
         }
      }
   }

   private boolean performShiftClick(C_28000924 guiCrafting, int n) {
      C_12356698 slot = guiCrafting.f_76651046.m_89372629(n);
      if (!this.isSmartDelayElapsed(guiCrafting, slot)) {
         return false;
      } else {
         guiCrafting.centerPos = this.getSlotCenterPosition(guiCrafting, slot);
         String str = this.clickMode.getSelectedValue();
         switch (str) {
            case "Basic":
            case "Other":
               mc.f_17639899.m_01117962(guiCrafting.f_76651046.f_66294390, n, 0, 1, mc.f_28396371);
            case "Exploit":
            default:
               this.scheduleNextClickDelay();
               return true;
         }
      }
   }

   private boolean isSmartDelayElapsed(C_28000924 guiCrafting, C_12356698 slot) {
      if (!this.smartDelay.getValue()) {
         return true;
      } else {
         double d = Math.abs(slot.f_95205544 + 2 + guiCrafting.f_86721753 - guiCrafting.centerPos[0]);
         double d2 = Math.abs(slot.f_40293340 + 2 + guiCrafting.f_86953664 - guiCrafting.centerPos[1]);
         double d3 = Math.sqrt(d * d + d2 * d2);
         if (d3 > 36.0) {
            long l = (long)((this.delay.getMinValue() + this.delay.getMaxValue()) / 2.0 * (d3 / 30.0));
            return this.clickTimer.reached(l);
         } else {
            return true;
         }
      }
   }

   private double[] getSlotCenterPosition(C_28000924 guiCrafting, C_12356698 slot) {
      return new double[]{slot.f_95205544 + 2 + guiCrafting.f_86721753, slot.f_40293340 + 2 + guiCrafting.f_86953664};
   }

   private void scheduleNextClickDelay() {
      this.clickTimer.reset();
      this.nextClickDelayMs = DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue());
   }
}
