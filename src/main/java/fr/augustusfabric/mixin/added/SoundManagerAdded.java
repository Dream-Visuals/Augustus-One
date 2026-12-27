package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.SoundCategoryStatics;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_65971603;
import net.minecraft.unmapped.C_95503740;
import net.minecraft.unmapped.C_65971603.C_46966919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_95503740.class)
public abstract class SoundManagerAdded extends C_95503740 {
   protected SoundManagerAdded() {
      super((net.minecraft.unmapped.C_52500310)null, (net.minecraft.unmapped.C_76792751)null);
   }

   @Shadow protected abstract void m_01109380(net.minecraft.unmapped.C_22168528 value, net.minecraft.unmapped.C_65971603 value2);

   public void registerAugustusSound(C_22168528 location, String str) {
      C_65971603 soundList = new C_65971603();
      soundList.m_28260083(SoundCategoryStatics.AUGUSTUS);
      soundList.m_83380775(false);
      C_46966919 soundEntry = new C_46966919();
      soundEntry.m_02282618(str);
      soundList.m_37593501().add(soundEntry);
      this.m_01109380(location, soundList);
   }
}
