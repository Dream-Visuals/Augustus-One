package net.augustus.settings.property;

import com.google.gson.JsonObject;
import java.util.Set;
import net.augustus.modules.FeatureBase;
import net.augustus.utils.UnaryFunction;

public class StringSetProperty extends AbstractConfigProperty {
   public StringSetProperty(FeatureBase featureBase2, String str, Set set, Set set2) {
      super(featureBase2, str, set, set2);
   }

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      super.serialize(configSerializerProvider, json, unaryFunction);
      configSerializerProvider.getStringSetCodec().writeSet(this.getName(), (Set)this.getValue(), json);
      return json;
   }

   public StringSetProperty(FeatureBase featureBase2, String str, Set set) {
      super(featureBase2, str, set);
   }

   @Override
   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      this.applyValue(configSerializerProvider.getStringSetCodec().readSet(this.getName(), flag ? (Set)this.getDefaultValue() : (Set)this.getValue(), json));
   }
}
