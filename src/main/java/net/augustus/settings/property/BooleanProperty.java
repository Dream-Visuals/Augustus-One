package net.augustus.settings.property;

import com.google.gson.JsonObject;
import net.augustus.modules.FeatureBase;
import net.augustus.utils.UnaryFunction;

public class BooleanProperty extends AbstractConfigProperty {
   public BooleanProperty(FeatureBase featureBase2, String str, Boolean bool) {
      super(featureBase2, str, bool);
   }

   @Override
   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      this.applyValue(configSerializerProvider.getBooleanCodec().read(this.getName(), flag ? (Boolean)this.getDefaultValue() : (Boolean)this.getValue(), json));
   }

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      super.serialize(configSerializerProvider, json, unaryFunction);
      configSerializerProvider.getBooleanCodec().write(this.getName(), this.getValue(), json);
      return json;
   }

   public BooleanProperty(FeatureBase featureBase2, String str, Boolean bool, Boolean bool2) {
      super(featureBase2, str, bool, bool2);
   }
}
