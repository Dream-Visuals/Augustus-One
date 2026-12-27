package net.augustus.settings.property;

import com.google.gson.JsonObject;
import net.augustus.config.NamedConfigComponent;
import net.augustus.modules.FeatureBase;
import net.augustus.utils.UnaryFunction;

public interface ConfigProperty extends NamedConfigComponent {
   FeatureBase getFeatureBase();

   void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject jsonObject, boolean flag, UnaryFunction unaryFunction);

   JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject jsonObject, UnaryFunction unaryFunction);

   void setFeatureBase(FeatureBase featureBase);
}
