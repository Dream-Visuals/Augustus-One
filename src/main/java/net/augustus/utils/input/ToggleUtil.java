package net.augustus.utils.input;

import fr.augustusfabric.added.ScreenStatics;
import java.util.LinkedList;
import java.util.Queue;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.KeyInputSource;
import net.augustus.events.listeners.KeyListener;
import net.augustus.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class ToggleUtil {
   private static long lastFlushTime;
   private static final Queue PENDING_TOGGLES = new LinkedList();
   public static final int MOUSE_BUTTON_OFFSET = 10000;

   private static boolean isScreenBlockingInput() {
      C_85740840 currentScreen = Minecraft.m_20213497().f_70816363;
      return currentScreen != null && ScreenStatics.NO_TOGGLE_SCREENS.contains(currentScreen);
   }

   public static void flushPendingToggles() {
      lastFlushTime = System.currentTimeMillis();

      Runnable runnable;
      while ((runnable = (Runnable)PENDING_TOGGLES.poll()) != null) {
         runnable.run();
      }
   }

   public static void onMouseInput(boolean flag) {
      if (Minecraft.m_20213497().f_26407825 != null && Minecraft.m_20213497().f_28396371 != null) {
         int n = Mouse.getEventButton() + 10000;
         boolean eventButtonState = Mouse.getEventButtonState();
         handleBindInput(n, eventButtonState, flag);
         if (eventButtonState && n != 0 && !flag) {
            KeyListener.postKey(n, true, eventButtonState, KeyInputSource.TOGGLE_UTIL);
         }
      }
   }

   private static double getHoldThresholdMs() {
      long l = System.currentTimeMillis() - lastFlushTime;
      double value = ClientManagers.moduleManager.clickGui.dynamicKeyTime.getValue();
      if (l > value && value > 70.0) {
         value = l + 50L;
      }

      return value;
   }

   private static void handleBindInput(int n, boolean flag, boolean flag2) {
      double holdThresholdMs = getHoldThresholdMs();
      long currentTimeMs = System.currentTimeMillis();

      for (Module module : Augustus.getInstance().getModuleManager().getModules()) {
         if (n != 0 && module.getKeyCode() == n) {
            boolean flag3 = !flag
               && module.isToggled()
               && module.isToggledByKey()
               && (currentTimeMs - module.getLastToggleTimeMs() > holdThresholdMs || module.isKeyHoldMode());
            if (flag && !flag2 || flag3) {
               Queue<Runnable> queue = PENDING_TOGGLES;
               queue.add(() -> module.toggle());
            }

            if (!flag) {
               module.setToggledByKey(false);
            }
         }
      }
   }

   public static void onKeyboardInput(boolean flag) {
      if (Minecraft.m_20213497().f_26407825 != null && Minecraft.m_20213497().f_28396371 != null) {
         boolean eventKeyState = Keyboard.getEventKeyState();
         int eventKey = Keyboard.getEventKey();
         boolean flag2 = flag || isScreenBlockingInput();
         handleBindInput(eventKey, eventKeyState, flag2);
         if (eventKeyState && eventKey != 0 && !flag2) {
            KeyListener.postKey(eventKey, false, eventKeyState, KeyInputSource.TOGGLE_UTIL);
         }
      }
   }
}
