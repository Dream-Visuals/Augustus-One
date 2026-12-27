package baritone.api.utils;

import java.lang.reflect.Type;

public interface ISettingParser {
   boolean accepts(Type var1);

   Object parse(SettingParserContext var1, String var2);

   String toString(SettingParserContext var1, Object var2);
}
