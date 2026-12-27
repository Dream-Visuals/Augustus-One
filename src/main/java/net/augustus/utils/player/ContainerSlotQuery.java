package net.augustus.utils.player;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.augustus.utils.InventorySlotEntry;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public class ContainerSlotQuery {
   private int endSlot;
   private static final Predicate<InventorySlotEntry> NON_NULL_STACK = inventorySlotEntry3 -> inventorySlotEntry3.stack != null;
   private static final Predicate<InventorySlotEntry> EMPTY_SLOT = inventorySlotEntry -> inventorySlotEntry.stack == null;
   private int startSlot;
   private Predicate<InventorySlotEntry> slotPredicate;
   private static final Predicate<InventorySlotEntry> NON_EMPTY_STACK = inventorySlotEntry2 -> inventorySlotEntry2.stack != null
      && inventorySlotEntry2.stack.f_60602012 > 0;
   private final C_46053237 container;

   public boolean hasAnyNonEmpty() {
      return this.streamEntries().anyMatch(NON_EMPTY_STACK);
   }

   public ContainerSlotQuery nonEmpty() {
      this.slotPredicate = this.slotPredicate.and(NON_EMPTY_STACK);
      return this;
   }

   public boolean noneMatchStackAndSlot(BiPredicate biPredicate) {
      return this.streamEntries().noneMatch(inventorySlotEntry -> biPredicate.test(inventorySlotEntry.stack, inventorySlotEntry.slotIndex));
   }

   public boolean hasNoneOfItem(C_98888256 item) {
      return this.streamEntries().noneMatch(inventorySlotEntry -> inventorySlotEntry.stack != null && inventorySlotEntry.stack.m_23235460().equals(item));
   }

   public boolean allMatchItem(C_98888256 item) {
      return this.streamEntries().allMatch(inventorySlotEntry -> inventorySlotEntry.stack != null && inventorySlotEntry.stack.m_23235460().equals(item));
   }

   public ContainerSlotQuery fromSlot(int n) {
      this.startSlot = Math.max(0, n);
      return this;
   }

   public ContainerSlotQuery filterStackAndSlot(BiPredicate biPredicate) {
      Objects.requireNonNull(biPredicate, "filter");
      this.slotPredicate = this.slotPredicate.and(inventorySlotEntry -> biPredicate.test(inventorySlotEntry.stack, inventorySlotEntry.slotIndex));
      return this;
   }

   public boolean noneMatchItem(Predicate predicate) {
      return this.streamEntries()
         .noneMatch(inventorySlotEntry -> predicate.test(inventorySlotEntry.stack != null ? inventorySlotEntry.stack.m_23235460() : null));
   }

   public boolean anyMatchStackAndSlot(BiPredicate biPredicate) {
      return this.streamEntries().anyMatch(inventorySlotEntry -> biPredicate.test(inventorySlotEntry.stack, inventorySlotEntry.slotIndex));
   }

   private Stream<C_88708284> streamStacks() {
      return this.streamEntries().map(inventorySlotEntry -> inventorySlotEntry.stack);
   }

   public boolean hasNoEmptySlot() {
      return this.streamEntries().noneMatch(EMPTY_SLOT);
   }

   private IntStream streamSlotIndices() {
      return this.streamEntries().mapToInt(inventorySlotEntry -> inventorySlotEntry.slotIndex);
   }

   public boolean allMatchItemPredicate(Predicate predicate) {
      return this.streamEntries()
         .allMatch(inventorySlotEntry -> predicate.test(inventorySlotEntry.stack != null ? inventorySlotEntry.stack.m_23235460() : null));
   }

   public ContainerSlotQuery filterItem(Predicate predicate) {
      Objects.requireNonNull(predicate, "filter");
      this.slotPredicate = this.slotPredicate
         .and(inventorySlotEntry -> predicate.test(inventorySlotEntry.stack != null ? inventorySlotEntry.stack.m_23235460() : null));
      return this;
   }

   public Optional findFirstSlot() {
      return this.streamSlots().findFirst();
   }

   public Optional findFirstStack() {
      return this.streamStacks().findFirst();
   }

   public boolean hasAnyOfItem(C_98888256 item) {
      return this.streamEntries().anyMatch(inventorySlotEntry -> inventorySlotEntry.stack != null && inventorySlotEntry.stack.m_23235460().equals(item));
   }

   public ContainerSlotQuery emptyOnly() {
      this.slotPredicate = this.slotPredicate.and(EMPTY_SLOT);
      return this;
   }

   private Stream<InventorySlotEntry> streamEntries() {
      return IntStream.range(this.startSlot, this.endSlot).mapToObj(n -> {
         C_12356698 slot = this.container.m_89372629(n);
         C_88708284 stack = slot.m_96527510();
         return new InventorySlotEntry(n, slot, stack, null);
      }).filter(this.slotPredicate);
   }

   public boolean allNonEmpty() {
      return this.streamEntries().allMatch(NON_EMPTY_STACK);
   }

   public List<C_88708284> toStackList() {
      return this.streamStacks().collect(Collectors.toList());
   }

   public ContainerSlotQuery toSlot(int n) {
      this.endSlot = Math.min(n, this.container.f_84566804.size());
      return this;
   }

   public OptionalInt findFirstSlotIndex() {
      return this.streamSlotIndices().findFirst();
   }

   public ContainerSlotQuery nonEmptyOrNonNull(boolean flag) {
      this.slotPredicate = this.slotPredicate.and(flag ? NON_NULL_STACK : NON_EMPTY_STACK);
      return this;
   }

   public long count() {
      return this.streamEntries().count();
   }

   public static ContainerSlotQuery of(C_46053237 container2) {
      return new ContainerSlotQuery(container2);
   }

   public List<C_12356698> toSlotList() {
      return this.streamSlots().collect(Collectors.toList());
   }

   private ContainerSlotQuery(C_46053237 container2) {
      this.container = Objects.requireNonNull(container2, "container");
      this.startSlot = 0;
      this.endSlot = container2.f_84566804.size();
      this.slotPredicate = inventorySlotEntry -> true;
   }

   private Stream<C_12356698> streamSlots() {
      return this.streamEntries().map(inventorySlotEntry -> inventorySlotEntry.slot);
   }

   public boolean hasNoNonEmpty() {
      return this.streamEntries().noneMatch(NON_EMPTY_STACK);
   }

   public List<Integer> toSlotIndexList() {
      return this.streamSlotIndices().boxed().collect(Collectors.toList());
   }

   public boolean allEmpty() {
      return this.streamEntries().allMatch(EMPTY_SLOT);
   }

   public boolean allMatchStackAndSlot(BiPredicate biPredicate) {
      return this.streamEntries().allMatch(inventorySlotEntry -> biPredicate.test(inventorySlotEntry.stack, inventorySlotEntry.slotIndex));
   }

   public boolean anyMatchItem(Predicate predicate) {
      return this.streamEntries()
         .anyMatch(inventorySlotEntry -> predicate.test(inventorySlotEntry.stack != null ? inventorySlotEntry.stack.m_23235460() : null));
   }

   public boolean hasAnyEmptySlot() {
      return this.streamEntries().anyMatch(EMPTY_SLOT);
   }

   public ContainerSlotQuery filterItemExact(C_98888256 item) {
      Objects.requireNonNull(item, "filter");
      this.slotPredicate = this.slotPredicate.and(inventorySlotEntry -> inventorySlotEntry.stack != null && inventorySlotEntry.stack.m_23235460().equals(item));
      return this;
   }
}
