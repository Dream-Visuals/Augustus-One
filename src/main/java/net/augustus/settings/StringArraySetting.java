package net.augustus.settings;

import net.augustus.modules.Module;
import net.augustus.settings.property.StringArrayProperty;

public class StringArraySetting extends AbstractArraySetting {
   private final StringArrayProperty a = new StringArrayProperty(this, "A", new String[0]);

   @Override
   public Object[] getValues() {
      return this.getStringValues();
   }

   @Override
   public void resetToDefault() {
      this.a.resetToDefault();
   }

   public void setStringValues(String[] stringValues) {
      this.a.setValue(stringValues);
   }

   @Override
   public void setValues(Object[] array) {
      this.setStringValues((String[])array);
   }

   public StringArraySetting(Module module, String str) {
      super(module, str);
   }

   public StringArraySetting(Module module, String str, String[] strings) {
      super(module, str);
      this.setStringValues(strings);
      this.a.setDefaultValue(strings);
   }

   public String[] getStringValues() {
      return (String[])this.a.getValue();
   }
}
