package net.augustus.modules.player.crafter;

import net.augustus.utils.player.InventoryUtil;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_97645581.C_40495590;

public class CraftingItemScorer {
   public static double scoreSword(C_88708284 stack) {
      return !(stack.m_23235460() instanceof C_64104387)
         ? -1.0
         : InventoryUtil.swordDamage((C_64104387)stack.m_23235460())
            + C_47465897.m_17657909(C_24720596.f_73649798.f_24269289, stack) * 1.25
            + C_47465897.m_17657909(C_24720596.f_92040376.f_24269289, stack) / 11.0
            + C_47465897.m_17657909(C_24720596.f_91803515.f_24269289, stack) / 11.0
            + C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 11.0;
   }

   public static double scoreArmor(C_88708284 stack) {
      if (!(stack.m_23235460() instanceof C_97645581)) {
         return -1.0;
      } else {
         C_97645581 item = (C_97645581)stack.m_23235460();
         double d = (
                  item.f_40879031
                     + (6 + C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack) * C_47465897.m_17657909(C_24720596.f_88357557.f_24269289, stack))
                        / 3.0
               )
               * 1.4
            + C_47465897.m_17657909(C_24720596.f_40568055.f_24269289, stack) / 11.0
            + C_47465897.m_17657909(C_24720596.f_88792096.f_24269289, stack) / 11.0
            + C_47465897.m_17657909(C_24720596.f_67989039.f_24269289, stack) / 11.0
            + C_47465897.m_17657909(C_24720596.f_37266794.f_24269289, stack) / 69.0
            + C_47465897.m_17657909(C_24720596.f_56779549.f_24269289, stack) / 11.0
            + C_47465897.m_17657909(C_24720596.f_71526056.f_24269289, stack) / 11.0;
         if (item.f_17168120 == 0 && item.m_71370362() == C_40495590.f_55142482) {
            d -= 0.01;
         }

         return d;
      }
   }
}
