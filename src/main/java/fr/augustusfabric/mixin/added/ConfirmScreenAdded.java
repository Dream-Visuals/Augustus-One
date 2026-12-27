package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_22481487;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_22481487.class)
public abstract class ConfirmScreenAdded extends C_22481487 {
   protected ConfirmScreenAdded() {
      super((net.minecraft.unmapped.C_03142757)null, (java.lang.String)null, (java.lang.String)null, (int)0);
   }

   public String resourcePackHash;
   public C_05587068 resourcePackNetManager;
   public String resourcePackUrl;
}
