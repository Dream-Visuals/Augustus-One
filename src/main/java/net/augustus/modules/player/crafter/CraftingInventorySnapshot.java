package net.augustus.modules.player.crafter;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public class CraftingInventorySnapshot {
   private final Map<C_98888256, Integer> slotCountByItem = new HashMap();
   private final Map<C_98888256, Integer> totalCountByItem = new HashMap();
   private int emptySlotCount;

   private CraftingInventorySnapshot() {
   }

   public int getTotalCount(C_98888256 item) {
      return this.totalCountByItem.getOrDefault(item, 0);
   }

   public int getSlotCount(C_98888256 item) {
      return this.slotCountByItem.getOrDefault(item, 0);
   }

   public int getEmptySlotCount() {
      return this.emptySlotCount;
   }

   public Map copyTotalCounts() {
      return new HashMap(this.totalCountByItem);
   }

   public Map copySlotCounts() {
      return new HashMap(this.slotCountByItem);
   }

   public static CraftingInventorySnapshot capture(C_28000924 guiCrafting) {
      CraftingInventorySnapshot snapshot = new CraftingInventorySnapshot();

      for (int i = 10; i < guiCrafting.f_76651046.f_84566804.size(); i++) {
         C_88708284 stack = ((C_12356698)guiCrafting.f_76651046.f_84566804.get(i)).m_96527510();
         if (stack == null) {
            snapshot.emptySlotCount++;
         } else {
            C_98888256 item = stack.m_23235460();
            snapshot.slotCountByItem.merge(item, 1, (obj, obj2) -> Integer.sum(obj, obj2));
            snapshot.totalCountByItem.merge(item, stack.f_60602012, (obj3, obj4) -> Integer.sum(obj3, obj4));
         }
      }

      return snapshot;
   }
}
