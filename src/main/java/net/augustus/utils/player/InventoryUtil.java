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
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.Window;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.FoodItem;
import net.minecraft.item.GoldenAppleItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ArmorItem.Tier;
import net.minecraft.nbt.NbtList;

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

   private static float getArmorExtraScore(Int2IntOpenHashMap int2IntOpenHashMap, ItemStack stack, boolean flag, boolean flag2) {
      if (stack == null) {
         return 0.0F;
      }

      float f = 0.0F;
      if (flag2) {
         int cachedEnchantmentLevel = getCachedEnchantmentLevel(Enchantment.PROTECTION.id, stack, int2IntOpenHashMap);
         f += (6 + cachedEnchantmentLevel * cachedEnchantmentLevel) / 3.0F;
      }

      f += getCachedEnchantmentLevel(Enchantment.BLAST_PROTECTION.id, stack, int2IntOpenHashMap) / 50.0F;
      f += getCachedEnchantmentLevel(Enchantment.PROJECTILE_PROTECTION.id, stack, int2IntOpenHashMap) / 50.0F;
      f += getCachedEnchantmentLevel(Enchantment.FIRE_PROTECTION.id, stack, int2IntOpenHashMap) / 50.0F;
      f += getCachedEnchantmentLevel(Enchantment.UNBREAKING.id, stack, int2IntOpenHashMap) / 69.0F;
      f += getCachedEnchantmentLevel(Enchantment.THORNS.id, stack, int2IntOpenHashMap) / 50.0F;
      f += getCachedEnchantmentLevel(Enchantment.FEATHER_FALLING.id, stack, int2IntOpenHashMap) / 50.0F;
      if (!flag) {
         f += (stack.getMaxDamage() - stack.getDamage()) / 10000.0F;
      }

      return f;
   }

   public static ArrayList getSortedShovels(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof ShovelItem) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   private static float getTotalArmorDefense(ItemStack stack, ItemStack stack2, ItemStack stack3, ItemStack stack4) {
      float f = 0.0F;
      if (stack != null && stack.getItem() instanceof ArmorItem) {
         float damageReduceAmount = ((ArmorItem)stack.getItem()).protection;
         f += damageReduceAmount;
      }

      if (stack2 != null && stack2.getItem() instanceof ArmorItem) {
         float damageReduceAmount2 = ((ArmorItem)stack2.getItem()).protection;
         f += damageReduceAmount2;
      }

      if (stack3 != null && stack3.getItem() instanceof ArmorItem) {
         float damageReduceAmount3 = ((ArmorItem)stack3.getItem()).protection;
         f += damageReduceAmount3;
      }

      if (stack4 != null && stack4.getItem() instanceof ArmorItem) {
         float damageReduceAmount4 = ((ArmorItem)stack4.getItem()).protection;
         f += damageReduceAmount4;
      }

      return f;
   }

   private static float applyArmorDamageReduction(float f, ArrayList list) {
      return f * (25.0F - getTotalArmorDefense(list)) / 25.0F;
   }

   public static ArrayList getSortedBlocks(InventoryMenu container, int n, int n2) {
      ArrayList list = new ArrayList();

      for (int i = n; i < n2; i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof BlockItem && BlockUtil.isValidScaffoldBlock(stack, true)) {
            list.add(new TuplePair(getItemScore(stack), i));
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.getSlot((Integer)((TuplePair)obj).getSecond()).getItem().size));
      Collections.reverse(list);
      return list;
   }

   public static ArrayList getSortedShears(InventoryMenu container, int n) {
      return getSortedShears(container, n, (ArrayList)null);
   }

   public static boolean isNotSoupCraftIngredient(Item item) {
      return Augustus.getInstance().getModuleManager() == null
         || !ClientManagers.moduleManager.autoSoup.isToggled()
            && !ClientManagers.moduleManager.refill.isToggled()
            && !InvManagerActionOption.CRAFT.isSelected()
         || !item.equals(Item.byId(281)) && !item.equals(Item.byId(39)) && !item.equals(Item.byId(40));
   }

   public static ArrayList getSortedWeapons(InventoryMenu container, int n) {
      return getSortedWeapons(container, n, (ArrayList)null);
   }

   public static ArrayList getSortedFishingRods(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            double itemScore = getItemScore(stack);
            if (item instanceof FishingRodItem) {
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

   public static List sortSlotsByNearest(InventoryMenu container, List list, int n) {
      if (list.isEmpty()) {
         return list;
      }

      Window sr = new Window(mc);
      int n2 = (sr.getWidth() - 176) / 2;
      int n3 = (sr.getHeight() - n) / 2;
      ArrayList list2 = new ArrayList();
      HashMap map = new HashMap();

      for (int n4 : (Iterable<Integer>)(Iterable)list) {
         InventorySlot slot = (InventorySlot)container.slots.get(n4);
         InventorySlotPoint inventorySlotPoint = new InventorySlotPoint(slot.x + 2 + n2, slot.y + 2 + n3);
         map.put(inventorySlotPoint, n4);
         list2.add(inventorySlotPoint);
      }

      if (list2.size() > 1) {
         InventorySlotPoint inventorySlotPoint2 = new InventorySlotPoint(lastCursorPos.x, lastCursorPos.y);
         InventorySlotPoint inventorySlotPoint3 = null;
         double maxvalue = Double.MAX_VALUE;

         for (InventorySlotPoint inventorySlotPoint4 : (Iterable<InventorySlotPoint>)(Iterable)list2) {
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

      ArrayList list5 = NearestSlotPathSorter.sortByNearestNeighbor(list2);
      ArrayList list6 = new ArrayList();

      for (InventorySlotPoint inventorySlotPoint5 : (Iterable<InventorySlotPoint>)(Iterable)list5) {
         list6.add(map.get(inventorySlotPoint5));
      }

      return list6;
   }

   public static int getCachedEnchantmentLevel(int n, ItemStack stack, Int2IntOpenHashMap int2IntOpenHashMap) {
      return int2IntOpenHashMap.computeIfAbsent(n, n2 -> {
         if (stack != null) {
            NbtList enchantmentTagList = stack.getEnchantments();
            if (enchantmentTagList != null) {
               for (int i = 0; i < enchantmentTagList.size(); i++) {
                  if (enchantmentTagList.getCompound(i).getShort("id") == n) {
                     short s2 = enchantmentTagList.getCompound(i).getShort("lvl");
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
      }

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

   private static float applyArmorSetDamageReduction(float f, ItemStack stack, ItemStack stack2, ItemStack stack3, ItemStack stack4) {
      return f * (25.0F - getTotalArmorDefense(stack, stack2, stack3, stack4)) / 25.0F;
   }

   public static ArrayList getSortedShovels(InventoryMenu container, int n) {
      return getSortedShovels(container, n, (ArrayList)null);
   }

   public static ArrayList findBestArmorSet(InventoryMenu container, int n, int n2, boolean flag, boolean flag2) {
      return findBestArmorSet((Set)null, container, n, n2, flag, flag2);
   }

   public static ArrayList getSortedFood(InventoryMenu container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            if (item instanceof FoodItem && item != Item.byKey("golden_apple") && !item.equals(Items.MUSHROOM_STEW)) {
               double itemScore = getItemScore(stack);
               list.add(new TuplePair(itemScore, i));
            }
         }
      }

      list.sort(Comparator.comparingDouble(obj -> ((Number)((TuplePair)obj).getFirst()).doubleValue()));
      Collections.reverse(list);
      return list;
   }

   public static List sortSlotsByMode(InventoryMenu container, List list, String str) {
      return sortSlotsByMode(container, list, str, 166);
   }

   public static ArrayList findBestArmorSet(Set set, InventoryMenu container, int n, int n2, boolean flag, boolean flag2) {
      ArrayList list = new ArrayList();
      list.add(new ArrayList());
      list.add(new ArrayList());
      list.add(new ArrayList());
      list.add(new ArrayList());

      for (int i = n; i < n2; i++) {
         if (set == null || !set.contains(i)) {
            ItemStack stack = container.getSlot(i).getItem();
            if (stack != null) {
               Item item = stack.getItem();
               if (item instanceof ArmorItem) {
                  ((ArrayList)list.get(((ArmorItem)item).slot)).add(stack);
               }
            }
         }
      }

      if (flag2) {
         for (int j = 5; j < Math.min(n, 9); j++) {
            if (set == null || !set.contains(j)) {
               ItemStack stack2 = container.getSlot(j).getItem();
               if (stack2 != null) {
                  Item item2 = stack2.getItem();
                  if (item2 instanceof ArmorItem) {
                     ((ArrayList)list.get(((ArmorItem)item2).slot)).add(stack2);
                  }
               }
            }
         }
      }

      for (ArrayList list2 : (Iterable<ArrayList>)(Iterable)list) {
         if (list2.isEmpty()) {
            list2.add(null);
         }
      }

      float maxvalue = Float.MAX_VALUE;
      ArrayList list3 = new ArrayList();
      HashMap map = new HashMap();

      for (ItemStack stack3 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(0)) {
         int protectionModifier = getProtectionModifier(map, stack3);

         for (ItemStack stack4 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(1)) {
            int n3 = protectionModifier + (protectionModifier > 20 ? 0 : getProtectionModifier(map, stack4));

            for (ItemStack stack5 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(2)) {
               int n4 = n3 + (n3 > 20 ? 0 : getProtectionModifier(map, stack5));

               for (ItemStack stack6 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(3)) {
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
      }

      ArrayList list6 = Lists.newArrayList(
         mc.player.playerMenu.getSlot(5).getItem(),
         mc.player.playerMenu.getSlot(6).getItem(),
         mc.player.playerMenu.getSlot(7).getItem(),
         mc.player.playerMenu.getSlot(8).getItem()
      );
      ArrayList list7 = (ArrayList)list3.get(0);
      float f2 = -2000000.0F;
      if (list3.size() > 1) {
         for (ArrayList list8 : (Iterable<ArrayList>)(Iterable)list3) {
            float f3 = 0.0F;

            for (ItemStack stack7 : (Iterable<ItemStack>)(Iterable)list8) {
               boolean flag3 = false;
               if (flag && stack7 != null && stack7.getItem() instanceof ArmorItem && (ItemStack)list6.get(((ArmorItem)stack7.getItem()).slot) != null) {
                  flag3 = true;
               }

               Int2IntOpenHashMap int2IntOpenHashMap = (Int2IntOpenHashMap)map.computeIfAbsent(stack7, obj -> new Int2IntOpenHashMap());
               f3 += getArmorExtraScore(int2IntOpenHashMap, stack7, flag3, false);
            }

            if (f3 > f2) {
               f2 = f3;
               list7 = list8;
            }
         }
      }

      ArrayList list9 = new ArrayList();

      for (ItemStack stack9 : (Iterable<ItemStack>)(Iterable)list6) {
         if (stack9 != null && stack9.getItem() instanceof ArmorItem) {
            Int2IntOpenHashMap int2IntOpenHashMap2 = (Int2IntOpenHashMap)map.computeIfAbsent(stack9, obj2 -> new Int2IntOpenHashMap());

            for (ItemStack stack10 : (Iterable<ItemStack>)(Iterable)list7) {
               if (stack10 != null && stack10.getItem() instanceof ArmorItem) {
                  ArmorItem item4 = (ArmorItem)stack10.getItem();
                  ArmorItem item5 = (ArmorItem)stack9.getItem();
                  if (item4.slot == item5.slot
                     && (
                        item4.getTier().getKey().equals(item5.getTier().getKey())
                           || item4.slot == 0
                              && (item4.getTier().equals(Tier.GOLD) || item4.getTier().equals(Tier.IRON))
                              && (item5.getTier().equals(Tier.GOLD) || item5.getTier().equals(Tier.IRON))
                     )) {
                     Int2IntOpenHashMap int2IntOpenHashMap3 = (Int2IntOpenHashMap)map.computeIfAbsent(stack10, obj3 -> new Int2IntOpenHashMap());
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
         ItemStack stack11 = container.getSlot(k).getItem();
         if (stack11 != null && stack11.getItem() instanceof ArmorItem && list7.contains(stack11)) {
            list10.add(k);
         }
      }

      return list10;
   }

   public static ArrayList getSortedMushroomStews(InventoryMenu container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem().equals(Items.MUSHROOM_STEW)) {
            list.add(new TuplePair(getItemScore(stack), i));
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.getSlot((Integer)((TuplePair)obj).getSecond()).getItem().size));
      Collections.reverse(list);
      return list;
   }

   private static List getSortedBuckets(InventoryMenu container, int n, Item item) {
      ArrayList list = new ArrayList();
      List list2 = ContainerSlotQuery.of(container).fromSlot(n).filterItemExact(item).toSlotIndexList();
      if (list2.isEmpty()) {
         list2 = ContainerSlotQuery.of(container).fromSlot(n).filterItemExact(Items.BUCKET).toSlotIndexList();
      }

      for (int n2 : (Iterable<Integer>)(Iterable)list2) {
         ItemStack stack = container.getSlot(n2).getItem();
         list.add(new TuplePair(getItemScore(stack), n2));
      }

      list.sort(Comparator.comparingDouble(obj -> container.getSlot((Integer)((TuplePair)obj).getSecond()).getItem().size));
      Collections.reverse(list);
      return list;
   }

   public static ArrayList getSortedGoldenApples(InventoryMenu container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            if (item instanceof FoodItem && item == Item.byKey("golden_apple")) {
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

   public static ArrayList getSortedAxes(InventoryMenu container, int n) {
      return getSortedAxes(container, n, (ArrayList)null);
   }

   public static ArrayList findBestArmorSetFromList(List list, boolean flag) {
      ArrayList list2 = new ArrayList();
      list2.add(new ArrayList());
      list2.add(new ArrayList());
      list2.add(new ArrayList());
      list2.add(new ArrayList());

      for (ItemStack stack : (Iterable<ItemStack>)(Iterable)list) {
         if (stack != null) {
            Item item = stack.getItem();
            if (item instanceof ArmorItem) {
               ((ArrayList)list2.get(((ArmorItem)item).slot)).add(stack);
            }
         }
      }

      for (ArrayList list3 : (Iterable<ArrayList>)(Iterable)list2) {
         if (list3.isEmpty()) {
            list3.add(null);
         }
      }

      float maxvalue = Float.MAX_VALUE;
      ArrayList list4 = new ArrayList();
      HashMap map = new HashMap();

      for (ItemStack stack2 : (Iterable<ItemStack>)(Iterable)(ArrayList)list2.get(0)) {
         int protectionModifier = getProtectionModifier(map, stack2);

         for (ItemStack stack3 : (Iterable<ItemStack>)(Iterable)(ArrayList)list2.get(1)) {
            int n = protectionModifier + (protectionModifier > 20 ? 0 : getProtectionModifier(map, stack3));

            for (ItemStack stack4 : (Iterable<ItemStack>)(Iterable)(ArrayList)list2.get(2)) {
               int n2 = n + (n > 20 ? 0 : getProtectionModifier(map, stack4));

               for (ItemStack stack5 : (Iterable<ItemStack>)(Iterable)(ArrayList)list2.get(3)) {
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
      }

      ArrayList list7 = Lists.newArrayList(
         mc.player.playerMenu.getSlot(8).getItem(),
         mc.player.playerMenu.getSlot(7).getItem(),
         mc.player.playerMenu.getSlot(6).getItem(),
         mc.player.playerMenu.getSlot(5).getItem()
      );
      ArrayList list8 = (ArrayList)list4.get(0);
      if (list4.size() > 1) {
         float f2 = -2000000.0F;

         for (ArrayList list9 : (Iterable<ArrayList>)(Iterable)list4) {
            float f3 = 0.0F;

            for (ItemStack stack6 : (Iterable<ItemStack>)(Iterable)list9) {
               boolean flag2 = false;
               if (flag && stack6 != null && stack6.getItem() instanceof ArmorItem && (ItemStack)list7.get(((ArmorItem)stack6.getItem()).slot) != null) {
                  flag2 = true;
               }

               Int2IntOpenHashMap int2IntOpenHashMap = (Int2IntOpenHashMap)map.computeIfAbsent(stack6, obj -> new Int2IntOpenHashMap());
               f3 += getArmorExtraScore(int2IntOpenHashMap, stack6, flag2, false);
            }

            if (f3 > f2) {
               f2 = f3;
               list8 = list9;
            }
         }
      }

      ArrayList list10 = new ArrayList();

      for (ItemStack stack8 : (Iterable<ItemStack>)(Iterable)list7) {
         if (stack8 != null && stack8.getItem() instanceof ArmorItem) {
            Int2IntOpenHashMap int2IntOpenHashMap2 = (Int2IntOpenHashMap)map.computeIfAbsent(stack8, obj2 -> new Int2IntOpenHashMap());

            for (ItemStack stack9 : (Iterable<ItemStack>)(Iterable)list8) {
               if (stack9 != null && stack9.getItem() instanceof ArmorItem) {
                  ArmorItem item3 = (ArmorItem)stack9.getItem();
                  ArmorItem item4 = (ArmorItem)stack8.getItem();
                  if (item3.slot == item4.slot
                     && (
                        item3.getTier().getKey().equals(item4.getTier().getKey())
                           || item3.slot == 0
                              && (item3.getTier().equals(Tier.GOLD) || item3.getTier().equals(Tier.IRON))
                              && (item4.getTier().equals(Tier.GOLD) || item4.getTier().equals(Tier.IRON))
                     )) {
                     Int2IntOpenHashMap int2IntOpenHashMap3 = (Int2IntOpenHashMap)map.computeIfAbsent(stack9, obj3 -> new Int2IntOpenHashMap());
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

   public static ArrayList getSortedPickaxes(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof PickaxeItem) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static List getSortedLavaBuckets(InventoryMenu container, int n) {
      return getSortedBuckets(container, n, Items.LAVA_BUCKET);
   }

   public static List getSortedWaterBuckets(InventoryMenu container, int n) {
      return getSortedBuckets(container, n, Items.WATER_BUCKET);
   }

   public static ArrayList getBestToolSlots(InventoryMenu container, int n) {
      int n2 = -1;
      int n3 = -1;
      int n4 = -1;
      int n5 = -1;
      ItemStack stack = null;
      ItemStack stack2 = null;
      ItemStack stack3 = null;
      ItemStack stack4 = null;

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack5 = container.getSlot(i).getItem();
         if (stack5 != null) {
            Item item = stack5.getItem();
            if (item instanceof HoeItem) {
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

            if (item instanceof ToolItem) {
               if (item instanceof AxeItem) {
                  if (stack == null || getItemScore(stack5, true) > getItemScore(stack, true)) {
                     stack = stack5;
                     n2 = i;
                  }
               } else if (item instanceof PickaxeItem) {
                  if (stack2 == null || getItemScore(stack5, true) > getItemScore(stack2, true)) {
                     stack2 = stack5;
                     n3 = i;
                  }
               } else if (item instanceof ShovelItem && (stack3 == null || getItemScore(stack5, true) > getItemScore(stack3, true))) {
                  stack3 = stack5;
                  n4 = i;
               }
            }
         }
      }

      return new ArrayList<>(Arrays.asList(n2, n3, n4, n5));
   }

   public static int getContainerGuiHeight(InventoryMenu container) {
      return 114 + (container.slots.size() - 36) / 9 * 18;
   }

   public static void setLastClickedSlot(int n) {
      lastClickedSlot = n;
   }

   private static float applyProtectionDamageReduction(float f, ArrayList list, HashMap map) {
      int n = 0;
      EnchantmentHelper.PROTECTION_MODIFIER.source = DamageSource.ANVIL;

      for (ItemStack stack : (Iterable<ItemStack>)(Iterable)list) {
         if (stack != null && stack.getItem() instanceof ArmorItem) {
            float f2 = 0.0F;
            int cachedEnchantmentLevel = getCachedEnchantmentLevel(
               Enchantment.PROTECTION.id, stack, (Int2IntOpenHashMap)map.computeIfAbsent(stack, obj -> new Int2IntOpenHashMap())
            );
            if (cachedEnchantmentLevel > 0) {
               int damageModifier = EnchantmentHelper.PROTECTION_MODIFIER.getDamageModifier(Enchantment.PROTECTION, cachedEnchantmentLevel);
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

   public static ArrayList getSortedWeapons(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            double itemScore = getItemScore(stack);
            if (item instanceof ToolItem) {
               list2.add(new TuplePair(itemScore, i));
            }
         }
      }

      for (int j = n; j < container.slots.size(); j++) {
         ItemStack stack2 = container.getSlot(j).getItem();
         if (stack2 != null) {
            Item item2 = stack2.getItem();
            double itemScore2 = getItemScore(stack2);
            if (item2 instanceof SwordItem) {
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

      for (ItemStack stack : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(0)) {
         for (ItemStack stack2 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(1)) {
            for (ItemStack stack3 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(2)) {
               for (ItemStack stack4 : (Iterable<ItemStack>)(Iterable)(ArrayList)list.get(3)) {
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

   public static List sortSlotsByMode(InventoryMenu container, List list, String str, int n) {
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

   public static ArrayList getSortedAxes(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof AxeItem) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   /**
    * Dégâts réels d'une épée (4 + bonus du matériau), comme le getAttackDamage() du Minecraft patché d'Augustus.
    * Le SwordItem.getAttackDamage() vanilla (Feather) ne renvoie que le bonus du matériau : pierre 1, bois/or 0.
    */
   public static float swordDamage(SwordItem sword) {
      return 4.0F + sword.getAttackDamage();
   }

   public static double getItemScore(ItemStack stack) {
      return getItemScore(stack, false);
   }

   private static int getProtectionModifier(HashMap map, ItemStack stack) {
      EnchantmentHelper.PROTECTION_MODIFIER.source = DamageSource.ANVIL;
      int cachedEnchantmentLevel = getCachedEnchantmentLevel(Enchantment.PROTECTION.id, stack, (Int2IntOpenHashMap)map.computeIfAbsent(stack, obj -> new Int2IntOpenHashMap()));
      if (cachedEnchantmentLevel > 0) {
         int damageModifier = EnchantmentHelper.PROTECTION_MODIFIER.getDamageModifier(Enchantment.PROTECTION, cachedEnchantmentLevel);
         return (int)((damageModifier + 1 >> 1) + ((damageModifier >> 1) + 1) / 2.0F);
      } else {
         return 0;
      }
   }

   public static ArrayList getSortedBows(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            double itemScore = getItemScore(stack);
            if (item instanceof BowItem) {
               list2.add(new TuplePair(itemScore, i));
            }
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static ArrayList findBestArmorSetExcludingEquipped(InventoryMenu container, int n, boolean flag) {
      return findBestArmorSet(container, n, container.slots.size(), flag, false);
   }

   public static ArrayList findBestArmorSetIncludingEquipped(InventoryMenu container, int n, boolean flag) {
      return findBestArmorSet(container, n, container.slots.size(), flag, true);
   }

   public static double getItemScore(ItemStack stack, boolean flag) {
      if (stack == null) {
         return -1.0E7;
      }

      Item item = stack.getItem();
      double d = 0.0;
      if (item instanceof HoeItem) {
         d += ((HoeItem)item).getTheToolMaterial().getLevel();
         d += EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 3.0F;
         d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 2.0;
         d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 2.0;
         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 2.0;
      }

      if (item instanceof ToolItem) {
         if (flag) {
            if (item instanceof AxeItem) {
               d += item.getMiningSpeed(stack, new Block(Material.WOOD, MapColor.WOOD));
            } else if (item instanceof PickaxeItem) {
               d += item.getMiningSpeed(stack, new Block(Material.STONE, MapColor.STONE));
            } else if (item instanceof ShovelItem) {
               d += item.getMiningSpeed(stack, new Block(Material.SAND, MapColor.SAND));
            }

            d += d > 1.0 ? EnchantmentHelper.getLevel(Enchantment.EFFICIENCY.id, stack) : 0;
            if (((ToolItem)item).getTier() == net.minecraft.item.Item.Tier.GOLD) {
               d -= 7.0;
            }

            d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 33.0;
            d += EnchantmentHelper.getLevel(Enchantment.SILK_TOUCH.id, stack) / 33.0;
            d += EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) / 33.0;
         } else {
            ToolItem itemTool2 = (ToolItem)item;
            d += (itemTool2.getDamageVsEntity() + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25F)
               * (
                  !ClientManagers.moduleManager.killAura.blockMode.getSelectedValue().equals("None")
                        && !ClientManagers.moduleManager.killAura.onlyRightClickBlock.getValue()
                     ? 0.65
                     : 1.0
               );
            d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 33.0;
            d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 33.0;
            d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 33.0;
         }
      } else if (item instanceof SwordItem) {
         d += net.augustus.utils.player.InventoryUtil.swordDamage((net.minecraft.item.SwordItem)item) + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25F;
         d += EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 33.0;
         d += EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 33.0;
         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 33.0;
      } else if (item instanceof BowItem) {
         d += EnchantmentHelper.getLevel(Enchantment.POWER.id, stack) / 5.0;
         d += EnchantmentHelper.getLevel(Enchantment.PUNCH.id, stack) / 33.0;
         d += EnchantmentHelper.getLevel(Enchantment.INFINITY.id, stack) / 5.0;
         d += EnchantmentHelper.getLevel(Enchantment.FLAME.id, stack) / 33.0;
      } else if (item instanceof ArmorItem) {
         d += (
               ((ArmorItem)item).protection
                  + (6 + EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack) * EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack)) / 3.0F
            )
            * 2.0F;
         d += EnchantmentHelper.getLevel(Enchantment.BLAST_PROTECTION.id, stack) / 50.0;
         d += EnchantmentHelper.getLevel(Enchantment.PROJECTILE_PROTECTION.id, stack) / 50.0;
         d += EnchantmentHelper.getLevel(Enchantment.FIRE_PROTECTION.id, stack) / 50.0;
         d += EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 69.0;
         d += EnchantmentHelper.getLevel(Enchantment.THORNS.id, stack) / 50.0;
         d += EnchantmentHelper.getLevel(Enchantment.FEATHER_FALLING.id, stack) / 50.0;
         if (((ArmorItem)stack.getItem()).slot == 0 && ((ArmorItem)stack.getItem()).getTier() == Tier.GOLD) {
            d -= 0.01;
         }
      } else {
         if (item instanceof EggItem || item instanceof SnowballItem) {
            return d + stack.size;
         }

         if (item instanceof BlockItem && BlockUtil.isValidScaffoldBlock(stack, true)) {
            return d + stack.size;
         }

         if (item instanceof EnderPearlItem) {
            return d + stack.size;
         }

         if (item instanceof FoodItem) {
            if (item == Item.byKey("golden_apple")) {
               d += stack.size;
            } else {
               FoodItem itemFood = (FoodItem)item;
               d += itemFood.getHungerPoints(stack) + itemFood.getSaturation(stack) * 10.0F;
            }

            return d;
         }

         if (item.equals(Items.MUSHROOM_STEW)) {
            return 1.0;
         }

         d -= 100000.0;
      }

      return d - stack.getDamage() / 10000.0;
   }

   public static ArrayList createSlotIndexRange(int n, int n2) {
      ArrayList list = new ArrayList();

      for (int i = n; i < n2; i++) {
         list.add(i);
      }

      return list;
   }

   public static ArrayList getSortedPickaxes(InventoryMenu container, int n) {
      return getSortedPickaxes(container, n, (ArrayList)null);
   }

   public static ArrayList getSortedBlocks(InventoryMenu container, int n) {
      return getSortedBlocks(container, n, container.slots.size());
   }

   public static String getItemCategoryName(ItemStack stack) {
      if (stack == null) {
         return "";
      } else {
         Item item = stack.getItem();
         if (item instanceof SwordItem) {
            return "Sword";
         } else if (item instanceof BowItem) {
            return "Bow";
         } else if (item instanceof FishingRodItem) {
            return "Rod";
         } else if (item instanceof SnowballItem || item instanceof EggItem) {
            return "Throwables";
         } else if (item instanceof GoldenAppleItem) {
            return "Gapple";
         } else if (item instanceof EnderPearlItem) {
            return "EnderPearls";
         } else if (item instanceof FoodItem) {
            return "Food";
         } else {
            return item instanceof BlockItem && BlockUtil.isValidScaffoldBlock(stack, true) ? "Blocks" : "";
         }
      }
   }

   public static ArrayList getSortedEnderPearls(InventoryMenu container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof EnderPearlItem) {
            list.add(new TuplePair(getItemScore(stack), i));
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.getSlot((Integer)((TuplePair)obj).getSecond()).getItem().size));
      Collections.reverse(list);
      return list;
   }

   public static ArrayList getGoodPotionSlots(InventoryMenu container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            if (item instanceof PotionItem) {
               List effects = ((PotionItem)item).getPotionEffects(stack);
               if (effects != null && !effects.isEmpty()) {
                  StatusEffectInstance potionEffect = (StatusEffectInstance)effects.get(0);
                  if (!StatusEffect.BY_ID[potionEffect.getId()].isHarmful()) {
                     list.add(i);
                  }
               }
            }
         }
      }

      return list;
   }

   public static boolean isCleanableItem(Item item) {
      if (item instanceof PotionItem) {
         return true;
      } else if (!isNotSoupCraftIngredient(item)) {
         return false;
      } else {
         return !(item instanceof ArmorItem)
               && !(item instanceof SwordItem)
               && !(item instanceof ToolItem)
               && !(item instanceof FishingRodItem)
               && !(item instanceof BowItem)
            ? Arrays.stream(TRASH_ITEM_IDS).anyMatch(n -> item.equals(Item.byId(n)))
               || Arrays.stream(TRASH_ITEM_NAMES).anyMatch(str -> item.equals(Item.byKey(str)))
            : true;
      }
   }

   public static ArrayList getSortedBows(InventoryMenu container, int n) {
      return getSortedBows(container, n, (ArrayList)null);
   }

   private static float getTotalArmorDefense(ArrayList list) {
      float f = 0.0F;

      for (ItemStack stack : (Iterable<ItemStack>)(Iterable)list) {
         if (stack != null && stack.getItem() instanceof ArmorItem) {
            float damageReduceAmount = ((ArmorItem)stack.getItem()).protection;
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

   public static int getItemCategoryPriority(ItemStack stack, boolean flag) {
      if (stack == null) {
         return 0;
      }

      Item item = stack.getItem();
      if (!(item instanceof SwordItem) && (!flag || !(item instanceof ToolItem))) {
         if (item instanceof AxeItem) {
            return 2;
         } else if (item instanceof PickaxeItem) {
            return 3;
         } else if (item instanceof ShovelItem) {
            return 4;
         } else if (item instanceof BowItem) {
            return 5;
         } else if (item instanceof FishingRodItem) {
            return 6;
         } else if (item instanceof SnowballItem || item instanceof EggItem) {
            return 7;
         } else if (item instanceof ArmorItem) {
            return ((ArmorItem)item).slot + 8;
         } else if (item instanceof FoodItem) {
            return item.equals(Items.GOLDEN_APPLE) ? 12 : 13;
         } else if (item instanceof EnderPearlItem) {
            return 14;
         } else {
            return item instanceof ShearsItem ? 15 : 16;
         }
      } else {
         return 1;
      }
   }

   public static ArrayList getSortedFishingRods(InventoryMenu container, int n) {
      return getSortedFishingRods(container, n, (ArrayList)null);
   }

   public static List shuffleSlots(List list) {
      Collections.shuffle(list);
      return list;
   }

   public static ArrayList getSortedShears(InventoryMenu container, int n, ArrayList list) {
      ArrayList list2 = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof ShearsItem) {
            list2.add(new TuplePair(getItemScore(stack, true), i));
         }
      }

      sortItemTuplesWithPreferredHotbar(list2, list);
      return list2;
   }

   public static ArrayList getSortedThrowables(InventoryMenu container, int n) {
      ArrayList list = new ArrayList();

      for (int i = n; i < container.slots.size(); i++) {
         ItemStack stack = container.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            if (item instanceof EggItem || item instanceof SnowballItem) {
               list.add(new TuplePair(getItemScore(stack), i));
            }
         }
      }

      list.sort(Comparator.comparingDouble(obj -> container.getSlot((Integer)((TuplePair)obj).getSecond()).getItem().size));
      Collections.reverse(list);
      return list;
   }

   public static boolean isCleanableItemStack(ItemStack stack) {
      return stack == null ? false : isCleanableItem(stack.getItem());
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
