package net.augustus.utils;

import com.viaversion.viaversion.libs.mcstructs.text.TextComponent;
import com.viaversion.viaversion.libs.mcstructs.text.serializer.TextComponentSerializer;
import com.viaversion.viaversion.libs.mcstructs.text.stringformat.StringFormat;
import com.viaversion.viaversion.libs.mcstructs.text.stringformat.handling.ColorHandling;
import com.viaversion.viaversion.libs.mcstructs.text.stringformat.handling.DeserializerUnknownHandling;
import fr.augustusfabric.added.PacketUtilsStatics;
import net.augustus.Augustus;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95231345.C_25179823;

public class ChatUtil implements MC {
   private static void printRawChat(String str) {
      if (mc != null && mc.f_28396371 != null && mc.f_26407825 != null && mc.ingameGUI != null && mc.ingameGUI.m_20387035() != null) {
         C_95231345 component = parseChatComponent(str);
         if (Minecraft.m_20213497().m_33616981()) {
            mc.ingameGUI.m_20387035().m_01836522(component);
         } else {
            PacketUtilsStatics.runOnMainThreadImmediate(() -> mc.ingameGUI.m_20387035().m_01836522(component));
         }
      }
   }

   public static void sendPrefixedChat(String prefix, String message) {
      printRawChat("§6[§9" + prefix + "§6] §7" + message);
   }

   public static String sendFormattedChat(String prefix, String message) {
      String str3 = "§6[§9" + prefix + "§6] §r" + message;
      printRawChat(str3);
      return str3;
   }

   public static C_95231345 parseChatComponent(String str) {
      TextComponent textComponent = StringFormat.vanilla().fromString(str, ColorHandling.RESET, DeserializerUnknownHandling.WHITE);
      return C_25179823.m_70186969(TextComponentSerializer.V1_8.serialize(textComponent));
   }

   public static void sendChat(String message) {
      sendPrefixedChat(Augustus.getInstance().getName(), message);
   }

   public static void sendChat(Object obj) {
      sendChat(obj + "");
   }

   public static void sendChat(float f) {
      sendChat(f + "");
   }

   public static void sendChat(double d) {
      sendChat(d + "");
   }
}
