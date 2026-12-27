package net.augustus.utils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import net.augustus.ui.account.AccountEntry;
import net.augustus.ui.account.AccountManagerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_90849090;

public class MinotarAvatarCache {
   public static final Map headCache = new HashMap();
   public static final Map skinCache = new HashMap();
   public static final Map avatarCache = new HashMap();

   public static C_22168528 getAvatar(String str, int n) {
      C_22168528 location = (C_22168528)avatarCache.get(str);
      if (location != null) {
         return location;
      } else {
         String str2 = "https://minotar.net/avatar/" + str + "/" + n + ".png";
         C_22168528 location2 = new C_22168528("skins/" + str);
         C_63022874 threadDownloadImageData = new C_63022874((File)null, str2, (C_22168528)null, (C_90849090)null);
         Minecraft.m_20213497().m_65924382().m_33729172(location2, threadDownloadImageData);
         avatarCache.put(str, location2);
         C_23527099.m_00361595(location2, str);
         return location2;
      }
   }

   public static void preloadAccountAvatars() {
      for (Object obj : AccountManagerScreen.accounts) {
         AccountEntry accountEntry = (AccountEntry)obj;
         C_43718703 sr = new C_43718703(Minecraft.m_20213497());

         try {
            getAvatar(accountEntry.getUsername(), accountEntry.getRenderHeight() * sr.m_51467571());
         } catch (Exception e) {
            System.err.println("Failed to load Skins!");
         }
      }
   }
}
