package fr.augustusfabric.added;

import com.google.common.collect.Ordering;
import fr.augustusfabric.compat.Ctors;
import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;

public final class PlayerTabOverlayStatics {
   public static Ordering ENTRY_ORDERING = Ordering.from(Ctors.new_PlayerInfoComparator());

   public static String getDisplayName(C_97147141 networkPlayerInfo) {
      String str = networkPlayerInfo.m_93267006() != null
         ? networkPlayerInfo.m_93267006().m_42269114()
         : C_97595263.m_12027240(networkPlayerInfo.m_04726704(), networkPlayerInfo.m_15269411().getName());
      if (ClientManagers.moduleManager.midClick.isFriend(networkPlayerInfo.m_15269411().getName(), true) && ClientManagers.moduleManager.midClick.isToggled()) {
         String name2 = networkPlayerInfo.m_15269411().getName();
         String str3 = str.replace(name2, (ClientManagers.moduleManager.midClick.simple.getValue() ? "§l" : "§a§l") + name2);
         if (!ClientManagers.moduleManager.midClick.simple.getValue()) {
            str = "§7[§2§lFriend§7]§9 " + str3;
         } else {
            str = str3;
         }
      }

      return str + (ClientManagers.moduleManager.murdererFinder.isMurderer(networkPlayerInfo.m_15269411().getName()) ? " §7[§4Murderer§7]§9" : "");
   }

   static {
      Object obj = null;
   }
}
