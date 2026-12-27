package baritone.api.utils;

import baritone.api.BaritoneAPI;
import java.util.Arrays;
import java.util.Calendar;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public interface Helper {
   Helper HELPER = new Helper.DefaultHelper();
   @Deprecated
   Minecraft mc = Minecraft.getInstance();

   default void logDirectLine(Formatting enumChatFormatting, boolean flag, String str) {
      LiteralText chatComponentText = new LiteralText(str.replace("\t", "    "));
      chatComponentText.getStyle().setColor(enumChatFormatting);
      this.logDirect2(flag, new Text[]{chatComponentText});
   }

   default void logDebug(String str) {
      if ((Boolean)BaritoneAPI.getSettings().chatDebug.value) {
         this.logDirect(str, false);
      }
   }

   default void logDirect2(boolean flag, Text[] components) {
      LiteralText chatComponentText = new LiteralText("");
      if (!flag) {
         chatComponentText.append(getPrefix());
         chatComponentText.append(new LiteralText(" "));
      }

      Arrays.asList(components).forEach(chatComponentText::append);
      if (flag) {
         this.logToast(getPrefix(), chatComponentText);
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         Runnable runnable = () -> dispatchChatMessage(chatComponentText);
         minecraft.executeTask(runnable);
      }
   }

   default void logDirect(Text[] components) {
      this.logDirect2((Boolean)BaritoneAPI.getSettings().logAsToast.value, components);
   }

   default void logToast(Text component, Text component2) {
   }

   default void logDirect(String str, boolean flag) {
      this.logDirect(str, Formatting.GRAY, flag);
   }

   default void logToast(String str) {
      this.logToast(getPrefix(), new LiteralText(str));
   }

   default void logDirect(String str, Formatting enumChatFormatting, boolean flag) {
      Stream.of(str.split("\n")).forEach(str2 -> this.logDirectLine(enumChatFormatting, flag, str2));
   }

   static Text getPrefix() {
      Calendar instance = Calendar.getInstance();
      boolean flag = instance.get(2) == 3 && instance.get(5) <= 3;
      LiteralText chatComponentText = new LiteralText(flag ? "Baritoe" : ((Boolean)BaritoneAPI.getSettings().shortBaritonePrefix.value ? "B" : "Baritone"));
      chatComponentText.getStyle().setColor(Formatting.LIGHT_PURPLE);
      LiteralText chatComponentText2 = new LiteralText("");
      chatComponentText2.getStyle().setColor(Formatting.DARK_PURPLE);
      chatComponentText2.append("[");
      chatComponentText2.append(chatComponentText);
      chatComponentText2.append("]");
      return chatComponentText2;
   }

   default void logDirect3(String str, Formatting enumChatFormatting) {
      this.logDirect(str, enumChatFormatting, (Boolean)BaritoneAPI.getSettings().logAsToast.value);
   }

   default void logNotification(String str, boolean flag) {
      if ((Boolean)BaritoneAPI.getSettings().desktopNotifications.value) {
         this.logNotificationDirect(str, flag);
      }
   }

   default void logDirect2(String str) {
      this.logDirect(str, (Boolean)BaritoneAPI.getSettings().logAsToast.value);
   }

   default void logToast2(String str, String str2) {
      this.logToast(new LiteralText(str), new LiteralText(str2));
   }

   default void logUnhandledException(Throwable t) {
      HELPER.logDirect3(
         "An unhandled exception occurred. The error is in your game's log, please report this at https://github.com/cabaletta/baritone/issues", Formatting.RED
      );
      t.printStackTrace();
   }

   static void dispatchNotification(String str, boolean flag) {
      ((BiConsumer)BaritoneAPI.getSettings().notifier.value).accept(str, flag);
   }

   static void dispatchChatMessage(Text component) {
      ((Consumer)BaritoneAPI.getSettings().logger.value).accept(component);
   }

   default void logNotificationDirect(String str) {
      this.logNotificationDirect(str, false);
   }

   default void logNotification(String str) {
      this.logNotification(str, false);
   }

   default void logNotificationDirect(String str, boolean flag) {
      Minecraft minecraft = Minecraft.getInstance();
      Runnable runnable = () -> dispatchNotification(str, flag);
      minecraft.executeTask(runnable);
   }

   final class DefaultHelper implements Helper {
   }
}
