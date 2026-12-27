package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.KeyBindingStatics;
import net.minecraft.unmapped.C_23708450;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_23708450.class)
public abstract class KeyBindingAdded extends C_23708450 {
   protected KeyBindingAdded() {
      super((java.lang.String)null, (int)0, (java.lang.String)null);
   }

   @Shadow private boolean f_12238520;
   @Shadow private int f_40334952;

   public int getPressTime() {
      return this.f_40334952;
   }

   public void setPressTime(int n) {
      this.f_40334952 = n;
   }

   public void setPressed(boolean flag) {
      this.f_12238520 = flag;
      if (KeyBindingStatics.movementHash.m_25200119(this.f_57264828)) {
         KeyBindingStatics.pressedMovementKeys.remove(this);
         if (flag) {
            KeyBindingStatics.pressedMovementKeys.add(this);
         }
      }
   }
}
