package net.augustus.utils.combat;

import java.util.HashSet;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;

public class ProtectedPlayerCheck {
   private static final HashSet<String> PROTECTED_NAMES = new HashSet<>();

   public static boolean isProtectedPlayer(C_42232651 entity) {
      return entity instanceof C_40996800
         && ((C_40996800)entity).m_37763343() != null
         && PROTECTED_NAMES.contains(((C_40996800)entity).m_37763343().getName())
         && MC.mc.f_28396371.getDistanceToEntityBox(entity) >= 2.55;
   }
}
