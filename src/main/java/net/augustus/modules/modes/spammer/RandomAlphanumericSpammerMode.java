package net.augustus.modules.modes.spammer;

import java.util.function.BiFunction;
import net.augustus.modules.fun.Spammer;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.TextFormatUtil;
import net.augustus.utils.math.DefaultRandomGenerator;

public class RandomAlphanumericSpammerMode extends SpammerRandomMode {
   public RandomAlphanumericSpammerMode(Spammer spammer, SettingGroup doubleValue) {
      super(spammer, doubleValue, "RandomAlphanumeric");
   }

   @Override
   public String generateRandomSuffix() {
      int n = DefaultRandomGenerator.instance.nextInt(8, 15);
      StringBuilder sb = new StringBuilder();
      char[] chars = TextFormatUtil.ALPHANUMERIC_CHARS.toCharArray();
      int length = chars.length;

      for (int i = 0; i < n; i++) {
         int n2 = length - 1;
         sb.append(chars[DefaultRandomGenerator.instance.nextInt(0, n2)]);
      }

      return sb.toString();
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
      return (obj, obj2) -> new RandomAlphanumericSpammerMode((Spammer)obj, (SettingGroup)obj2);
   }
}
