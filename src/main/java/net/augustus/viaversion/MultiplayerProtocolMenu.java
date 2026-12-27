package net.augustus.viaversion;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;
import net.augustus.ui.BungeeHackScreen;
import net.augustus.ui.menu.QuickMenuBuilder;
import net.augustus.ui.widgets.QuickActionsSidebar;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87604186;

public class MultiplayerProtocolMenu {
   private static final QuickActionsSidebar SIDEBAR;

   private static void selectProtocolVersion(ProtocolVersion protocolVersion) {
      ViaAugustus.targetProtocolVersion = protocolVersion;
      ClientManagers.moduleManager.protocolVersion.protocolVersionVal.setValue(protocolVersion.getVersion());
      Augustus.getInstance().getConfigManager().snapshotAll();
   }

   private static void cycleBansDisplayMode(StringValue booleansSetting) {
      String str = Augustus.getInstance().getModuleManager().clientSettings.banStatistics.getSelectedValue();
      switch (str) {
         case "Icon":
            booleansSetting.setSelectedValue("Left");
            break;
         case "Left":
            booleansSetting.setSelectedValue("Right");
            break;
         case "Right":
            booleansSetting.setSelectedValue("None");
            break;
         case "None":
            booleansSetting.setSelectedValue("Icon");
      }
   }

   public static QuickActionsSidebar getSidebar() {
      return SIDEBAR;
   }

   private static String formatBansDisplayLabel(StringValue booleansSetting) {
      return "Bans: §6" + booleansSetting.getSelectedValue();
   }

   static {
      QuickMenuBuilder quickMenuBuilder = QuickActionsSidebar.builder();
      quickMenuBuilder.addHeader("Quick actions");
      quickMenuBuilder.addSpacer();
      Runnable runnable = () -> {
         BungeeHackScreen bungeeHackScreen = new BungeeHackScreen(Minecraft.m_20213497().f_70816363);
         Minecraft.m_20213497().m_52715402(bungeeHackScreen);
      };
      quickMenuBuilder.addAction("Bungee Hack", runnable);
      Runnable runnable2 = () -> {
         C_87604186 session = Minecraft.m_20213497().f_69329575;
         if (session != null) {
            C_85740840.m_80874759(session.m_46001946());
         }
      };
      quickMenuBuilder.addAction("Copy IGN", runnable2);
      BooleanValue fastServerPining1 = Augustus.getInstance().getModuleManager().clientSettings.fastServerPining1;
      quickMenuBuilder.addBooleanSetting("Fast Server Ping", fastServerPining1);
      StringValue banStatistics = Augustus.getInstance().getModuleManager().clientSettings.banStatistics;
      quickMenuBuilder.addDynamicAction(() -> formatBansDisplayLabel(banStatistics), () -> cycleBansDisplayMode(banStatistics));
      quickMenuBuilder.addSpacer();
      quickMenuBuilder.addHeader("Protocol Hack");
      quickMenuBuilder.addSpacer();
      quickMenuBuilder.addSelectableOptions(
         ProtocolVersion.getReversedProtocols(),
         () -> ViaAugustus.targetProtocolVersion,
         obj -> selectProtocolVersion((ProtocolVersion)obj),
         obj2 -> ((ProtocolVersion)obj2).getName(),
         obj3 -> ProtocolVersion.getClosest((String)obj3)
      );
      SIDEBAR = quickMenuBuilder.build();
   }
}
