package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RenderBlockListener;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;

public class EventRenderBlock extends AbstractEvent<RenderBlockListener> {
   private C_32594356 mutablePos;
   private C_15815210 blockState;
   public static final int ID = 30;
   private C_32594356 cachedBlockPos;

   public static C_15815210 setBlockState(EventRenderBlock event, C_15815210 state) {
      return event.blockState = state;
   }

   public static C_32594356 setMutablePos(EventRenderBlock event, C_32594356 blockPosM) {
      return event.mutablePos = blockPosM;
   }

   public void call(RenderBlockListener listener) {
      listener.onRenderBlock(this);
   }

   public C_15815210 getBlockState() {
      return this.blockState;
   }

   public static C_32594356 setCachedBlockPos(EventRenderBlock event, C_32594356 pos) {
      return event.cachedBlockPos = pos;
   }

   public C_32594356 getMutablePos() {
      return this.mutablePos;
   }

   public EventRenderBlock(C_32594356 blockPosM, C_15815210 state) {
      this.mutablePos = blockPosM;
      this.cachedBlockPos = null;
      this.blockState = state;
   }

   public C_32594356 getImmutableBlockPos() {
      return this.cachedBlockPos != null
         ? this.cachedBlockPos
         : (this.cachedBlockPos = new C_32594356(this.mutablePos.m_32364273(), this.mutablePos.m_62825721(), this.mutablePos.m_23514936()));
   }
}
