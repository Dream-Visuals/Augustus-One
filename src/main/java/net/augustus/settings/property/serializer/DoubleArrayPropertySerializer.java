package net.augustus.settings.property.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonElement;
import java.util.List;

public final class DoubleArrayPropertySerializer implements ArrayPropertySerializer {
   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeDoubleElement(array, (Double)obj);
   }

   public void writeDoubleElement(JsonArray array, Double d) {
      array.add(new JsonPrimitive(d));
   }

   @Override
   public void readElement(List list, JsonElement elem) {
      list.add(elem.getAsDouble());
   }
}
