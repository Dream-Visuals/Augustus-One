package fr.augustusfabric.added;

import com.google.gson.JsonObject;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95231345.C_25179823;

public final class Text_SerializerStatics {
   public static JsonObject componentToJsonObject(C_95231345 component) {
      return (JsonObject)C_25179823.f_45441816.fromJson(C_25179823.m_84093798(component), JsonObject.class);
   }
}
