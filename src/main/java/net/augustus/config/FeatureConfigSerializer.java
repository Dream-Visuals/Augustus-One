package net.augustus.config;

import com.google.gson.JsonElement;
import net.augustus.utils.UnaryFunction;

public interface FeatureConfigSerializer {
   JsonElement serialize(UnaryFunction unaryFunction);

   boolean deserialize(JsonElement jsonElement, boolean flag, UnaryFunction unaryFunction);
}
