package net.augustus.utils;

import net.augustus.modules.misc.RawMouseInput;
import net.augustus.utils.input.RawMouseInputThread;
import net.minecraft.client.Mouse;

public class RawMouseHelper extends Mouse {
   @Override
   public void lock() {
      super.lock();
      RawMouseInputThread.deltaX = 0;
      RawMouseInputThread.deltaY = 0;
   }

   @Override
   public void tick() {
      if (!RawMouseInput.isActive()) {
         super.tick();
         RawMouseInputThread.deltaX = 0;
         RawMouseInputThread.deltaY = 0;
      } else {
         this.x = RawMouseInputThread.deltaX;
         RawMouseInputThread.deltaX = 0;
         this.y = -RawMouseInputThread.deltaY;
         RawMouseInputThread.deltaY = 0;
      }
   }

   public void resetMouseDelta() {
      super.resetMouseDelta();
      RawMouseInputThread.deltaX = 0;
      RawMouseInputThread.deltaY = 0;
   }
}
