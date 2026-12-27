package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.BlockChangeListener;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;

public class EventBlockChange extends AbstractEvent<BlockChangeListener> {
   private C_32594356 blockPos;
   private C_15815210 blockState;
   private int y;
   public static final int ID = 55;
   private int z;
   private int x;

   public EventBlockChange(int n, int n2, int n3, C_15815210 state, C_32594356 pos) {
      this.x = n;
      this.y = n2;
      this.z = n3;
      this.blockState = state;
      this.blockPos = pos;
   }

   public int getY() {
      return this.y;
   }

   public int getX() {
      return this.x;
   }

   public C_32594356 getBlockPos() {
      return this.blockPos;
   }

   public void call(BlockChangeListener listener) {
      listener.onBlockChange(this);
   }

   public C_15815210 getBlockState() {
      return this.blockState;
   }

   public int getZ() {
      return this.z;
   }
}
