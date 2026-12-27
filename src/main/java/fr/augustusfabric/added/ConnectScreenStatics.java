package fr.augustusfabric.added;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.augustus.ui.multiplayer.ConnectionStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_85740840;
import org.apache.logging.log4j.Logger;

public final class ConnectScreenStatics {
   public static String lastServerIp;
   public static int lastServerPort;
   public static List CONNECTION_STATUSES = new CopyOnWriteArrayList();

   public static void addConnectionStatus(ConnectionStatus connectionStatus) {
      CONNECTION_STATUSES.add(connectionStatus);
   }

   public static List getConnectionStatuses() {
      return CONNECTION_STATUSES;
   }

   public static boolean accessCancel(C_43496149 guiConnecting) {
      return guiConnecting.f_94639439;
   }

   public static Minecraft getMcForConnect(C_43496149 guiConnecting) {
      return guiConnecting.f_78495264;
   }

   public static C_05587068 assignNetworkManager(C_43496149 guiConnecting, C_05587068 networkManager2) {
      return guiConnecting.f_43637456 = networkManager2;
   }

   public static C_05587068 accessNetworkManager(C_43496149 guiConnecting) {
      return guiConnecting.f_43637456;
   }

   public static Minecraft getMcForLoginHandler(C_43496149 guiConnecting) {
      return guiConnecting.f_78495264;
   }

   public static C_85740840 accessPreviousGuiScreen(C_43496149 guiConnecting) {
      return guiConnecting.f_47581238;
   }

   public static Minecraft getMcForUnknownHost(C_43496149 guiConnecting) {
      return guiConnecting.f_78495264;
   }

   public static Logger accessLogger() {
      return C_43496149.f_75497574;
   }

   public static Minecraft getMcForException(C_43496149 guiConnecting) {
      return guiConnecting.f_78495264;
   }

   public static Minecraft getMcForError(C_43496149 guiConnecting) {
      return guiConnecting.f_78495264;
   }
}
