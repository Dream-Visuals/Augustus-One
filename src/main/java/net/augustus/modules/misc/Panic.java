package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.PanicCategoryOption;

public class Panic extends Module implements TickListener {
   public final MultiOptionSetting categoriesToDisable = (MultiOptionSetting)new MultiOptionSetting(this, "CategoriesToDisable", PanicCategoryOption.values())
      .markVisualOnly();
   public boolean pendingDisable = false;

   public Panic() {
      super("Panic", "Panik", new Color(145, 34, 224), Categorys.MISC);
   }

   @Override
   public void onEnable() {
      this.pendingDisable = true;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onLateTick() {
      if (this.pendingDisable) {
         for (Module module : (Iterable<Module>)(Iterable)ClientManagers.moduleManager.getModules()) {
            if (module.isToggled()) {
               for (PanicCategoryOption panicCategoryOption : PanicCategoryOption.values()) {
                  if (PanicCategoryOption.getCategory(panicCategoryOption).equals(module.getCategorys())
                     && PanicCategoryOption.isOptionSelected(panicCategoryOption)) {
                     module.setToggled(false, false);
                  }
               }
            }
         }

         ClientManagers.moduleManager.sortModules();
      }

      this.setToggled(false);
      this.pendingDisable = false;
   }
}
