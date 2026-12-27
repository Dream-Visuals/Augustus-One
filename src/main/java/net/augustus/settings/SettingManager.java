package net.augustus.settings;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.augustus.events.listeners.AsyncTickListener;
import net.augustus.modules.misc.Dummy;

public class SettingManager {
   private final CopyOnWriteArrayList settings = new CopyOnWriteArrayList();

   public List<Setting> getSettings() {
      return this.settings;
   }

   public void registerSetting(Setting setting) {
      if (setting.getParentModule() != null && !(setting.getParentModule() instanceof Dummy)) {
         this.settings.add(setting);
      }
   }

   static {
      new Thread(() -> {
         while (true) {
            AsyncTickListener.postAsyncTick();

            try {
               Thread.sleep(1L);
            } catch (InterruptedException e) {
               throw new RuntimeException(e);
            }
         }
      }).start();
   }
}
