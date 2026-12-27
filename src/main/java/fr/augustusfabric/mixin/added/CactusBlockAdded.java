package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_80821451;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_80821451.class)
public abstract class CactusBlockAdded extends C_80821451 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      float f = 0.0625F;
      return ClientManagers.moduleManager.antiCactus.isToggled()
         ? new C_82690114(
            n + super.f_74837862,
            n2 + super.f_00542268,
            n3 + super.f_37253879,
            n + super.f_38964709,
            n2 + super.f_93913410 - (ClientManagers.moduleManager.antiCactus.onlySide.getValue() ? f : 0.0F),
            n3 + super.f_01628275
         )
         : new C_82690114(n + f, n2, n3 + f, n + 1 - f, n2 + 1 - f, n3 + 1 - f);
   }
}
