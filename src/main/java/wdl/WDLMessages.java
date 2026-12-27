package wdl;

import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.ListMultimap;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.text.HoverEvent.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wdl.api.IWDLMessageType;

public class WDLMessages {
   private static Logger logger = LogManager.getLogger();
   public static boolean enableAllMessages = true;
   private static List registrations = new ArrayList();

   public static void chatMessage(IWDLMessageType wdlMessageType, Text component) {
      String str = I18n.translate("wdl.messages.tooltip", wdlMessageType.getDisplayName()).replace("\r", "");
      LiteralText chatComponentText = new LiteralText(str);
      LiteralText chatComponentText2 = new LiteralText("");
      LiteralText chatComponentText3 = new LiteralText("[WorldDL]");
      chatComponentText3.getStyle().setColor(wdlMessageType.getTitleColor());
      chatComponentText3.getStyle().setHoverEvent(new HoverEvent(Action.SHOW_TEXT, chatComponentText));
      LiteralText chatComponentText4 = new LiteralText(" ");
      chatComponentText4.getStyle().setColor(wdlMessageType.getTextColor());
      chatComponentText4.append(component);
      chatComponentText2.append(chatComponentText3);
      chatComponentText2.append(chatComponentText4);

      try {
         if (isEnabled(wdlMessageType)) {
            Minecraft.getInstance().ingameGUI.getChat().addMessage(chatComponentText2);
         } else {
            logger.info(chatComponentText2.getString());
         }
      } catch (Throwable var8) {
      }
   }

   public static ListMultimap getTypes() {
      LinkedListMultimap linkedListMultimap = LinkedListMultimap.create();

      for (MessageRegistration messageRegistration : (Iterable<MessageRegistration>)(Iterable)registrations) {
         linkedListMultimap.put(messageRegistration.category, messageRegistration.type);
      }

      return ImmutableListMultimap.copyOf(linkedListMultimap);
   }

   private static MessageRegistration getRegistration(String str) {
      for (MessageRegistration messageRegistration : (Iterable<MessageRegistration>)(Iterable)registrations) {
         if (messageRegistration.name.equals(str)) {
            return messageRegistration;
         }
      }

      return null;
   }

   public static void resetEnabledToDefaults() {
      WDL.baseProps.setProperty("Messages.enableAll", "true");
      enableAllMessages = WDL.globalProps.getProperty("Messages.enableAll", "true").equals("true");

      for (MessageRegistration messageRegistration : (Iterable<MessageRegistration>)(Iterable)registrations) {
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
         if (array[i] instanceof Entity) {
            Entity entity = (Entity)array[i];
            String entityType = EntityUtils.getEntityType(entity);
            HoverEvent hoverEvent = null;
            String str2 = null;

            try {
               hoverEvent = entity.getDisplayName().getStyle().getHoverEvent();
               if (entity.hasCustomName()) {
                  str2 = entity.getCustomName();
               }
            } catch (Exception var10) {
            }

            Object obj;
            if (str2 != null) {
               obj = new TranslatableText("wdl.messages.entityTypeAndCustomName", entityType, str2);
            } else {
               obj = new LiteralText(entityType);
            }

            ((Text)obj).setStyle(((Text)obj).getStyle().setHoverEvent(hoverEvent));
            array[i] = obj;
         } else if (array[i] instanceof Throwable) {
            Throwable t = (Throwable)array[i];
            LiteralText chatComponentText = new LiteralText(t.toString());
            StringWriter stringWriter = new StringWriter();
            t.printStackTrace(new PrintWriter(stringWriter));
            String str3 = stringWriter.toString();
            str3 = str3.replace("\r", "").replace("\t", "    ");
            HoverEvent hoverEvent2 = new HoverEvent(Action.SHOW_TEXT, new LiteralText(str3));
            chatComponentText.setStyle(chatComponentText.getStyle().setHoverEvent(hoverEvent2));
            logger.warn(t);
            array[i] = chatComponentText;
            list.add(t);
         }
      }

      chatMessage(wdlMessageType, new TranslatableText(str, array));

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
      for (MessageRegistration messageRegistration : (Iterable<MessageRegistration>)(Iterable)registrations) {
         if (messageRegistration.type.equals(wdlMessageType)) {
            return messageRegistration;
         }
      }

      return null;
   }

   public static void chatMessage2(IWDLMessageType wdlMessageType, String str) {
      chatMessage(wdlMessageType, new LiteralText(str));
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
      }

      if (!enableAllMessages) {
         return false;
      }

      MessageRegistration registration2 = getRegistration2(wdlMessageType);
      if (registration2 == null) {
         return false;
      }

      if (!isGroupEnabled(registration2.category)) {
         return false;
      }

      if (!WDL.baseProps.containsKey("Messages." + registration2.name)) {
         if (WDL.baseProps.containsKey("Debug." + registration2.name)) {
            WDL.baseProps.put("Messages." + registration2.name, WDL.baseProps.remove("Debug." + registration2.name));
         } else {
            WDL.baseProps.setProperty("Messages." + registration2.name, Boolean.toString(registration2.type.isEnabledByDefault()));
         }
      }

      return WDL.baseProps.getProperty("Messages." + registration2.name).equals("true");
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
