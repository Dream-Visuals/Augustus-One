package net.augustus.settings.property.codec;

import com.google.gson.JsonObject;

public interface JsonPropertyCodec {
   void write(String var1, Object var2, JsonObject var3);

   Object read(String var1, Object var2, JsonObject var3);
}
