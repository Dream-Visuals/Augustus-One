package net.augustus.settings.property.codec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;

public interface JsonListPropertyCodec extends JsonPropertyCodec {
   @Override
   default void write(String str, Object obj, JsonObject json) {
      this.writeList(str, (List)obj, json);
   }

   default void collectElement(List list, JsonElement elem) {
      this.readElement(list, elem);
   }

   void writeElement(JsonArray jsonArray, Object obj);

   default void writeList(String str, List list, JsonObject json) {
      JsonArray array = new JsonArray();
      list.forEach(obj -> this.appendElement(array, obj));
      json.add(str, array);
   }

   void readElement(List list, JsonElement jsonElement);

   @Override
   default Object read(String str, Object obj, JsonObject json) {
      return this.readList(str, (List)obj, json);
   }

   default List readList(String str, List list, JsonObject json) {
      JsonElement elem = json.get(str);
      if (elem != null && elem.isJsonArray()) {
         list.clear();
         Iterable list2 = elem.getAsJsonArray();
         list2.forEach(obj -> this.collectElement(list, (JsonElement)obj));
         return list;
      } else {
         return list;
      }
   }

   default void appendElement(JsonArray array, Object obj) {
      this.writeElement(array, obj);
   }
}
