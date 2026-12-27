package net.augustus.settings.property;

import com.google.gson.JsonObject;
import java.util.List;
import net.augustus.config.NamedConfigComponent;
import net.augustus.utils.UnaryFunction;

public interface ConfigurableFeature extends NamedConfigComponent {
   List getProperties();

   void deserialize(ConfigSerializerProvider var1, JsonObject var2, boolean var3, UnaryFunction var4);

   void addProperty(ConfigProperty var1);

   JsonObject serialize(ConfigSerializerProvider var1, JsonObject var2, UnaryFunction var3);
}
