package net.augustus.utils;

import net.augustus.modules.misc.RawMouseInput;
import net.augustus.utils.input.RawMouseInputThread;
import net.minecraft.unmapped.C_49760106;

public class RawMouseHelper extends C_49760106 {
   public void m_40457858() {
      super.m_40457858();
      RawMouseInputThread.deltaX = 0;
      RawMouseInputThread.deltaY = 0;
   }

   public void m_33715851() {
      if (!RawMouseInput.isActive()) {
         super.m_33715851();
         RawMouseInputThread.deltaX = 0;
         RawMouseInputThread.deltaY = 0;
      } else {
         this.f_95796491 = RawMouseInputThread.deltaX;
         RawMouseInputThread.deltaX = 0;
         this.f_78011092 = -RawMouseInputThread.deltaY;
         RawMouseInputThread.deltaY = 0;
      }
   }

   public void resetMouseDelta() {
      super.resetMouseDelta();
      RawMouseInputThread.deltaX = 0;
      RawMouseInputThread.deltaY = 0;
   }
}
