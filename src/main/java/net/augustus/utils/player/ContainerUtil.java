package net.augustus.utils.player;

import fr.augustusfabric.added.Text_SerializerStatics;
import net.augustus.settings.StringListSetting;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_22967193;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_80147496;
import net.minecraft.unmapped.C_85589673;

public class ContainerUtil implements MC {
   public static boolean isValidChest(C_80147496 guiChest, String str, boolean flag, StringListSetting stringListSetting) {
      if (str.equals("Always")) {
         return true;
      } else {
         String name = guiChest.f_31745499.m_98997855();
         boolean flag2 = false;
         if (guiChest.f_31745499 instanceof C_22967193) {
            C_22967193 lowerChestInventory = (C_22967193)guiChest.f_31745499;

            try {
               String asString = Text_SerializerStatics.componentToJsonObject(lowerChestInventory.getDisplayNameComponent()).get("translate").getAsString();
               flag2 = asString.equals("container.enderchest") && !flag || asString.equals("container.chestDouble") || asString.equals("container.chest");
            } catch (Exception e) {
            }
         }

         return name.equals(new C_52592795("container.enderchest").m_30058393()) && !flag
            || name.equals(new C_52592795("container.chestDouble").m_30058393())
            || name.equals(new C_52592795("container.chest").m_30058393())
            || flag2
            || str.equals("CustomChest") && stringListSetting.contains(name);
      }
   }

   public static void shiftClickSlot(C_46053237 container, String str, C_12356698 slot, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.f_66294390;
      int slotNumber = slot.f_00184299;
      switch (str) {
         case "Basic":
            mc.f_17639899.m_01117962(windowId, slotNumber, 0, 1, mc.f_28396371);
         case "Other":
         case "Exploit":
      }
   }

   public static void dropSlot(C_46053237 container, String str, C_12356698 slot) {
      dropSlot(container, str, slot, (Runnable)null);
   }

   public static boolean isChestOpen() {
      return mc.f_70816363 instanceof C_80147496;
   }

   public static double getSlotCenterY(C_46053237 container, C_12356698 slot) {
      int n = (new C_43718703(mc).m_16103615() - InventoryUtil.getContainerGuiHeight(container)) / 2;
      return slot.f_40293340 + 8 + n;
   }

   public static void dropSlot(C_46053237 container, String str, C_12356698 slot, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.f_66294390;
      int slotNumber = slot.f_00184299;
      switch (str) {
         case "Basic":
            mc.f_17639899.m_01117962(windowId, slotNumber, 1, 4, mc.f_28396371);
         case "Other":
         case "Exploit":
      }
   }

   public static void swapHotbarSlot(C_46053237 container, String str, C_12356698 slot, int n) {
      swapHotbarSlot(container, str, slot, n, (Runnable)null);
   }

   public static boolean isInventoryOpen() {
      return mc.f_70816363 instanceof C_85589673;
   }

   private static void prepareSlotClick(C_46053237 container, C_12356698 slot, Runnable runnable) {
      if (runnable != null) {
         runnable.run();
      }

      C_43718703 sr = new C_43718703(mc);
      int n = (sr.m_39119333() - 176) / 2;
      int n2 = (sr.m_16103615() - InventoryUtil.getContainerGuiHeight(container)) / 2;
      InventoryUtil.setLastCursorPos(slot.f_95205544 + 2 + n, slot.f_40293340 + 2 + n2);
      InventoryUtil.setLastClickedSlot(slot.f_00184299);
   }

   public static void shiftClickSlot(C_46053237 container, String str, C_12356698 slot) {
      shiftClickSlot(container, str, slot, (Runnable)null);
   }

   public static double getSlotCenterX(C_12356698 slot) {
      int n = (new C_43718703(mc).m_39119333() - 176) / 2;
      return slot.f_95205544 + 8 + n;
   }

   public static boolean isSilentChestOpen() {
      return mc.previousScreen instanceof C_80147496;
   }

   public static void pickupClickSlot(C_46053237 container, C_12356698 slot, int n) {
      pickupClickSlot(container, slot, n, (Runnable)null);
   }

   public static void swapHotbarSlot(C_46053237 container, String str, C_12356698 slot, int n, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.f_66294390;
      int slotNumber = slot.f_00184299;
      switch (str) {
         case "Basic":
         case "Other":
            mc.f_17639899.m_01117962(windowId, slotNumber, n, 2, mc.f_28396371);
         case "Exploit":
      }
   }

   public static boolean isSilentInventoryOpen() {
      return mc.previousScreen instanceof C_85589673;
   }

   public static void pickupClickSlot(C_46053237 container, C_12356698 slot, int n, Runnable runnable) {
      prepareSlotClick(container, slot, runnable);
      int windowId = container.f_66294390;
      int slotNumber = slot.f_00184299;
      mc.f_17639899.m_01117962(windowId, slotNumber, n, 0, mc.f_28396371);
   }
}
