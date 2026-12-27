package net.augustus.utils;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import net.augustus.ui.account.AccountEntry;
import net.augustus.ui.account.AccountManagerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.texture.HttpImageProcessor;
import net.minecraft.client.render.texture.HttpTexture;
import net.minecraft.resource.Identifier;

public class MinotarAvatarCache {
   public static final Map headCache = new HashMap();
   public static final Map skinCache = new HashMap();
   public static final Map avatarCache = new HashMap();

   public static Identifier getAvatar(String str, int n) {
      Identifier location = (Identifier)avatarCache.get(str);
      if (location != null) {
         return location;
      }

      String str2 = "https://minotar.net/avatar/" + str + "/" + n + ".png";
      Identifier location2 = new Identifier("skins/" + str);
      HttpTexture threadDownloadImageData = new HttpTexture((File)null, str2, (Identifier)null, (HttpImageProcessor)null);
      Minecraft.getInstance().getTextureManager().register(location2, threadDownloadImageData);
      avatarCache.put(str, location2);
      ClientPlayerEntity.loadSkinTexture(location2, str);
      return location2;
   }

   public static void preloadAccountAvatars() {
      for (Object obj : AccountManagerScreen.accounts) {
         AccountEntry accountEntry = (AccountEntry)obj;
         Window sr = new Window(Minecraft.getInstance());

         try {
            getAvatar(accountEntry.getUsername(), accountEntry.getRenderHeight() * sr.getScale());
         } catch (Exception e) {
            System.err.println("Failed to load Skins!");
         }
      }
   }
}
