package net.augustus.settings.property;

import com.google.gson.JsonObject;
import java.util.List;
import net.augustus.modules.FeatureBase;
import net.augustus.utils.UnaryFunction;

public class FloatListProperty extends AbstractConfigProperty {
   public FloatListProperty(FeatureBase featureBase2, String str, List list, List list2) {
      super(featureBase2, str, list, list2);
   }

   @Override
   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      this.applyValue(configSerializerProvider.getFloatListCodec().readList(this.getName(), flag ? (List)this.getDefaultValue() : (List)this.getValue(), json));
   }

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      super.serialize(configSerializerProvider, json, unaryFunction);
      configSerializerProvider.getFloatListCodec().writeList(this.getName(), (List)this.getValue(), json);
      return json;
   }

   public FloatListProperty(FeatureBase featureBase2, String str, List list) {
      super(featureBase2, str, list);
   }
}
