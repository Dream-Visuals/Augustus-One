package baritone.api.utils;

import java.awt.Color;
import java.lang.reflect.Type;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_98888256;

public enum SettingParser implements ISettingParser {
   DOUBLE(Double.class, Double::parseDouble),
   BOOLEAN(Boolean.class, Boolean::parseBoolean),
   INTEGER(Integer.class, Integer::parseInt),
   FLOAT(Float.class, Float::parseFloat),
   LONG(Long.class, Long::parseLong),
   STRING(String.class, String::new),
   ENUMFACING(C_28786548.class, C_28786548::m_73469088),
   COLOR(
      Color.class,
      str -> new Color(Integer.parseInt(str.split(",")[0]), Integer.parseInt(str.split(",")[1]), Integer.parseInt(str.split(",")[2])),
      color -> color.getRed() + "," + color.getGreen() + "," + color.getBlue()
   ),
   VEC3I(
      C_93816630.class,
      str -> new C_93816630(Integer.parseInt(str.split(",")[0]), Integer.parseInt(str.split(",")[1]), Integer.parseInt(str.split(",")[2])),
      vec -> vec.m_32364273() + "," + vec.m_62825721() + "," + vec.m_23514936()
   ),
   BLOCK(C_81592558.class, str -> BlockUtils.stringToBlockRequired(str.trim()), BlockUtils::blockToString),
   ITEM(C_98888256.class, str -> C_98888256.m_57542431(str.trim()), item -> C_98888256.f_01608225.m_55287479(item).toString());

   private final Class type;
   private final Function parser;
   private final Function toString;

   private <T> SettingParser(Class<T> clazz, Function<String, T> function) {
      this(clazz, function, Object::toString);
   }

   private <T> SettingParser(Class<T> clazz, Function<String, T> function, Function<T, String> function2) {
      this.type = clazz;
      this.parser = obj -> function.apply((String)obj);
      this.toString = obj2 -> function2.apply((T)obj2);
   }

   @Override
   public Object parse(SettingParserContext settingParserContext, String str) {
      Object obj = this.parser.apply(str);
      Objects.requireNonNull(obj);
      return obj;
   }

   private SettingParser() {
      this.type = null;
      this.parser = null;
      this.toString = null;
   }

   @Override
   public boolean accepts(Type type2) {
      return type2 instanceof Class && this.type.isAssignableFrom((Class<?>)type2);
   }

   @Override
   public String toString(SettingParserContext settingParserContext, Object obj) {
      return (String)this.toString.apply(obj);
   }

   public static SettingParser getParser(Type type2) {
      return Stream.of(values()).filter(settingParser -> settingParser.accepts(type2)).findFirst().orElse(null);
   }
}
