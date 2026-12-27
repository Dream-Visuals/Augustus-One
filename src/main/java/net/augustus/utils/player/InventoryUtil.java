package net.augustus.utils.player;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.settings.options.InvManagerActionOption;
import net.augustus.utils.TuplePair;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.inventory.InventorySlotPoint;
import net.augustus.utils.inventory.NearestSlotPathSorter;
import net.augustus.utils.math.Vec2d;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_13378080;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_17309128;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_50456764;
import net.minecraft.unmapped.C_50960081;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_54839583;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_71678438;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_75579916;
import net.minecraft.unmapped.C_75759956;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_83334639;
import net.minecraft.unmapped.C_85721786;
import net.minecraft.unmapped.C_87686542;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_97645581.C_40495590;
import net.minecraft.unmapped.C_98888256.C_74597326;

public class InventoryUtil implements MC {
   private static int lastClickedSlot = 0;
   private static final int[] TRASH_ITEM_IDS = new int[]{
      139,
      28,
      27,
      295,
      192,
      171,
      120,
      84,
      32,
      31,
      160,
      425,
      175,
      390,
      12,
      38,
      37,
      50,
      6,
      23,
      158,
      183,
      184,
      373,
      185,
      186,
      187,
      188,
      189,
      190,
      191,
      290,
      291,
      292,
      193,
      194,
      39,
      40,
      288,
      289,
      53,
      67,
      70,
      72,
      77,
      85,
      81,
      96,
      101,
      102,
      106,
      107,
      108,
      109,
      111,
      113,
      114,
      128,
      131,
      134,
      135,
      136,
      143,
      147,
      148,
      151,
      154,
      156,
      157,
      163,
      164,
      167,
      180,
      318,
      321,
      337,
      338,
      323,
      348,
      352,
      353,
      354,
      356,
      361,
      259,
      362,
      367,
      370,
      371,
      372,
      373,
      334
   };
   private static final ArrayList CACHED_SLOTS = new ArrayList();
   private static final String[] TRASH_ITEM_NAMES = new String[]{
      "tallgrass",
      "deadbush",
      "red_flower",
      "wooden_slab",
      "cobblestone_wall",
      "anvil",
      "stone_slab",
      "snow_layer",
      "stained_glass_pane",
      "carpet",
      "double_plant",
      "stone_slab2",
      "sapling"
   };
   private static Vec2d lastCursorPos = new Vec2d(0.0, 0.0);

   private static float getArmorExtraScore(Int2IntOpenHashMap int2IntOpenHashMap, C_88708284 stack, boolean flag, boolean flag2) {
      if (stack == null) {
         return 0.0F;
      } else {
         float f = 0.0F;
         if (flag2) {
            int cachedEnchantmentLevel = getCachedEnchantmentLevel(C_24720596.f_88357557.f_24269289, stack, int2IntOpenHashMap);
            f += (6 + cachedEnchantmentLevel * cachedEnchantmentLevel) / 3.0F;
         }

         f += getCachedEnchantmentLevel(C_24720596.f_40568055.f_24269289, stack, int2IntOpenHashMap) / 50.0F;
         f += getCachedEnchantmentLevel(C_24720596.f_88792096.f_24269289, stack, int2IntOpenHashMap) / 50.0F;
         f += getCachedEnchantmentLevel(C_24720596.f_67989039.f_24269289, stack, int2IntOpenHashMap) / 50.0F;
         f += getCachedEnchantmentLevel(C_24720596.f_37266794.f_24269289, stack, int2IntOpenHashMap) / 69.0F;
         f += getCachedEnchantmentLevel(C_24720596.f_56779549.f_24269289, stack, int2IntOpenHashMap) / 50.0F;
         f += getCachedEnchantmentLevel(C_24720596.f_71526056.f_24269289, stack, int2IntOpenHashMap) / 50.0F;
         if (!flag) {
            f += (stack.m_74550539() - stack.m_30227787()) / 10000.0F;
         }

         return f;
      }
   }

   public static ArrayList getSortedShovels(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_75759956) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   private static float getTotalArmorDefense(C_88708284 stack, C_88708284 stack2, C_88708284 stack3, C_88708284 stack4) {
      float f = 0.0F;
      if (stack != null && stack.m_23235460() instanceof C_97645581) {
         float damageReduceAmount = ((C_97645581)stack.m_23235460()).f_40879031;
         f += damageReduceAmount;
      }

      if (stack2 != null && stack2.m_23235460() instanceof C_97645581) {
         float damageReduceAmount2 = ((C_97645581)stack2.m_23235460()).f_40879031;
         f += damageReduceAmount2;
      }

      if (stack3 != null && stack3.m_23235460() instanceof C_97645581) {
         float damageReduceAmount3 = ((C_97645581)stack3.m_23235460()).f_40879031;
         f += damageReduceAmount3;
      }

      if (stack4 != null && stack4.m_23235460() instanceof C_97645581) {
         float damageReduceAmount4 = ((C_97645581)stack4.m_23235460()).f_40879031;
         f += damageReduceAmount4;
      }

      return f;
   }

   private static float applyArmorDamageReduction(float f, ArrayList list) {
      return f * (25.0F - getTotalArmorDefense(list)) / 25.0F;
   }

   public static ArrayList getSortedBlocks(C_46053237 container, int n, int n2) {
      ArrayList list = new ArrayList();

      for (int i = n; i < n2; i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_71827890 && BlockUtil.isValidScaffoldBlock(stack, true)) {
            list.add(new TuplePair(getItemScore(stack), i));
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.m_89372629((Integer)((TuplePair)obj).getSecond()).m_96527510().f_60602012));
      Collections.reverse(list);
      return list;
   }

   public static ArrayList getSortedShears(C_46053237 container, int n) {
      return getSortedShears(container, n, (ArrayList)null);
   }

   public static boolean isNotSoupCraftIngredient(C_98888256 item) {
      return Augustus.getInstance().getModuleManager() == null
         || !ClientManagers.moduleManager.autoSoup.isToggled()
            && !ClientManagers.moduleManager.refill.isToggled()
            && !InvManagerActionOption.CRAFT.isSelected()
         || !item.equals(C_98888256.m_06629599(281)) && !item.equals(C_98888256.m_06629599(39)) && !item.equals(C_98888256.m_06629599(40));
   }

   public static ArrayList getSortedWeapons(C_46053237 container, int n) {
      return getSortedWeapons(container, n, (ArrayList)null);
   }

   public static ArrayList getSortedFishingRods(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            double itemScore = getItemScore(stack);
            if (item instanceof C_90405103) {
               list2.add(new TuplePair(itemScore, i));
            }
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static int getLastClickedSlot() {
      return lastClickedSlot;
   }

   public static List sortSlotsByNearest(C_46053237 container, List<Integer> list, int n) {
      if (list.isEmpty()) {
         return list;
      } else {
         C_43718703 sr = new C_43718703(mc);
         int n2 = (sr.m_39119333() - 176) / 2;
         int n3 = (sr.m_16103615() - n) / 2;
         ArrayList<InventorySlotPoint> list2 = new ArrayList();
         HashMap map = new HashMap();

         for (int n4 : list) {
            C_12356698 slot = (C_12356698)container.f_84566804.get(n4);
            InventorySlotPoint inventorySlotPoint = new InventorySlotPoint(slot.f_95205544 + 2 + n2, slot.f_40293340 + 2 + n3);
            map.put(inventorySlotPoint, n4);
            list2.add(inventorySlotPoint);
         }

         if (list2.size() > 1) {
            InventorySlotPoint inventorySlotPoint2 = new InventorySlotPoint(lastCursorPos.x, lastCursorPos.y);
            InventorySlotPoint inventorySlotPoint3 = null;
            double maxvalue = Double.MAX_VALUE;

            for (InventorySlotPoint inventorySlotPoint4 : list2) {
               double distance = inventorySlotPoint4.distanceTo(inventorySlotPoint2);
               if (distance < maxvalue) {
                  inventorySlotPoint3 = inventorySlotPoint4;
                  maxvalue = distance;
               }
            }

            int n5 = list2.indexOf(inventorySlotPoint3);
            ArrayList list3 = new ArrayList(list2.subList(0, n5));
            ArrayList list4 = new ArrayList(list2.subList(n5, list2.size()));
            list2.clear();
            list2.addAll(list4);
            list2.addAll(list3);
         }

         ArrayList<InventorySlotPoint> list5 = NearestSlotPathSorter.sortByNearestNeighbor(list2);
         ArrayList list6 = new ArrayList();

         for (InventorySlotPoint inventorySlotPoint5 : list5) {
            list6.add(map.get(inventorySlotPoint5));
         }

         return list6;
      }
   }

   public static int getCachedEnchantmentLevel(int n, C_88708284 stack, Int2IntOpenHashMap int2IntOpenHashMap) {
      return int2IntOpenHashMap.computeIfAbsent(n, n2 -> {
         if (stack != null) {
            C_79370641 enchantmentTagList = stack.m_89329324();
            if (enchantmentTagList != null) {
               for (int i = 0; i < enchantmentTagList.m_89439680(); i++) {
                  if (enchantmentTagList.m_41419071(i).m_03599456("id") == n) {
                     short s2 = enchantmentTagList.m_41419071(i).m_03599456("lvl");
                     int2IntOpenHashMap.put(n, s2);
                     return s2;
                  }
               }
            }
         }

         return 0;
      });
   }

   private static ArrayList sortItemTuplesWithPreferredHotbar(ArrayList list, ArrayList list2) {
      if (list.isEmpty()) {
         return list;
      } else {
         list.sort(Comparator.comparingDouble(obj -> ((Number)((TuplePair)obj).getFirst()).doubleValue()));
         Collections.reverse(list);
         if (list2 != null && !list.isEmpty() && list.size() >= 2) {
            double first = (Double)((TuplePair)list.get(0)).getFirst();

            for (int i = 0; i < list.size(); i++) {
               TuplePair tuplePair = (TuplePair)list.get(i);
               if ((Double)tuplePair.getFirst() == first && list2.contains((Integer)tuplePair.getSecond() - 36)) {
                  list.set(i, new TuplePair((Double)tuplePair.getFirst() + 1.0, tuplePair.getSecond()));
               }
            }

            list.sort(Comparator.comparingDouble(obj2 -> ((Number)((TuplePair)obj2).getFirst()).doubleValue()));
            Collections.reverse(list);
            return list;
         } else {
            return list;
         }
      }
   }

   private static float applyArmorSetDamageReduction(float f, C_88708284 stack, C_88708284 stack2, C_88708284 stack3, C_88708284 stack4) {
      return f * (25.0F - getTotalArmorDefense(stack, stack2, stack3, stack4)) / 25.0F;
   }

   public static ArrayList getSortedShovels(C_46053237 container, int n) {
      return getSortedShovels(container, n, (ArrayList)null);
   }

   public static ArrayList findBestArmorSet(C_46053237 container, int n, int n2, boolean flag, boolean flag2) {
      return findBestArmorSet((Set)null, container, n, n2, flag, flag2);
   }

   public static ArrayList getSortedFood(C_46053237 container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            if (item instanceof C_16776552 && item != C_98888256.m_57542431("golden_apple") && !item.equals(C_97448347.f_92001576)) {
               double itemScore = getItemScore(stack);
               list.add(new TuplePair(itemScore, i));
            }
         }
      }

      list.sort(Comparator.comparingDouble(obj -> ((Number)((TuplePair)obj).getFirst()).doubleValue()));
      Collections.reverse(list);
      return list;
   }

   public static List<Integer> sortSlotsByMode(C_46053237 container, List list, String str) {
      return sortSlotsByMode(container, list, str, 166);
   }

   public static ArrayList findBestArmorSet(Set set, C_46053237 container, int n, int n2, boolean flag, boolean flag2) {
      ArrayList<ArrayList> list = new ArrayList();
      list.add(new ArrayList());
      list.add(new ArrayList());
      list.add(new ArrayList());
      list.add(new ArrayList());

      for (int i = n; i < n2; i++) {
         if (set == null || !set.contains(i)) {
            C_88708284 stack = container.m_89372629(i).m_96527510();
            if (stack != null) {
               C_98888256 item = stack.m_23235460();
               if (item instanceof C_97645581) {
                  ((ArrayList)list.get(((C_97645581)item).f_17168120)).add(stack);
               }
            }
         }
      }

      if (flag2) {
         for (int j = 5; j < Math.min(n, 9); j++) {
            if (set == null || !set.contains(j)) {
               C_88708284 stack2 = container.m_89372629(j).m_96527510();
               if (stack2 != null) {
                  C_98888256 item2 = stack2.m_23235460();
                  if (item2 instanceof C_97645581) {
                     ((ArrayList)list.get(((C_97645581)item2).f_17168120)).add(stack2);
                  }
               }
            }
         }
      }

      for (ArrayList list2 : list) {
         if (list2.isEmpty()) {
            list2.add(null);
         }
      }

      float maxvalue = Float.MAX_VALUE;
      ArrayList<ArrayList> list3 = new ArrayList();
      HashMap<Object, Int2IntOpenHashMap> map = new HashMap();

      for (C_88708284 stack3 : (ArrayList<C_88708284>)list.get(0)) {
         int protectionModifier = getProtectionModifier(map, stack3);

         for (C_88708284 stack4 : (ArrayList<C_88708284>)list.get(1)) {
            int n3 = protectionModifier + (protectionModifier > 20 ? 0 : getProtectionModifier(map, stack4));

            for (C_88708284 stack5 : (ArrayList<C_88708284>)list.get(2)) {
               int n4 = n3 + (n3 > 20 ? 0 : getProtectionModifier(map, stack5));

               for (C_88708284 stack6 : (ArrayList<C_88708284>)list.get(3)) {
                  int n5 = n4 + (n4 > 20 ? 0 : getProtectionModifier(map, stack6));
                  float f = applyArmorSetDamageReduction(100.0F, stack3, stack4, stack5, stack6);
                  f = applyProtectionCapReduction(f, n5);
                  if (f < maxvalue) {
                     maxvalue = f;
                     list3.clear();
                     ArrayList list4 = new ArrayList();
                     list4.add(stack3);
                     list4.add(stack4);
                     list4.add(stack5);
                     list4.add(stack6);
                     list3.add(list4);
                  } else if (f == maxvalue) {
                     ArrayList list5 = new ArrayList();
                     list5.add(stack3);
                     list5.add(stack4);
                     list5.add(stack5);
                     list5.add(stack6);
                     list3.add(list5);
                  }
               }
            }
         }
      }

      if (list3.isEmpty()) {
         return new ArrayList();
      } else {
         ArrayList<C_88708284> list6 = Lists.newArrayList(
            new C_88708284[]{
               mc.f_28396371.f_67740326.m_89372629(5).m_96527510(),
               mc.f_28396371.f_67740326.m_89372629(6).m_96527510(),
               mc.f_28396371.f_67740326.m_89372629(7).m_96527510(),
               mc.f_28396371.f_67740326.m_89372629(8).m_96527510()
            }
         );
         ArrayList<C_88708284> list7 = (ArrayList)list3.get(0);
         float f2 = -2000000.0F;
         if (list3.size() > 1) {
            for (ArrayList<C_88708284> list8 : list3) {
               float f3 = 0.0F;

               for (C_88708284 stack7 : list8) {
                  boolean flag3 = false;
                  if (flag
                     && stack7 != null
                     && stack7.m_23235460() instanceof C_97645581
                     && (C_88708284)list6.get(((C_97645581)stack7.m_23235460()).f_17168120) != null) {
                     flag3 = true;
                  }

                  Int2IntOpenHashMap int2IntOpenHashMap = map.computeIfAbsent(stack7, obj -> new Int2IntOpenHashMap());
                  f3 += getArmorExtraScore(int2IntOpenHashMap, stack7, flag3, false);
               }

               if (f3 > f2) {
                  f2 = f3;
                  list7 = list8;
               }
            }
         }

         ArrayList list9 = new ArrayList();

         for (C_88708284 stack9 : list6) {
            if (stack9 != null && stack9.m_23235460() instanceof C_97645581) {
               Int2IntOpenHashMap int2IntOpenHashMap2 = map.computeIfAbsent(stack9, obj2 -> new Int2IntOpenHashMap());

               for (C_88708284 stack10 : list7) {
                  if (stack10 != null && stack10.m_23235460() instanceof C_97645581) {
                     C_97645581 item4 = (C_97645581)stack10.m_23235460();
                     C_97645581 item5 = (C_97645581)stack9.m_23235460();
                     if (item4.f_17168120 == item5.f_17168120
                        && (
                           item4.m_71370362().m_24322822().equals(item5.m_71370362().m_24322822())
                              || item4.f_17168120 == 0
                                 && (item4.m_71370362().equals(C_40495590.f_55142482) || item4.m_71370362().equals(C_40495590.f_82512133))
                                 && (item5.m_71370362().equals(C_40495590.f_55142482) || item5.m_71370362().equals(C_40495590.f_82512133))
                        )) {
                        Int2IntOpenHashMap int2IntOpenHashMap3 = map.computeIfAbsent(stack10, obj3 -> new Int2IntOpenHashMap());
                        if (getArmorExtraScore(int2IntOpenHashMap2, stack9, flag, true) == getArmorExtraScore(int2IntOpenHashMap3, stack10, flag, true)) {
                           list9.add(stack10);
                        }
                     }
                  }
               }

               list7.removeAll(list9);
               list9.clear();
            }
         }

         ArrayList list10 = new ArrayList();

         for (int k = n; k < n2; k++) {
            C_88708284 stack11 = container.m_89372629(k).m_96527510();
            if (stack11 != null && stack11.m_23235460() instanceof C_97645581 && list7.contains(stack11)) {
               list10.add(k);
            }
         }

         return list10;
      }
   }

   public static ArrayList getSortedMushroomStews(C_46053237 container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460().equals(C_97448347.f_92001576)) {
            list.add(new TuplePair(getItemScore(stack), i));
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.m_89372629((Integer)((TuplePair)obj).getSecond()).m_96527510().f_60602012));
      Collections.reverse(list);
      return list;
   }

   private static List getSortedBuckets(C_46053237 container, int n, C_98888256 item) {
      ArrayList list = new ArrayList();
      List<Integer> list2 = ContainerSlotQuery.of(container).fromSlot(n).filterItemExact(item).toSlotIndexList();
      if (list2.isEmpty()) {
         list2 = ContainerSlotQuery.of(container).fromSlot(n).filterItemExact(C_97448347.f_11951439).toSlotIndexList();
      }

      for (int n2 : list2) {
         C_88708284 stack = container.m_89372629(n2).m_96527510();
         list.add(new TuplePair(getItemScore(stack), n2));
      }

      list.sort(Comparator.comparingDouble(obj -> container.m_89372629((Integer)((TuplePair)obj).getSecond()).m_96527510().f_60602012));
      Collections.reverse(list);
      return list;
   }

   public static ArrayList getSortedGoldenApples(C_46053237 container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            if (item instanceof C_16776552 && item == C_98888256.m_57542431("golden_apple")) {
               double itemScore = getItemScore(stack);
               list.add(new TuplePair(itemScore, i));
            }
         }
      }

      list.sort(Comparator.comparingDouble(obj -> ((Number)((TuplePair)obj).getFirst()).doubleValue()));
      Collections.reverse(list);
      return list;
   }

   public static Vec2d getLastCursorPos() {
      return lastCursorPos;
   }

   public static ArrayList getSortedAxes(C_46053237 container, int n) {
      return getSortedAxes(container, n, (ArrayList)null);
   }

   public static ArrayList findBestArmorSetFromList(List<C_88708284> list, boolean flag) {
      ArrayList<ArrayList> list2 = new ArrayList();
      list2.add(new ArrayList());
      list2.add(new ArrayList());
      list2.add(new ArrayList());
      list2.add(new ArrayList());

      for (C_88708284 stack : list) {
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            if (item instanceof C_97645581) {
               ((ArrayList)list2.get(((C_97645581)item).f_17168120)).add(stack);
            }
         }
      }

      for (ArrayList list3 : list2) {
         if (list3.isEmpty()) {
            list3.add(null);
         }
      }

      float maxvalue = Float.MAX_VALUE;
      ArrayList<ArrayList> list4 = new ArrayList();
      HashMap<Object, Int2IntOpenHashMap> map = new HashMap();

      for (C_88708284 stack2 : (ArrayList<C_88708284>)list2.get(0)) {
         int protectionModifier = getProtectionModifier(map, stack2);

         for (C_88708284 stack3 : (ArrayList<C_88708284>)list2.get(1)) {
            int n = protectionModifier + (protectionModifier > 20 ? 0 : getProtectionModifier(map, stack3));

            for (C_88708284 stack4 : (ArrayList<C_88708284>)list2.get(2)) {
               int n2 = n + (n > 20 ? 0 : getProtectionModifier(map, stack4));

               for (C_88708284 stack5 : (ArrayList<C_88708284>)list2.get(3)) {
                  int n3 = n2 + (n2 > 20 ? 0 : getProtectionModifier(map, stack5));
                  float f = applyArmorSetDamageReduction(100.0F, stack2, stack3, stack4, stack5);
                  f = applyProtectionCapReduction(f, n3);
                  if (f < maxvalue) {
                     maxvalue = f;
                     list4.clear();
                     ArrayList list5 = new ArrayList();
                     list5.add(stack2);
                     list5.add(stack3);
                     list5.add(stack4);
                     list5.add(stack5);
                     list4.add(list5);
                  } else if (f == maxvalue) {
                     ArrayList list6 = new ArrayList();
                     list6.add(stack2);
                     list6.add(stack3);
                     list6.add(stack4);
                     list6.add(stack5);
                     list4.add(list6);
                  }
               }
            }
         }
      }

      if (list4.isEmpty()) {
         return new ArrayList();
      } else {
         ArrayList<C_88708284> list7 = Lists.newArrayList(
            new C_88708284[]{
               mc.f_28396371.f_67740326.m_89372629(8).m_96527510(),
               mc.f_28396371.f_67740326.m_89372629(7).m_96527510(),
               mc.f_28396371.f_67740326.m_89372629(6).m_96527510(),
               mc.f_28396371.f_67740326.m_89372629(5).m_96527510()
            }
         );
         ArrayList<C_88708284> list8 = (ArrayList)list4.get(0);
         if (list4.size() > 1) {
            float f2 = -2000000.0F;

            for (ArrayList<C_88708284> list9 : list4) {
               float f3 = 0.0F;

               for (C_88708284 stack6 : list9) {
                  boolean flag2 = false;
                  if (flag
                     && stack6 != null
                     && stack6.m_23235460() instanceof C_97645581
                     && (C_88708284)list7.get(((C_97645581)stack6.m_23235460()).f_17168120) != null) {
                     flag2 = true;
                  }

                  Int2IntOpenHashMap int2IntOpenHashMap = map.computeIfAbsent(stack6, obj -> new Int2IntOpenHashMap());
                  f3 += getArmorExtraScore(int2IntOpenHashMap, stack6, flag2, false);
               }

               if (f3 > f2) {
                  f2 = f3;
                  list8 = list9;
               }
            }
         }

         ArrayList list10 = new ArrayList();

         for (C_88708284 stack8 : list7) {
            if (stack8 != null && stack8.m_23235460() instanceof C_97645581) {
               Int2IntOpenHashMap int2IntOpenHashMap2 = map.computeIfAbsent(stack8, obj2 -> new Int2IntOpenHashMap());

               for (C_88708284 stack9 : list8) {
                  if (stack9 != null && stack9.m_23235460() instanceof C_97645581) {
                     C_97645581 item3 = (C_97645581)stack9.m_23235460();
                     C_97645581 item4 = (C_97645581)stack8.m_23235460();
                     if (item3.f_17168120 == item4.f_17168120
                        && (
                           item3.m_71370362().m_24322822().equals(item4.m_71370362().m_24322822())
                              || item3.f_17168120 == 0
                                 && (item3.m_71370362().equals(C_40495590.f_55142482) || item3.m_71370362().equals(C_40495590.f_82512133))
                                 && (item4.m_71370362().equals(C_40495590.f_55142482) || item4.m_71370362().equals(C_40495590.f_82512133))
                        )) {
                        Int2IntOpenHashMap int2IntOpenHashMap3 = map.computeIfAbsent(stack9, obj3 -> new Int2IntOpenHashMap());
                        if (getArmorExtraScore(int2IntOpenHashMap2, stack8, flag, true) == getArmorExtraScore(int2IntOpenHashMap3, stack9, flag, true)) {
                           list10.add(stack9);
                        }
                     }
                  }
               }

               list8.removeAll(list10);
               list10.clear();
            }
         }

         return list8;
      }
   }

   public static ArrayList getSortedPickaxes(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_50456764) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static List getSortedLavaBuckets(C_46053237 container, int n) {
      return getSortedBuckets(container, n, C_97448347.f_22154089);
   }

   public static List getSortedWaterBuckets(C_46053237 container, int n) {
      return getSortedBuckets(container, n, C_97448347.f_13410684);
   }

   public static ArrayList getBestToolSlots(C_46053237 container, int n) {
      int n2 = -1;
      int n3 = -1;
      int n4 = -1;
      int n5 = -1;
      C_88708284 stack = null;
      C_88708284 stack2 = null;
      C_88708284 stack3 = null;
      C_88708284 stack4 = null;

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack5 = container.m_89372629(i).m_96527510();
         if (stack5 != null) {
            C_98888256 item = stack5.m_23235460();
            if (item instanceof C_50960081) {
               if (stack4 != null) {
                  if (getItemScore(stack5, true) > getItemScore(stack4, true)) {
                     stack4 = stack5;
                     n5 = i;
                  }
               } else {
                  stack4 = stack5;
                  n5 = i;
               }
            }

            if (item instanceof C_53672520) {
               if (item instanceof C_85721786) {
                  if (stack == null || getItemScore(stack5, true) > getItemScore(stack, true)) {
                     stack = stack5;
                     n2 = i;
                  }
               } else if (item instanceof C_50456764) {
                  if (stack2 == null || getItemScore(stack5, true) > getItemScore(stack2, true)) {
                     stack2 = stack5;
                     n3 = i;
                  }
               } else if (item instanceof C_75759956 && (stack3 == null || getItemScore(stack5, true) > getItemScore(stack3, true))) {
                  stack3 = stack5;
                  n4 = i;
               }
            }
         }
      }

      return new ArrayList<>(Arrays.asList(n2, n3, n4, n5));
   }

   public static int getContainerGuiHeight(C_46053237 container) {
      return 114 + (container.f_84566804.size() - 36) / 9 * 18;
   }

   public static void setLastClickedSlot(int n) {
      lastClickedSlot = n;
   }

   private static float applyProtectionDamageReduction(float f, ArrayList<C_88708284> list, HashMap<Object, Int2IntOpenHashMap> map) {
      int n = 0;
      C_47465897.f_26133761.f_84291259 = C_83334639.f_19037000;

      for (C_88708284 stack : list) {
         if (stack != null && stack.m_23235460() instanceof C_97645581) {
            float f2 = 0.0F;
            int cachedEnchantmentLevel = getCachedEnchantmentLevel(
               C_24720596.f_88357557.f_24269289, stack, map.computeIfAbsent(stack, obj -> new Int2IntOpenHashMap())
            );
            if (cachedEnchantmentLevel > 0) {
               int damageModifier = C_47465897.f_26133761.getDamageModifier(C_24720596.f_88357557, cachedEnchantmentLevel);
               f2 = (damageModifier + 1 >> 1) + ((damageModifier >> 1) + 1) / 2.0F;
            }

            n = (int)(n + f2);
         }
      }

      if (n > 20) {
         n = 20;
      }

      if (n > 0) {
         f = f * (25 - n) / 25.0F;
      }

      return f;
   }

   public static ArrayList getSortedWeapons(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            double itemScore = getItemScore(stack);
            if (item instanceof C_53672520) {
               list2.add(new TuplePair(itemScore, i));
            }
         }
      }

      for (int j = n; j < container.f_84566804.size(); j++) {
         C_88708284 stack2 = container.m_89372629(j).m_96527510();
         if (stack2 != null) {
            C_98888256 item2 = stack2.m_23235460();
            double itemScore2 = getItemScore(stack2);
            if (item2 instanceof C_64104387) {
               list2.add(new TuplePair(itemScore2, j));
            }
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static void setLastCursorPos(double d, double d2) {
      lastCursorPos = new Vec2d(d, d2);
   }

   private static ArrayList generateArmorCombinations(ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (C_88708284 stack : (ArrayList<C_88708284>)list.get(0)) {
         for (C_88708284 stack2 : (ArrayList<C_88708284>)list.get(1)) {
            for (C_88708284 stack3 : (ArrayList<C_88708284>)list.get(2)) {
               for (C_88708284 stack4 : (ArrayList<C_88708284>)list.get(3)) {
                  ArrayList list3 = new ArrayList();
                  list3.add(stack);
                  list3.add(stack2);
                  list3.add(stack3);
                  list3.add(stack4);
                  list2.add(list3);
               }
            }
         }
      }

      return list2;
   }

   public static List sortSlotsByMode(C_46053237 container, List list, String str, int n) {
      switch (str) {
         case "Basic":
            return sortSlotsSerpentine(list);
         case "Nearest":
            return sortSlotsByNearest(container, list, n);
         case "Random":
            return shuffleSlots(list);
         default:
            return new ArrayList();
      }
   }

   public static ArrayList getSortedAxes(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_85721786) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static float swordDamage(C_64104387 sword) {
      return 4.0F + sword.m_10362024();
   }

   public static double getItemScore(C_88708284 stack) {
      return getItemScore(stack, false);
   }

   private static int getProtectionModifier(HashMap<Object, Int2IntOpenHashMap> map, C_88708284 stack) {
      C_47465897.f_26133761.f_84291259 = C_83334639.f_19037000;
      int cachedEnchantmentLevel = getCachedEnchantmentLevel(
         C_24720596.f_88357557.f_24269289, stack, map.computeIfAbsent(stack, obj -> new Int2IntOpenHashMap())
      );
      if (cachedEnchantmentLevel > 0) {
         int damageModifier = C_47465897.f_26133761.getDamageModifier(C_24720596.f_88357557, cachedEnchantmentLevel);
         return (int)((damageModifier + 1 >> 1) + ((damageModifier >> 1) + 1) / 2.0F);
      } else {
         return 0;
      }
   }

   public static ArrayList getSortedBows(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            double itemScore = getItemScore(stack);
            if (item instanceof C_76154632) {
               list2.add(new TuplePair(itemScore, i));
            }
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static ArrayList findBestArmorSetExcludingEquipped(C_46053237 container, int n, boolean flag) {
      return findBestArmorSet(container, n, container.f_84566804.size(), flag, false);
   }

   public static ArrayList findBestArmorSetIncludingEquipped(C_46053237 container, int n, boolean flag) {
      return findBestArmorSet(container, n, container.f_84566804.size(), flag, true);
   }

   public static double getItemScore(C_88708284 stack, boolean flag) {
      if (stack == null) {
         return -1.0E7;
      } else {
         C_98888256 item = stack.m_23235460();
         double d = 0.0;
         if (item instanceof C_50960081) {
            d += ((C_50960081)item).getTheToolMaterial().m_73635374();
            d += C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 3.0F;
            d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 2.0;
            d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 2.0;
            d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 2.0;
         }

         if (item instanceof C_53672520) {
            if (flag) {
               if (item instanceof C_85721786) {
                  d += item.m_08058187(stack, new C_81592558(C_89604096.f_60980542, C_13378080.f_58387843));
               } else if (item instanceof C_50456764) {
                  d += item.m_08058187(stack, new C_81592558(C_89604096.f_64385500, C_13378080.f_48498748));
               } else if (item instanceof C_75759956) {
                  d += item.m_08058187(stack, new C_81592558(C_89604096.f_63222177, C_13378080.f_37302207));
               }

               d += d > 1.0 ? C_47465897.m_17657909(C_24720596.f_44471445.f_24269289, stack) : 0.0;
               if (((C_53672520)item).m_69993375() == C_74597326.f_08202771) {
                  d -= 7.0;
               }

               d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 33.0;
               d += C_47465897.m_17657909(C_24720596.f_62021520.f_24269289, stack) / 33.0;
               d += C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) / 33.0;
            } else {
               C_53672520 itemTool2 = (C_53672520)item;
               d += (itemTool2.getDamageVsEntity() + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25F)
                  * (
                     !ClientManagers.moduleManager.killAura.blockMode.getSelectedValue().equals("None")
                           && !ClientManagers.moduleManager.killAura.onlyRightClickBlock.getValue()
                        ? 0.65
                        : 1.0
                  );
               d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 33.0;
               d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 33.0;
               d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 33.0;
            }
         } else if (item instanceof C_64104387) {
            d += swordDamage((C_64104387)item) + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25F;
            d += C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 33.0;
            d += C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 33.0;
            d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 33.0;
         } else if (item instanceof C_76154632) {
            d += C_47465897.m_17657909(C_24720596.f_08820866.f_24269289, stack) / 5.0;
            d += C_47465897.m_17657909(C_24720596.f_37018649.f_24269289, stack) / 33.0;
            d += C_47465897.m_17657909(C_24720596.f_30727397.f_24269289, stack) / 5.0;
            d += C_47465897.m_17657909(C_24720596.f_06138247.f_24269289, stack) / 33.0;
         } else if (item instanceof C_97645581) {
            d += (
                  ((C_97645581)item).f_40879031
                     + (6 + C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack) * C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack))
                        / 3.0F
               )
               * 2.0F;
            d += C_47465897.m_17657909(C_24720596.f_40568055.f_24269289, stack) / 50.0;
            d += C_47465897.m_17657909(C_24720596.f_88792096.f_24269289, stack) / 50.0;
            d += C_47465897.m_17657909(C_24720596.f_67989039.f_24269289, stack) / 50.0;
            d += C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 69.0;
            d += C_47465897.m_17657909(C_24720596.f_56779549.f_24269289, stack) / 50.0;
            d += C_47465897.m_17657909(C_24720596.f_71526056.f_24269289, stack) / 50.0;
            if (((C_97645581)stack.m_23235460()).f_17168120 == 0 && ((C_97645581)stack.m_23235460()).m_71370362() == C_40495590.f_55142482) {
               d -= 0.01;
            }
         } else {
            if (item instanceof C_54839583 || item instanceof C_87686542) {
               return d + stack.f_60602012;
            }

            if (item instanceof C_71827890 && BlockUtil.isValidScaffoldBlock(stack, true)) {
               return d + stack.f_60602012;
            }

            if (item instanceof C_75579916) {
               return d + stack.f_60602012;
            }

            if (item instanceof C_16776552) {
               if (item == C_98888256.m_57542431("golden_apple")) {
                  d += stack.f_60602012;
               } else {
                  C_16776552 itemFood = (C_16776552)item;
                  d += itemFood.m_47882524(stack) + itemFood.m_86436817(stack) * 10.0F;
               }

               return d;
            }

            if (item.equals(C_97448347.f_92001576)) {
               return 1.0;
            }

            d -= 100000.0;
         }

         return d - stack.m_30227787() / 10000.0;
      }
   }

   public static ArrayList createSlotIndexRange(int n, int n2) {
      ArrayList list = new ArrayList();

      for (int i = n; i < n2; i++) {
         list.add(i);
      }

      return list;
   }

   public static ArrayList getSortedPickaxes(C_46053237 container, int n) {
      return getSortedPickaxes(container, n, (ArrayList)null);
   }

   public static ArrayList getSortedBlocks(C_46053237 container, int n) {
      return getSortedBlocks(container, n, container.f_84566804.size());
   }

   public static String getItemCategoryName(C_88708284 stack) {
      if (stack == null) {
         return "";
      } else {
         C_98888256 item = stack.m_23235460();
         if (item instanceof C_64104387) {
            return "Sword";
         } else if (item instanceof C_76154632) {
            return "Bow";
         } else if (item instanceof C_90405103) {
            return "Rod";
         } else if (item instanceof C_87686542 || item instanceof C_54839583) {
            return "Throwables";
         } else if (item instanceof C_71678438) {
            return "Gapple";
         } else if (item instanceof C_75579916) {
            return "EnderPearls";
         } else if (item instanceof C_16776552) {
            return "Food";
         } else {
            return item instanceof C_71827890 && BlockUtil.isValidScaffoldBlock(stack, true) ? "Blocks" : "";
         }
      }
   }

   public static ArrayList getSortedEnderPearls(C_46053237 container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_75579916) {
            list.add(new TuplePair(getItemScore(stack), i));
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.m_89372629((Integer)((TuplePair)obj).getSecond()).m_96527510().f_60602012));
      Collections.reverse(list);
      return list;
   }

   public static ArrayList getGoodPotionSlots(C_46053237 container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            if (item instanceof C_92086655) {
               List effects = ((C_92086655)item).m_91904504(stack);
               if (effects != null && !effects.isEmpty()) {
                  C_30281404 potionEffect = (C_30281404)effects.get(0);
                  if (!C_26934808.f_21633586[potionEffect.m_18765928()].m_95943216()) {
                     list.add(i);
                  }
               }
            }
         }
      }

      return list;
   }

   public static boolean isCleanableItem(C_98888256 item) {
      if (item instanceof C_92086655) {
         return true;
      } else if (!isNotSoupCraftIngredient(item)) {
         return false;
      } else {
         return !(item instanceof C_97645581)
               && !(item instanceof C_64104387)
               && !(item instanceof C_53672520)
               && !(item instanceof C_90405103)
               && !(item instanceof C_76154632)
            ? Arrays.stream(TRASH_ITEM_IDS).anyMatch(n -> item.equals(C_98888256.m_06629599(n)))
               || Arrays.stream(TRASH_ITEM_NAMES).anyMatch(str -> item.equals(C_98888256.m_57542431(str)))
            : true;
      }
   }

   public static ArrayList getSortedBows(C_46053237 container, int n) {
      return getSortedBows(container, n, (ArrayList)null);
   }

   private static float getTotalArmorDefense(ArrayList<C_88708284> list) {
      float f = 0.0F;

      for (C_88708284 stack : list) {
         if (stack != null && stack.m_23235460() instanceof C_97645581) {
            float damageReduceAmount = ((C_97645581)stack.m_23235460()).f_40879031;
            f += damageReduceAmount;
         }
      }

      return f;
   }

   public static List sortSlotsSerpentine(List list) {
      Collections.sort(list);
      ArrayList list2 = new ArrayList();
      int n = 0;
      ArrayList list3 = new ArrayList();

      for (int i = 0; i < list.size(); i++) {
         int n2 = (Integer)list.get(i);
         int n3 = (int)(n2 / 9.0);
         if (i == 0) {
            n = n3;
         }

         if (n3 != n) {
            if (n % 2 == 0) {
               Collections.reverse(list3);
            }

            list2.addAll(list3);
            list3.clear();
         }

         list3.add(n2);
         n = n3;
         if (i == list.size() - 1) {
            if (n3 % 2 == 0) {
               Collections.reverse(list3);
            }

            list2.addAll(list3);
         }
      }

      return list2;
   }

   public static int getItemCategoryPriority(C_88708284 stack, boolean flag) {
      if (stack == null) {
         return 0;
      } else {
         C_98888256 item = stack.m_23235460();
         if (!(item instanceof C_64104387) && (!flag || !(item instanceof C_53672520))) {
            if (item instanceof C_85721786) {
               return 2;
            } else if (item instanceof C_50456764) {
               return 3;
            } else if (item instanceof C_75759956) {
               return 4;
            } else if (item instanceof C_76154632) {
               return 5;
            } else if (item instanceof C_90405103) {
               return 6;
            } else if (item instanceof C_87686542 || item instanceof C_54839583) {
               return 7;
            } else if (item instanceof C_97645581) {
               return ((C_97645581)item).f_17168120 + 8;
            } else if (item instanceof C_16776552) {
               return item.equals(C_97448347.f_75193511) ? 12 : 13;
            } else if (item instanceof C_75579916) {
               return 14;
            } else {
               return item instanceof C_17309128 ? 15 : 16;
            }
         } else {
            return 1;
         }
      }
   }

   public static ArrayList getSortedFishingRods(C_46053237 container, int n) {
      return getSortedFishingRods(container, n, (ArrayList)null);
   }

   public static List shuffleSlots(List list) {
      Collections.shuffle(list);
      return list;
   }

   public static ArrayList getSortedShears(C_46053237 container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_17309128) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static ArrayList getSortedThrowables(C_46053237 container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.f_84566804.size(); i++) {
         C_88708284 stack = container.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            if (item instanceof C_54839583 || item instanceof C_87686542) {
               list.add(new TuplePair(getItemScore(stack), i));
            }
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.m_89372629((Integer)((TuplePair)obj).getSecond()).m_96527510().f_60602012));
      Collections.reverse(list);
      return list;
   }

   public static boolean isCleanableItemStack(C_88708284 stack) {
      return stack == null ? false : isCleanableItem(stack.m_23235460());
   }

   private static float applyProtectionCapReduction(float f, int n) {
      if (n > 20) {
         n = 20;
      }

      if (n > 0) {
         f = f * (25 - n) / 25.0F;
      }

      return f;
   }
}
