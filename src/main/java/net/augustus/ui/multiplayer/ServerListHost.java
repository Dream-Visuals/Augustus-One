package net.augustus.ui.multiplayer;

import net.minecraft.unmapped.C_20444150;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_85740840;

public interface ServerListHost {
   default void selectServer(int n) {
   }

   default boolean canMoveUp(C_20444150 serverListEntryNormal, int n) {
      return false;
   }

   void setHoveringText(String str);

   default void connectToSelected() {
   }

   default boolean canMoveDown(C_20444150 serverListEntryNormal, int n) {
      return false;
   }

   default C_57884255 getServerList() {
      return null;
   }

   void confirmClicked(boolean flag, int n);

   default void moveServerUp(C_20444150 serverListEntryNormal, int n, boolean flag) {
   }

   default void moveServerDown(C_20444150 serverListEntryNormal, int n, boolean flag) {
   }

   void renderHoveringText(C_85740840 value, int n, int n2);

   C_84401788 getOldServerPinger();
}
