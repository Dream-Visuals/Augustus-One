package fr.augustusfabric.added;

import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;

public final class LeadItemStatics {
   public static boolean hasLeashedEntity(C_40996800 player, C_64041439 world, C_32594356 pos) {
      double d = 7.0;
      int x = pos.m_32364273();
      int y = pos.m_62825721();
      int z = pos.m_23514936();

      for (C_21461336 entityLiving : world.m_11058721(C_21461336.class, new C_82690114(x - d, y - d, z - d, x + d, y + d, z + d))) {
         if (entityLiving.m_58665741() && entityLiving.m_94425742() == player) {
            return true;
         }
      }

      return false;
   }
}
