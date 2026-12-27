package baritone.api.schematic;

import com.google.common.collect.ImmutableSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;

public class SubstituteSchematic extends AbstractSchematic {
   private final ISchematic schematic;
   private final Map substitutions;
   private final Map blockStateCache = new HashMap();

   public SubstituteSchematic(ISchematic schematic2, Map map) {
      super(schematic2.widthX(), schematic2.heightY(), schematic2.lengthZ());
      this.schematic = schematic2;
      this.substitutions = map;
   }

   private BlockState withBlock(BlockState state, Block block) {
      if (this.blockStateCache.containsKey(state) && ((Map)this.blockStateCache.get(state)).containsKey(block)) {
         return (BlockState)((Map)this.blockStateCache.get(state)).get(block);
      }

      ImmutableSet keys = state.values().keySet();
      BlockState defaultState = block.defaultState();

      for (Property property : (Iterable<Property>)(Iterable)keys) {
         try {
            defaultState = this.copySingleProp(state, defaultState, property);
         } catch (IllegalArgumentException var8) {
         }
      }

      ((java.util.Map)this.blockStateCache.computeIfAbsent(state, obj -> new HashMap<>())).put(block, defaultState);
      return defaultState;
   }

   @Override
   public BlockState desiredState(int n, int n2, int n3, BlockState state, List list) {
      BlockState state2 = this.schematic.desiredState(n, n2, n3, state, list);
      Block block = state2.getBlock();
      if (!this.substitutions.containsKey(block)) {
         return state2;
      }

      List list2 = (List)this.substitutions.get(block);
      if (list2.contains(state.getBlock()) && !(state.getBlock() instanceof AirBlock)) {
         return this.withBlock(state2, state.getBlock());
      }

      for (Block block2 : (Iterable<Block>)(Iterable)list2) {
         if (block2 instanceof AirBlock) {
            return state.getBlock() instanceof AirBlock ? state : Blocks.AIR.defaultState();
         }

         for (BlockState state3 : (Iterable<BlockState>)(Iterable)list) {
            if (block2.equals(state3.getBlock())) {
               return this.withBlock(state2, state3.getBlock());
            }
         }
      }

      return ((Block)list2.get(0)).defaultState();
   }

   private BlockState copySingleProp(BlockState state, BlockState state2, Property property) {
      return state2.set(property, state.get(property));
   }

   @Override
   public boolean inSchematic(int n, int n2, int n3, BlockState state) {
      return this.schematic.inSchematic(n, n2, n3, state);
   }
}
