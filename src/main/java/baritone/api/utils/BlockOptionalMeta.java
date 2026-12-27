package baritone.api.utils;

import com.google.common.collect.ImmutableSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.AbstractLogBlock.LogAxis;
import net.minecraft.block.BedBlock.Part;
import net.minecraft.block.DoorBlock.Hinge;
import net.minecraft.block.LeverBlock.Facing;
import net.minecraft.block.QuartzBlock.Variant;
import net.minecraft.block.StairsBlock.Half;
import net.minecraft.block.StairsBlock.Shape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;

public final class BlockOptionalMeta {
   private final Block block;
   private final int meta;
   private final boolean noMeta;
   private final Set blockstates;
   private final ImmutableSet stateHashes;
   private final ImmutableSet stackHashes;
   private static final Pattern pattern = Pattern.compile("^(.+?)(?::(\\d+))?$");
   private static final Map normalizations;

   public BlockOptionalMeta(Block block2) {
      this(block2, null);
   }

   public Set getStackHashes() {
      return this.stackHashes;
   }

   public static Comparable castToValue(Property property, Object obj) {
      return (Comparable)obj;
   }

   private static ImmutableSet getStateHashes(Set set) {
      return ImmutableSet.copyOf(set.stream().map(Object::hashCode).toArray(x$0 -> new Integer[x$0]));
   }

   private static ImmutableSet getStackHashes(Set set) {
      return ImmutableSet.copyOf(
         set.stream()
            .map(
               obj -> new ItemStack(
                  ((BlockState)obj).getBlock().getDropItem((BlockState)obj, new Random(), 0), ((BlockState)obj).getBlock().getDropItemMetadata((BlockState)obj)
               )
            )
            .map(obj2 -> ((ItemStack)obj2).getCachedItemHash())
            .toArray(x$0 -> new Integer[x$0])
      );
   }

   public Block getBlock() {
      return this.block;
   }

   public Integer getMeta() {
      return this.noMeta ? null : this.meta;
   }

   public BlockOptionalMeta(String str) {
      Matcher matcher = pattern.matcher(str);
      if (!matcher.find()) {
         throw new IllegalArgumentException("invalid block selector");
      }

      MatchResult matchResult = matcher.toMatchResult();
      this.noMeta = matchResult.group(2) == null;
      Identifier location = new Identifier(matchResult.group(1));
      if (!Block.REGISTRY.containsKey(location)) {
         throw new IllegalArgumentException("Invalid block ID");
      }

      this.block = (Block)Block.REGISTRY.get(location);
      this.meta = this.noMeta ? 0 : Integer.parseInt(matchResult.group(2));
      this.blockstates = getStates(this.block, this.getMeta());
      this.stateHashes = getStateHashes(this.blockstates);
      this.stackHashes = getStackHashes(this.blockstates);
   }

   public static Property castToIProperty(Object obj) {
      return (Property)obj;
   }

   public static BlockState normalize(BlockState state) {
      BlockState state2 = state;

      for (Property property : (Iterable<Property>)(Iterable)state.values().keySet()) {
         Class valueClass = property.getType();
         if (normalizations.containsKey(property)) {
            try {
               state2 = state2.set(castToIProperty(property), castToValue(property, normalizations.get(property)));
            } catch (IllegalArgumentException var6) {
            }
         } else if (normalizations.containsKey(state.get(property))) {
            try {
               state2 = state2.set(castToIProperty(property), castToValue(property, normalizations.get(state.get(property))));
            } catch (IllegalArgumentException var8) {
            }
         } else if (normalizations.containsKey(valueClass)) {
            try {
               state2 = state2.set(castToIProperty(property), castToValue(property, normalizations.get(valueClass)));
            } catch (IllegalArgumentException var7) {
            }
         }
      }

      return state2;
   }

   public BlockState getAnyBlockState() {
      return this.blockstates.size() > 0 ? (BlockState)this.blockstates.iterator().next() : null;
   }

   private static Set getStates(Block block2, Integer num) {
      return (Set)block2.stateDefinition().all().stream().filter(obj -> num == null || stateMeta((BlockState)obj) == num).collect(Collectors.toSet());
   }

   public boolean matches3(BlockState state) {
      return state.getBlock() == this.block && this.stateHashes.contains(state.hashCode());
   }

   public boolean matches(Block block2) {
      return block2 == this.block;
   }

   public static BlockState blockStateFromStack(ItemStack stack) {
      return Block.byItem(stack.getItem()).getStateFromMetadata(stack.getMetadata());
   }

   @Override
   public String toString() {
      return String.format("BlockOptionalMeta{block=%s,meta=%s}", this.block, this.getMeta());
   }

   public boolean matches2(ItemStack stack) {
      int cachedItemHash = stack.getCachedItemHash();
      if (this.noMeta) {
         cachedItemHash -= stack.getDamage();
      }

      return this.stackHashes.contains(cachedItemHash);
   }

   public BlockOptionalMeta(Block block2, Integer num) {
      this.block = block2;
      this.noMeta = num == null;
      this.meta = this.noMeta ? 0 : num;
      this.blockstates = getStates(block2, num);
      this.stateHashes = getStateHashes(this.blockstates);
      this.stackHashes = getStackHashes(this.blockstates);
   }

   public static int stateMeta(BlockState state) {
      return state.getBlock().getMetadataFromState(normalize(state));
   }

   static {
      HashMap map = new HashMap();
      Consumer consumer = obj -> map.put(obj.getClass(), obj);
      consumer.accept(Direction.NORTH);
      consumer.accept(Axis.Y);
      consumer.accept(LogAxis.Y);
      consumer.accept(Half.BOTTOM);
      consumer.accept(Shape.STRAIGHT);
      consumer.accept(Facing.DOWN_X);
      consumer.accept(net.minecraft.block.DoublePlantBlock.Half.LOWER);
      consumer.accept(net.minecraft.block.SlabBlock.Half.BOTTOM);
      consumer.accept(net.minecraft.block.DoorBlock.Half.LOWER);
      consumer.accept(Hinge.LEFT);
      consumer.accept(Part.HEAD);
      consumer.accept(net.minecraft.block.AbstractRailBlock.Shape.NORTH_SOUTH);
      consumer.accept(net.minecraft.block.TrapdoorBlock.Half.BOTTOM);
      map.put(BannerBlock.ROTATION, 0);
      map.put(BedBlock.OCCUPIED, false);
      map.put(BrewingStandBlock.HAS_BOTTLE[0], false);
      map.put(BrewingStandBlock.HAS_BOTTLE[1], false);
      map.put(BrewingStandBlock.HAS_BOTTLE[2], false);
      map.put(ButtonBlock.POWERED, false);
      map.put(DirtBlock.SNOWY, false);
      map.put(DoorBlock.OPEN, false);
      map.put(DoorBlock.POWERED, false);
      map.put(FenceBlock.NORTH, false);
      map.put(FenceBlock.EAST, false);
      map.put(FenceBlock.WEST, false);
      map.put(FenceBlock.SOUTH, false);
      map.put(FireBlock.AGE, 0);
      map.put(FireBlock.NORTH, false);
      map.put(FireBlock.EAST, false);
      map.put(FireBlock.SOUTH, false);
      map.put(FireBlock.WEST, false);
      map.put(FireBlock.UPPER, false);
      map.put(GrassBlock.SNOWY, false);
      map.put(AbstractLeavesBlock.CHECK_DECAY, false);
      map.put(PaneBlock.NORTH, false);
      map.put(PaneBlock.EAST, false);
      map.put(PaneBlock.WEST, false);
      map.put(PaneBlock.SOUTH, false);
      map.put(Variant.LINES_X, Variant.LINES_Y);
      map.put(Variant.LINES_Z, Variant.LINES_Y);
      map.put(RedstoneWireBlock.NORTH, false);
      map.put(RedstoneWireBlock.EAST, false);
      map.put(RedstoneWireBlock.SOUTH, false);
      map.put(RedstoneWireBlock.WEST, false);
      map.put(SaplingBlock.STAGE, 0);
      map.put(SkullBlock.NODROP, false);
      map.put(StandingSignBlock.ROTATION, 0);
      map.put(StemBlock.AGE, 0);
      map.put(TripwireBlock.NORTH, false);
      map.put(TripwireBlock.EAST, false);
      map.put(TripwireBlock.WEST, false);
      map.put(TripwireBlock.SOUTH, false);
      map.put(VineBlock.NORTH, false);
      map.put(VineBlock.EAST, false);
      map.put(VineBlock.SOUTH, false);
      map.put(VineBlock.WEST, false);
      map.put(VineBlock.UP, false);
      map.put(WallBlock.UP, false);
      map.put(WallBlock.NORTH, false);
      map.put(WallBlock.EAST, false);
      map.put(WallBlock.WEST, false);
      map.put(WallBlock.SOUTH, false);
      normalizations = Collections.unmodifiableMap(map);
   }
}
