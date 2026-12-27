package net.augustus.config;

import com.google.gson.JsonElement;
import net.augustus.utils.UnaryFunction;

public interface FeatureConfigSerializer {
   JsonElement serialize(UnaryFunction var1);

   boolean deserialize(JsonElement var1, boolean var2, UnaryFunction var3);
}
