package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_10517052;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_10517052.class)
public abstract class ClientSettingsC2SPacketAdded extends C_10517052 {
   @Shadow private int f_23201500;
   @Shadow private boolean f_35186097;
   @Shadow private java.lang.String f_61009736;

   public int getView() {
      return this.f_23201500;
   }

   public void setEnableColors(boolean flag) {
      this.f_35186097 = flag;
   }

   public void setLang(String str) {
      this.f_61009736 = str;
   }

   public void setView(int n) {
      this.f_23201500 = n;
   }
}
