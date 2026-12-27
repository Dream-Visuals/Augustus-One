package net.augustus.config;

import com.google.gson.JsonObject;

public interface ModuleConfigCodec {
   JsonObject encodeConfig(String var1, String var2, boolean var3);

   String[] readHeaderInfo(JsonObject var1);

   void applyConfig(JsonObject var1);
}
