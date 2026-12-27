package net.augustus.modules.player.crafter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public class CraftingUpgradeCategory {
   private final List candidateItems = new ArrayList();
   private final Predicate itemFilter;
   private final Function itemScorer;

   public CraftingUpgradeCategory(Predicate predicate, Function function, C_98888256[] items) {
      this.itemFilter = predicate;
      this.itemScorer = function;
      this.candidateItems.addAll(Arrays.asList(items));
   }

   public Predicate getItemFilter() {
      return this.itemFilter;
   }

   public Function getItemScorer() {
      return this.itemScorer;
   }

   public List<C_98888256> getCandidateItems() {
      return Collections.unmodifiableList(this.candidateItems);
   }

   public boolean matches(C_88708284 stack) {
      return this.getItemFilter().test(stack);
   }

   public double score(C_88708284 stack) {
      return (Double)this.getItemScorer().apply(stack);
   }
}
