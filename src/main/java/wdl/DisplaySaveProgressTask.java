package wdl;

import net.augustus.utils.interfaces.MC;
import wdl.gui.GuiWDLSaveProgress;

public final class DisplaySaveProgressTask implements Runnable {
   public final GuiWDLSaveProgress progressScreen;

   public DisplaySaveProgressTask(GuiWDLSaveProgress guiWDLSaveProgress) {
      this.progressScreen = guiWDLSaveProgress;
   }

   @Override
   public void run() {
      GuiWDLSaveProgress progressScreen2 = this.progressScreen;
      MC.mc.m_52715402(progressScreen2);
   }
}
