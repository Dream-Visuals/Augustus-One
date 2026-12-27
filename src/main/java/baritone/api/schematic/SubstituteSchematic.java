package baritone.api.schematic;

import com.google.common.collect.ImmutableSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;

public class SubstituteSchematic extends AbstractSchematic {
   private final ISchematic schematic;
   private final Map substitutions;
   private final Map<C_15815210, Map<C_81592558, C_15815210>> blockStateCache = new HashMap();

   public SubstituteSchematic(ISchematic schematic2, Map map) {
      super(schematic2.widthX(), schematic2.heightY(), schematic2.lengthZ());
      this.schematic = schematic2;
      this.substitutions = map;
   }

   private C_15815210 withBlock(C_15815210 state, C_81592558 block) {
      if (this.blockStateCache.containsKey(state) && ((Map)this.blockStateCache.get(state)).containsKey(block)) {
         return (C_15815210)((Map)this.blockStateCache.get(state)).get(block);
      } else {
         ImmutableSet<C_35946071> keys = state.m_74675380().keySet();
         C_15815210 defaultState = block.m_52891069();

         for (C_35946071 property : keys) {
            try {
               defaultState = this.copySingleProp(state, defaultState, property);
            } catch (IllegalArgumentException e) {
            }
         }

         this.blockStateCache.computeIfAbsent(state, obj -> new HashMap<>()).put(block, defaultState);
         return defaultState;
      }
   }

   @Override
   public C_15815210 desiredState(int n, int n2, int n3, C_15815210 state, List<C_15815210> list) {
      C_15815210 state2 = this.schematic.desiredState(n, n2, n3, state, list);
      C_81592558 block = state2.m_41958956();
      if (!this.substitutions.containsKey(block)) {
         return state2;
      } else {
         List<C_81592558> list2 = (List)this.substitutions.get(block);
         if (list2.contains(state.m_41958956()) && !(state.m_41958956() instanceof C_63816781)) {
            return this.withBlock(state2, state.m_41958956());
         } else {
            for (C_81592558 block2 : list2) {
               if (block2 instanceof C_63816781) {
                  return state.m_41958956() instanceof C_63816781 ? state : C_53524147.f_11276734.m_52891069();
               }

               for (C_15815210 state3 : list) {
                  if (block2.equals(state3.m_41958956())) {
                     return this.withBlock(state2, state3.m_41958956());
                  }
               }
            }

            return ((C_81592558)list2.get(0)).m_52891069();
         }
      }
   }

   private C_15815210 copySingleProp(C_15815210 state, C_15815210 state2, C_35946071 property) {
      return state2.m_58033855(property, state.m_55588988(property));
   }

   @Override
   public boolean inSchematic(int n, int n2, int n3, C_15815210 state) {
      return this.schematic.inSchematic(n, n2, n3, state);
   }
}
