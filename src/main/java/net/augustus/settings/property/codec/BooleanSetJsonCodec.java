package net.augustus.settings.property.codec;

import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonElement;
import java.util.Set;
import net.augustus.settings.property.serializer.SetPropertySerializer;

public final class BooleanSetJsonCodec implements SetPropertySerializer {
   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeBooleanElement(array, (Boolean)obj);
   }

   public void writeBooleanElement(JsonArray array, Boolean bool) {
      array.add(new JsonPrimitive(bool));
   }

   @Override
   public void readElement(Set set, JsonElement elem) {
      set.add(elem.getAsBoolean());
   }
}
