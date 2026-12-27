package wdl;

import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.ListMultimap;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_47749898.C_56863378;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wdl.api.IWDLMessageType;

public class WDLMessages {
   private static Logger logger = LogManager.getLogger();
   public static boolean enableAllMessages = true;
   private static List<MessageRegistration> registrations = new ArrayList();

   public static void chatMessage(IWDLMessageType wdlMessageType, C_95231345 component) {
      String str = C_38554624.m_54126296("wdl.messages.tooltip", new Object[]{wdlMessageType.getDisplayName()}).replace("\r", "");
      C_69136080 chatComponentText = new C_69136080(str);
      C_69136080 chatComponentText2 = new C_69136080("");
      C_69136080 chatComponentText3 = new C_69136080("[WorldDL]");
      chatComponentText3.m_07293437().m_28212849(wdlMessageType.getTitleColor());
      chatComponentText3.m_07293437().m_34059425(new C_47749898(C_56863378.f_02587035, chatComponentText));
      C_69136080 chatComponentText4 = new C_69136080(" ");
      chatComponentText4.m_07293437().m_28212849(wdlMessageType.getTextColor());
      chatComponentText4.m_17670681(component);
      chatComponentText2.m_17670681(chatComponentText3);
      chatComponentText2.m_17670681(chatComponentText4);

      try {
         if (isEnabled(wdlMessageType)) {
            Minecraft.m_20213497().ingameGUI.m_20387035().m_01836522(chatComponentText2);
         } else {
            logger.info(chatComponentText2.m_30058393());
         }
      } catch (Throwable e) {
      }
   }

   public static ListMultimap getTypes() {
      LinkedListMultimap linkedListMultimap = LinkedListMultimap.create();

      for (MessageRegistration messageRegistration : registrations) {
         linkedListMultimap.put(messageRegistration.category, messageRegistration.type);
      }

      return ImmutableListMultimap.copyOf(linkedListMultimap);
   }

   private static MessageRegistration getRegistration(String str) {
      for (MessageRegistration messageRegistration : registrations) {
         if (messageRegistration.name.equals(str)) {
            return messageRegistration;
         }
      }

      return null;
   }

   public static void resetEnabledToDefaults() {
      WDL.baseProps.setProperty("Messages.enableAll", "true");
      enableAllMessages = WDL.globalProps.getProperty("Messages.enableAll", "true").equals("true");

      for (MessageRegistration messageRegistration : registrations) {
         WDL.baseProps
            .setProperty(
               "MessageGroup." + messageRegistration.category.internalName,
               WDL.globalProps.getProperty("MessageGroup." + messageRegistration.category.internalName, "true")
            );
         WDL.baseProps.setProperty("Messages." + messageRegistration.name, WDL.globalProps.getProperty("Messages." + messageRegistration.name));
      }
   }

   public static void chatMessageTranslated(IWDLMessageType wdlMessageType, String str, Object[] array) {
      ArrayList list = new ArrayList();

      for (int i = 0; i < array.length; i++) {
         if (array[i] instanceof C_42232651) {
            C_42232651 entity = (C_42232651)array[i];
            String entityType = EntityUtils.getEntityType(entity);
            C_47749898 hoverEvent = null;
            String str2 = null;

            try {
               hoverEvent = entity.m_33641726().m_07293437().m_57419225();
               if (entity.m_48744697()) {
                  str2 = entity.m_76362430();
               }
            } catch (Exception e) {
            }

            Object obj;
            if (str2 != null) {
               obj = new C_52592795("wdl.messages.entityTypeAndCustomName", new Object[]{entityType, str2});
            } else {
               obj = new C_69136080(entityType);
            }

            ((C_95231345)obj).m_37197707(((C_95231345)obj).m_07293437().m_34059425(hoverEvent));
            array[i] = obj;
         } else if (array[i] instanceof Throwable) {
            Throwable t = (Throwable)array[i];
            C_69136080 chatComponentText = new C_69136080(t.toString());
            StringWriter stringWriter = new StringWriter();
            t.printStackTrace(new PrintWriter(stringWriter));
            String str3 = stringWriter.toString();
            str3 = str3.replace("\r", "").replace("\t", "    ");
            C_47749898 hoverEvent2 = new C_47749898(C_56863378.f_02587035, new C_69136080(str3));
            chatComponentText.m_37197707(chatComponentText.m_07293437().m_34059425(hoverEvent2));
            logger.warn(t);
            array[i] = chatComponentText;
            list.add(t);
         }
      }

      chatMessage(wdlMessageType, new C_52592795(str, array));

      for (int j = 0; j < list.size(); j++) {
         logger.warn("Exception #" + (j + 1) + ": ", (Throwable)list.get(j));
      }
   }

   public static void toggleEnabled(IWDLMessageType wdlMessageType) {
      MessageRegistration registration2 = getRegistration2(wdlMessageType);
      if (registration2 != null) {
         WDL.baseProps.setProperty("Messages." + registration2.name, Boolean.toString(!isEnabled(wdlMessageType)));
      }
   }

   private static MessageRegistration getRegistration2(IWDLMessageType wdlMessageType) {
      for (MessageRegistration messageRegistration : registrations) {
         if (messageRegistration.type.equals(wdlMessageType)) {
            return messageRegistration;
         }
      }

      return null;
   }

   public static void chatMessage2(IWDLMessageType wdlMessageType, String str) {
      chatMessage(wdlMessageType, new C_69136080(str));
   }

   public static void toggleGroupEnabled(MessageTypeCategory messageTypeCategory) {
      WDL.baseProps.setProperty("MessageGroup." + messageTypeCategory.internalName, Boolean.toString(!isGroupEnabled(messageTypeCategory)));
   }

   public static boolean isGroupEnabled(MessageTypeCategory messageTypeCategory) {
      return !enableAllMessages ? false : WDL.baseProps.getProperty("MessageGroup." + messageTypeCategory.internalName, "true").equals("true");
   }

   public static boolean isEnabled(IWDLMessageType wdlMessageType) {
      if (wdlMessageType == null) {
         return false;
      } else if (!enableAllMessages) {
         return false;
      } else {
         MessageRegistration registration2 = getRegistration2(wdlMessageType);
         if (registration2 == null) {
            return false;
         } else if (!isGroupEnabled(registration2.category)) {
            return false;
         } else {
            if (!WDL.baseProps.containsKey("Messages." + registration2.name)) {
               if (WDL.baseProps.containsKey("Debug." + registration2.name)) {
                  WDL.baseProps.put("Messages." + registration2.name, WDL.baseProps.remove("Debug." + registration2.name));
               } else {
                  WDL.baseProps.setProperty("Messages." + registration2.name, Boolean.toString(registration2.type.isEnabledByDefault()));
               }
            }

            return WDL.baseProps.getProperty("Messages." + registration2.name).equals("true");
         }
      }
   }

   public static void registerMessage(String str, IWDLMessageType wdlMessageType, MessageTypeCategory messageTypeCategory) {
      registrations.add(new MessageRegistration(str, wdlMessageType, messageTypeCategory));
      WDL.defaultProps.setProperty("Messages." + str, Boolean.toString(wdlMessageType.isEnabledByDefault()));
      WDL.defaultProps.setProperty("MessageGroup." + messageTypeCategory.internalName, "true");
   }

   public static void onNewServer() {
      if (!WDL.baseProps.containsKey("Messages.enableAll")) {
         if (WDL.baseProps.containsKey("Debug.globalDebugEnabled")) {
            WDL.baseProps.put("Messages.enableAll", WDL.baseProps.remove("Debug.globalDebugEnabled"));
         } else {
            WDL.baseProps.setProperty("Messages.enableAll", WDL.globalProps.getProperty("Messages.enableAll", "true"));
         }
      }

      enableAllMessages = WDL.baseProps.getProperty("Messages.enableAll").equals("true");
   }
}
