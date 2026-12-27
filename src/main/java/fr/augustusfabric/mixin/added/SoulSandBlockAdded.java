package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16195607;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_16195607.class)
public abstract class SoulSandBlockAdded extends C_16195607 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return new C_82690114(n, n2, n3, n + 1, n2 + 1 - 0.125F, n3 + 1);
   }
}
