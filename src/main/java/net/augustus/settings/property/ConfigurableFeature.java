package net.augustus.settings.property;

import com.google.gson.JsonObject;
import java.util.List;
import net.augustus.config.NamedConfigComponent;
import net.augustus.utils.UnaryFunction;

public interface ConfigurableFeature extends NamedConfigComponent {
   List getProperties();

   void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject jsonObject, boolean flag, UnaryFunction unaryFunction);

   void addProperty(ConfigProperty configProperty);

   JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject jsonObject, UnaryFunction unaryFunction);
}
