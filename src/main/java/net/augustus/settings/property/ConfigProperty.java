package net.augustus.settings.property;

import com.google.gson.JsonObject;
import net.augustus.config.NamedConfigComponent;
import net.augustus.modules.FeatureBase;
import net.augustus.utils.UnaryFunction;

public interface ConfigProperty extends NamedConfigComponent {
   FeatureBase getFeatureBase();

   void deserialize(ConfigSerializerProvider var1, JsonObject var2, boolean var3, UnaryFunction var4);

   JsonObject serialize(ConfigSerializerProvider var1, JsonObject var2, UnaryFunction var3);

   void setFeatureBase(FeatureBase var1);
}
