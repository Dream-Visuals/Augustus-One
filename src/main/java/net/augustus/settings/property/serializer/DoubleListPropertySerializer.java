package net.augustus.settings.property.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonElement;
import java.util.List;
import net.augustus.settings.property.codec.JsonListPropertyCodec;

public final class DoubleListPropertySerializer implements JsonListPropertyCodec {
   public void writeDoubleElement(JsonArray array, Double d) {
      array.add(new JsonPrimitive(d));
   }

   @Override
   public void readElement(List list, JsonElement elem) {
      list.add(elem.getAsDouble());
   }

   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeDoubleElement(array, (Double)obj);
   }
}
