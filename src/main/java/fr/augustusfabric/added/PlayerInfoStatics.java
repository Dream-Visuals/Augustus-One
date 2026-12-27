package fr.augustusfabric.added;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_97147141;

public final class PlayerInfoStatics {
   public static C_22168528 setLocationSkinInternal(C_97147141 networkPlayerInfo, C_22168528 location) {
      return networkPlayerInfo.f_66871996 = location;
   }

   public static String getPlayerName(C_97147141 networkPlayerInfo) {
      return networkPlayerInfo.playerName;
   }

   public static String assignSkinType(C_97147141 networkPlayerInfo, String str) {
      return networkPlayerInfo.f_16441553 = str;
   }

   public static String getSkinTypeInternal(C_97147141 networkPlayerInfo) {
      return networkPlayerInfo.f_16441553;
   }

   public static C_22168528 setLocationCapeInternal(C_97147141 networkPlayerInfo, C_22168528 location) {
      return networkPlayerInfo.f_32335262 = location;
   }
}
