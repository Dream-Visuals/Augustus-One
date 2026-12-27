package net.augustus.modules.modes.spammer;

import java.util.function.BiFunction;
import net.augustus.modules.fun.Spammer;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TextFormatUtil;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.network.PlayerInfo;

public class RandomTablistNameSpammerMode extends SpammerRandomMode {
   private String lastSelectedName = "";

   public RandomTablistNameSpammerMode(Spammer spammer, SettingGroup doubleValue) {
      super(spammer, doubleValue, "RandomTablistName");
   }

   @Override
   public String generateRandomSuffix() {
      int size = mc.getNetworkHandler().getPlayerInfoMap2().values().size();
      int n = DefaultRandomGenerator.instance.nextInt(8, 15);
      StringBuilder sb = new StringBuilder();
      char[] chars = TextFormatUtil.ALPHANUMERIC_CHARS.toCharArray();
      int length = chars.length;

      for (int i = 0; i < n; i++) {
         int n2 = length - 1;
         sb.append(chars[DefaultRandomGenerator.instance.nextInt(0, n2)]);
      }

      int n3 = 0;
      int n4 = size - 1;
      int n5 = DefaultRandomGenerator.instance.nextInt(0, n4);

      for (PlayerInfo networkPlayerInfo : (Iterable<PlayerInfo>)(Iterable)mc.getNetworkHandler().getPlayerInfoMap2().values()) {
         if (n3 == n5) {
            if (!networkPlayerInfo.getProfile().getName().equals(this.lastSelectedName)) {
               sb = new StringBuilder(networkPlayerInfo.getProfile().getName());
            }
            break;
         }

         n3++;
      }

      return this.lastSelectedName = sb.toString();
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new RandomTablistNameSpammerMode((Spammer)obj, (SettingGroup)obj2);
   }
}
