package net.augustus.modules.combat.helper;

import net.augustus.modules.misc.MurdererFinder;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_75630531;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_98888256;

public class MurderWeaponSlotUtil {
   public static int findMurderWeaponSlot() {
      for (int i = 36; i < MC.mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = MC.mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null) {
            C_98888256 item = stack.m_23235460();
            if (MurdererFinder.MURDERER_WEAPONS.contains(item) || item instanceof C_75630531) {
               return i - 36;
            }
         }
      }

      return -1;
   }

   public static int findBowSlot() {
      for (int i = 36; i < MC.mc.f_28396371.f_67740326.f_84566804.size(); i++) {
         C_88708284 stack = MC.mc.f_28396371.f_67740326.m_89372629(i).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_76154632) {
            return i - 36;
         }
      }

      return -1;
   }
}
