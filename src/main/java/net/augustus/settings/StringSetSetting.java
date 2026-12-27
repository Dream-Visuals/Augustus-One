package net.augustus.settings;

import java.util.HashSet;
import java.util.Set;
import net.augustus.modules.Module;
import net.augustus.settings.property.StringSetProperty;

public class StringSetSetting extends AbstractSetSetting {
   private final StringSetProperty setProperty = new StringSetProperty(this, "S", new HashSet());

   @Override
   public Set getSet() {
      return (Set)this.setProperty.getValue();
   }

   public StringSetSetting(Module module, String str) {
      super(module, str);
   }

   @Override
   public void resetToDefault() {
      this.setProperty.resetToDefault();
   }

   @Override
   public void setSet(Set set) {
      this.setProperty.setValue(set);
   }

   public StringSetSetting(Module module, String str, Set set) {
      super(module, str);
      this.setSet(set);
      this.setProperty.setDefaultValue(set);
   }
}
