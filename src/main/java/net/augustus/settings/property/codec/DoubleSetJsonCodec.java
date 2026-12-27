package net.augustus.settings.property.codec;

import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonElement;
import java.util.Set;
import net.augustus.settings.property.serializer.SetPropertySerializer;

public final class DoubleSetJsonCodec implements SetPropertySerializer {
   public void writeDoubleElement(JsonArray array, Double d) {
      array.add(new JsonPrimitive(d));
   }

   @Override
   public void readElement(Set set, JsonElement elem) {
      set.add(elem.getAsDouble());
   }

   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeDoubleElement(array, (Double)obj);
   }
}
