package net.augustus.utils.combat;

import java.util.HashSet;
import net.augustus.utils.interfaces.MC;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;

public class ProtectedPlayerCheck {
   private static final HashSet<String> PROTECTED_NAMES = new HashSet<>();

   public static boolean isProtectedPlayer(Entity entity) {
      return entity instanceof PlayerEntity
         && ((PlayerEntity)entity).getGameProfile() != null
         && PROTECTED_NAMES.contains(((PlayerEntity)entity).getGameProfile().getName())
         && MC.mc.player.getDistanceToEntityBox(entity) >= 2.55;
   }
}
