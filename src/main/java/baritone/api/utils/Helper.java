package baritone.api.utils;

import baritone.api.BaritoneAPI;
import java.util.Arrays;
import java.util.Calendar;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;

public interface Helper {
   Helper HELPER = new Helper.DefaultHelper();
   @Deprecated
   Minecraft mc = Minecraft.m_20213497();

   default void logDirectLine(C_49122968 enumChatFormatting, boolean flag, String str) {
      C_69136080 chatComponentText = new C_69136080(str.replace("\t", "    "));
      chatComponentText.m_07293437().m_28212849(enumChatFormatting);
      this.logDirect2(flag, new C_95231345[]{chatComponentText});
   }

   default void logDebug(String str) {
      if ((Boolean)BaritoneAPI.getSettings().chatDebug.value) {
         this.logDirect(str, false);
      }
   }

   default void logDirect2(boolean flag, C_95231345[] components) {
      C_69136080 chatComponentText = new C_69136080("");
      if (!flag) {
         chatComponentText.m_17670681(getPrefix());
         chatComponentText.m_17670681(new C_69136080(" "));
      }

      Arrays.asList(components).forEach(chatComponentText::m_17670681);
      if (flag) {
         this.logToast(getPrefix(), chatComponentText);
      } else {
         Minecraft minecraft = Minecraft.m_20213497();
         Runnable runnable = () -> dispatchChatMessage(chatComponentText);
         minecraft.m_78135006(runnable);
      }
   }

   default void logDirect(C_95231345[] components) {
      this.logDirect2((Boolean)BaritoneAPI.getSettings().logAsToast.value, components);
   }

   default void logToast(C_95231345 component, C_95231345 component2) {
   }

   default void logDirect(String str, boolean flag) {
      this.logDirect(str, C_49122968.f_63112394, flag);
   }

   default void logToast(String str) {
      this.logToast(getPrefix(), new C_69136080(str));
   }

   default void logDirect(String str, C_49122968 enumChatFormatting, boolean flag) {
      Stream.of(str.split("\n")).forEach(str2 -> this.logDirectLine(enumChatFormatting, flag, str2));
   }

   static C_95231345 getPrefix() {
      Calendar instance = Calendar.getInstance();
      boolean flag = instance.get(2) == 3 && instance.get(5) <= 3;
      C_69136080 chatComponentText = new C_69136080(flag ? "Baritoe" : ((Boolean)BaritoneAPI.getSettings().shortBaritonePrefix.value ? "B" : "Baritone"));
      chatComponentText.m_07293437().m_28212849(C_49122968.f_67885109);
      C_69136080 chatComponentText2 = new C_69136080("");
      chatComponentText2.m_07293437().m_28212849(C_49122968.f_97283319);
      chatComponentText2.m_37287536("[");
      chatComponentText2.m_17670681(chatComponentText);
      chatComponentText2.m_37287536("]");
      return chatComponentText2;
   }

   default void logDirect3(String str, C_49122968 enumChatFormatting) {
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
      this.logToast(new C_69136080(str), new C_69136080(str2));
   }

   default void logUnhandledException(Throwable t) {
      HELPER.logDirect3(
         "An unhandled exception occurred. The error is in your game's log, please report this at https://github.com/cabaletta/baritone/issues",
         C_49122968.f_40250287
      );
      t.printStackTrace();
   }

   static void dispatchNotification(String str, boolean flag) {
      ((BiConsumer)BaritoneAPI.getSettings().notifier.value).accept(str, flag);
   }

   static void dispatchChatMessage(C_95231345 component) {
      ((Consumer)BaritoneAPI.getSettings().logger.value).accept(component);
   }

   default void logNotificationDirect(String str) {
      this.logNotificationDirect(str, false);
   }

   default void logNotification(String str) {
      this.logNotification(str, false);
   }

   default void logNotificationDirect(String str, boolean flag) {
      Minecraft minecraft = Minecraft.m_20213497();
      Runnable runnable = () -> dispatchNotification(str, flag);
      minecraft.m_78135006(runnable);
   }

   public static final class DefaultHelper implements Helper {
   }
}
