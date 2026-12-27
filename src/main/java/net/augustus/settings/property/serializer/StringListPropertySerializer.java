package net.augustus.settings.property.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonElement;
import java.util.List;
import net.augustus.settings.property.codec.JsonListPropertyCodec;

public final class StringListPropertySerializer implements JsonListPropertyCodec {
   @Override
   public void readElement(List list, JsonElement elem) {
      list.add(elem.getAsString());
   }

   public void writeStringElement(JsonArray array, String str) {
      array.add(new JsonPrimitive(str));
   }

   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeStringElement(array, (String)obj);
   }
}
