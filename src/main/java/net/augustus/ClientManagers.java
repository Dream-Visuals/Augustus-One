package net.augustus;

import net.augustus.modules.ModuleManager;
import net.augustus.modules.ModuleRegistry;
import net.augustus.settings.SettingManager;
import net.augustus.utils.rotation.RotationController;

public class ClientManagers {
   public static ModuleManager moduleManager = Augustus.getInstance().getModuleManager();
   public static ModuleRegistry moduleRegistry = Augustus.getInstance().getModuleRegistry();
   public static SettingManager settingManager = Augustus.getInstance().getSettingManager();
   public static RotationController rotationController = Augustus.getInstance().getRotationController();

   public static void init() {
      rotationController = Augustus.getInstance().getRotationController();
      settingManager = Augustus.getInstance().getSettingManager();
      moduleManager = Augustus.getInstance().getModuleManager();
      moduleRegistry = Augustus.getInstance().getModuleRegistry();
   }
}
