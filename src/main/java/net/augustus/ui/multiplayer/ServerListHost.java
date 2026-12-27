package net.augustus.ui.multiplayer;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ServerListEntryWidget;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.options.ServerList;

public interface ServerListHost {
   default void selectServer(int n) {
   }

   default boolean canMoveUp(ServerListEntryWidget serverListEntryNormal, int n) {
      return false;
   }

   void setHoveringText(String var1);

   default void connectToSelected() {
   }

   default boolean canMoveDown(ServerListEntryWidget serverListEntryNormal, int n) {
      return false;
   }

   default ServerList getServerList() {
      return null;
   }

   void confirmClicked(boolean var1, int var2);

   default void moveServerUp(ServerListEntryWidget serverListEntryNormal, int n, boolean flag) {
   }

   default void moveServerDown(ServerListEntryWidget serverListEntryNormal, int n, boolean flag) {
   }

   void renderHoveringText(Screen var1, int var2, int var3);

   MultiplayerServerListPinger getOldServerPinger();
}
