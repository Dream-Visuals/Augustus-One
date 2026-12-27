package net.augustus.utils.player;

import net.augustus.settings.StringListSetting;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.gui.screen.game.inventory.ChestScreen;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.render.Window;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.text.TranslatableText;
import net.minecraft.text.Text.Serializer;

public class ContainerUtil implements MC {
   public static boolean isValidChest(ChestScreen guiChest, String str, boolean flag, StringListSetting stringListSetting) {
      if (str.equals("Always")) {
         return true;
      }

      String name = guiChest.inventory.getName();
      boolean flag2 = false;
      if (guiChest.inventory instanceof SimpleInventory) {
         SimpleInventory lowerChestInventory = (SimpleInventory)guiChest.inventory;

         try {
            String asString = Serializer.componentToJsonObject(lowerChestInventory.getDisplayNameComponent()).get("translate").getAsString();
            flag2 = asString.equals("container.enderchest") && !flag || asString.equals("container.chestDouble") || asString.equals("container.chest");
         } catch (Exception var8) {
         }
      }

      return name.equals(new TranslatableText("container.enderchest").getString()) && !flag
         || name.equals(new TranslatableText("container.chestDouble").getString())
         || name.equals(new TranslatableText("container.chest").getString())
         || flag2
         || str.equals("CustomChest") && stringListSetting.contains(name);
   }

   public static void shiftClickSlot(InventoryMenu container, String str, InventorySlot slot, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.networkId;
      int slotNumber = slot.index;
      switch (str) {
         case "Basic":
            mc.interactionManager.clickSlot(windowId, slotNumber, 0, 1, mc.player);
         case "Other":
         case "Exploit":
      }
   }

   public static void dropSlot(InventoryMenu container, String str, InventorySlot slot) {
      dropSlot(container, str, slot, (Runnable)null);
   }

   public static boolean isChestOpen() {
      return mc.screen instanceof ChestScreen;
   }

   public static double getSlotCenterY(InventoryMenu container, InventorySlot slot) {
      int n = (new Window(mc).getHeight() - InventoryUtil.getContainerGuiHeight(container)) / 2;
      return slot.y + 8 + n;
   }

   public static void dropSlot(InventoryMenu container, String str, InventorySlot slot, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.networkId;
      int slotNumber = slot.index;
      switch (str) {
         case "Basic":
            mc.interactionManager.clickSlot(windowId, slotNumber, 1, 4, mc.player);
         case "Other":
         case "Exploit":
      }
   }

   public static void swapHotbarSlot(InventoryMenu container, String str, InventorySlot slot, int n) {
      swapHotbarSlot(container, str, slot, n, (Runnable)null);
   }

   public static boolean isInventoryOpen() {
      return mc.screen instanceof SurvivalInventoryScreen;
   }

   private static void prepareSlotClick(InventoryMenu container, InventorySlot slot, Runnable runnable) {
      if (runnable != null) {
         runnable.run();
      }

      Window sr = new Window(mc);
      int n = (sr.getWidth() - 176) / 2;
      int n2 = (sr.getHeight() - InventoryUtil.getContainerGuiHeight(container)) / 2;
      InventoryUtil.setLastCursorPos(slot.x + 2 + n, slot.y + 2 + n2);
      InventoryUtil.setLastClickedSlot(slot.index);
   }

   public static void shiftClickSlot(InventoryMenu container, String str, InventorySlot slot) {
      shiftClickSlot(container, str, slot, (Runnable)null);
   }

   public static double getSlotCenterX(InventorySlot slot) {
      int n = (new Window(mc).getWidth() - 176) / 2;
      return slot.x + 8 + n;
   }

   public static boolean isSilentChestOpen() {
      return mc.previousScreen instanceof ChestScreen;
   }

   public static void pickupClickSlot(InventoryMenu container, InventorySlot slot, int n) {
      pickupClickSlot(container, slot, n, (Runnable)null);
   }

   public static void swapHotbarSlot(InventoryMenu container, String str, InventorySlot slot, int n, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.networkId;
      int slotNumber = slot.index;
      switch (str) {
         case "Basic":
         case "Other":
            mc.interactionManager.clickSlot(windowId, slotNumber, n, 2, mc.player);
         case "Exploit":
      }
   }

   public static boolean isSilentInventoryOpen() {
      return mc.previousScreen instanceof SurvivalInventoryScreen;
   }

   public static void pickupClickSlot(InventoryMenu container, InventorySlot slot, int n, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.networkId;
      int slotNumber = slot.index;
      mc.interactionManager.clickSlot(windowId, slotNumber, n, 0, mc.player);
   }
}
