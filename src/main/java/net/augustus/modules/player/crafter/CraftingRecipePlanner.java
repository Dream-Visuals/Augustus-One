package net.augustus.modules.player.crafter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_55756098;
import net.minecraft.unmapped.C_70737137;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public class CraftingRecipePlanner {
   public static CraftingRecipePlan findRecipePlan(C_98888256 item) {
      for (Object obj : C_70737137.m_32081319().m_34508213()) {
         if (obj instanceof C_55756098) {
            C_55756098 shapedRecipes = (C_55756098)obj;
            C_88708284 recipeOutput = shapedRecipes.m_66362834();
            if (recipeOutput != null && recipeOutput.m_23235460() == item) {
               return toRecipePlan(shapedRecipes);
            }
         }
      }

      return null;
   }

   public static List planCraftingSteps(C_98888256 item, CraftingInventorySnapshot snapshot) {
      SimulatedCraftingInventory inventory = new SimulatedCraftingInventory(snapshot);
      ArrayList list = new ArrayList();
      if (!resolveCraftRecursive(item, inventory, list, new HashSet())) {
         return null;
      } else {
         CraftingRecipePlan craftingRecipePlan = findRecipePlan(item);
         return craftingRecipePlan != null && !inventory.canFitItem(item, craftingRecipePlan.output.f_60602012) ? null : list;
      }
   }

   private static boolean resolveCraftRecursive(C_98888256 item, SimulatedCraftingInventory inventory, List list, Set set) {
      if (set.contains(item)) {
         return false;
      } else {
         set.add(item);
         CraftingRecipePlan craftingRecipePlan = findRecipePlan(item);
         if (craftingRecipePlan == null) {
            set.remove(item);
            return false;
         } else {
            LinkedHashMap<C_98888256, Integer> map = new LinkedHashMap();

            for (RecipeIngredientSlot recipeIngredientSlot : craftingRecipePlan.ingredientSlots) {
               map.merge(recipeIngredientSlot.item, 1, (obj, obj2) -> Integer.sum(obj, obj2));
            }

            for (Entry entry : map.entrySet()) {
               C_98888256 key = (C_98888256)entry.getKey();
               int value = (Integer)entry.getValue();

               while (inventory.getItemCount(key) < value) {
                  CraftingRecipePlan craftingRecipePlan2 = findRecipePlan(key);
                  if (craftingRecipePlan2 == null) {
                     set.remove(item);
                     return false;
                  }

                  int stackSize = craftingRecipePlan2.output.f_60602012;
                  if (!resolveCraftRecursive(key, inventory, list, new HashSet(set))) {
                     set.remove(item);
                     return false;
                  }

                  if (!inventory.canFitItem(key, stackSize)) {
                     set.remove(item);
                     return false;
                  }

                  inventory.addItem(key, stackSize);
               }

               inventory.consumeItem(key, value);
            }

            list.addAll(buildStepsForRecipe(craftingRecipePlan));
            set.remove(item);
            return true;
         }
      }
   }

   public static List buildStepsForRecipe(CraftingRecipePlan craftingRecipePlan) {
      ArrayList list = new ArrayList();
      LinkedHashMap<C_98888256, ArrayList<Integer>> map = new LinkedHashMap();

      for (RecipeIngredientSlot recipeIngredientSlot : craftingRecipePlan.ingredientSlots) {
         map.computeIfAbsent(recipeIngredientSlot.item, obj -> new ArrayList<>()).add(recipeIngredientSlot.craftingSlot);
      }

      for (Entry entry : map.entrySet()) {
         List<Integer> list2 = orderSlotsByNearestNeighbor((List)entry.getValue());
         list.add(new PickupIngredientStep((C_98888256)entry.getKey(), list2.size()));

         for (int n : list2) {
            list.add(new PlaceIngredientStep(n));
         }

         list.add(new ReturnLeftoverStep());
      }

      list.add(new TakeCraftResultStep(0));
      return list;
   }

   private static List orderSlotsByNearestNeighbor(List list) {
      if (list.size() <= 1) {
         return list;
      } else {
         ArrayList<Integer> list2 = new ArrayList(list);
         ArrayList list3 = new ArrayList(list.size());
         int n = (Integer)list2.remove(0);
         list3.add(n);

         while (!list2.isEmpty()) {
            int n2 = -1;
            double maxvalue = Double.MAX_VALUE;

            for (int n3 : list2) {
               double d = gridSlotDistance(n, n3);
               if (d < maxvalue) {
                  maxvalue = d;
                  n2 = n3;
               }
            }

            list2.remove(Integer.valueOf(n2));
            list3.add(n2);
            n = n2;
         }

         return list3;
      }
   }

   private static double gridSlotDistance(int n, int n2) {
      int n3 = (n - 1) % 3;
      int n4 = (n - 1) / 3;
      int n5 = (n2 - 1) % 3;
      int n6 = (n2 - 1) / 3;
      int n7 = n3 - n5;
      int n8 = n4 - n6;
      return Math.sqrt(n7 * n7 + n8 * n8);
   }

   private static CraftingRecipePlan toRecipePlan(C_55756098 shapedRecipes) {
      ArrayList list = new ArrayList();
      C_88708284[] recipeItems = shapedRecipes.getRecipeItems();
      int recipeWidth = shapedRecipes.getRecipeWidth();
      int n = recipeItems.length / recipeWidth;
      int n2 = (3 - recipeWidth) / 2;
      int n3 = (3 - n) / 2;

      for (int i = 0; i < recipeItems.length; i++) {
         if (recipeItems[i] != null) {
            int n6 = (i / recipeWidth + n3) * 3 + i % recipeWidth + n2 + 1;
            list.add(new RecipeIngredientSlot(n6, recipeItems[i].m_23235460()));
         }
      }

      return new CraftingRecipePlan(shapedRecipes.m_66362834(), list);
   }
}
