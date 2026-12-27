package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_40735137.class)
public abstract class BlockEntityAdded extends C_40735137 {
   public C_64041439 getWorldObj() {
      return this.f_18133822;
   }
}
