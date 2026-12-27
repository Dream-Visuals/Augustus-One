package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_06226047;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_06226047.class)
public abstract class BannerBlockAdded extends C_06226047 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return true;
   }
}
