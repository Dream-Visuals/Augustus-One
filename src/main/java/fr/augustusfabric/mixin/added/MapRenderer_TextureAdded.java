package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.MapRendererStatics;
import net.augustus.Augustus;
import net.minecraft.unmapped.C_31065883;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96459994;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.unmapped.C_96459994$C_73975665")
public abstract class MapRenderer_TextureAdded {
   @Shadow @Final private net.minecraft.unmapped.C_88220120 f_02502904;
   @Shadow @Final private net.minecraft.unmapped.C_22168528 f_93685450;

   public C_96459994 mapItemRenderer;

   public void augustus$patch$MapRenderer_Texture$draw(boolean flag) {
      if (!Augustus.getInstance().getModuleManager().antiStrike.shouldHideMaps()) {
         byte b = 0;
         byte b2 = 0;
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         float f = 0.0F;
         MapRendererStatics.accessTextureManager(this.mapItemRenderer).m_69671809(this.f_93685450);
         C_37925375.m_94088189();
         C_37925375.m_55656894(1, 771, 0, 1);
         C_37925375.m_34926523();
         worldRenderer.m_90389466(7, C_90362304.f_42968381);
         worldRenderer.m_07150154(b + 0 + f, b2 + 128 - f, -0.01F).m_37170459(0.0, 1.0).m_27858740();
         worldRenderer.m_07150154(b + 128 - f, b2 + 128 - f, -0.01F).m_37170459(1.0, 1.0).m_27858740();
         worldRenderer.m_07150154(b + 128 - f, b2 + 0 + f, -0.01F).m_37170459(1.0, 0.0).m_27858740();
         worldRenderer.m_07150154(b + 0 + f, b2 + 0 + f, -0.01F).m_37170459(0.0, 0.0).m_27858740();
         instance.m_70070273();
         C_37925375.m_65692258();
         C_37925375.m_72824863();
         MapRendererStatics.accessTextureManager(this.mapItemRenderer).m_69671809(MapRendererStatics.accessMapIcons());
         int n = 0;

         for (C_31065883 vec4b : this.f_02502904.f_44277316.values()) {
            if (!flag || vec4b.m_22918219() == 1) {
               C_37925375.m_55305366();
               C_37925375.m_36201038(b + vec4b.m_18219409() / 2.0F + 64.0F, b2 + vec4b.m_67200933() / 2.0F + 64.0F, -0.02F);
               C_37925375.m_51248307(vec4b.m_02011180() * 360 / 16.0F, 0.0F, 0.0F, 1.0F);
               C_37925375.m_77345436(4.0F, 4.0F, 3.0F);
               C_37925375.m_36201038(-0.125F, 0.125F, 0.0F);
               byte type = vec4b.m_22918219();
               float f2 = (type % 4 + 0) / 4.0F;
               float f3 = (type / 4 + 0) / 4.0F;
               float f4 = (type % 4 + 1) / 4.0F;
               float f5 = (type / 4 + 1) / 4.0F;
               worldRenderer.m_90389466(7, C_90362304.f_42968381);
               float f6 = -0.001F;
               worldRenderer.m_07150154(-1.0, 1.0, n * -0.001F).m_37170459(f2, f3).m_27858740();
               worldRenderer.m_07150154(1.0, 1.0, n * -0.001F).m_37170459(f4, f3).m_27858740();
               worldRenderer.m_07150154(1.0, -1.0, n * -0.001F).m_37170459(f4, f5).m_27858740();
               worldRenderer.m_07150154(-1.0, -1.0, n * -0.001F).m_37170459(f2, f5).m_27858740();
               instance.m_70070273();
               C_37925375.m_23590488();
               n++;
            }
         }

         C_37925375.m_55305366();
         C_37925375.m_36201038(0.0F, 0.0F, -0.04F);
         C_37925375.m_77345436(1.0F, 1.0F, 1.0F);
         C_37925375.m_23590488();
      }
   }

   @Inject(method = "m_92838317(Z)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$draw$0(boolean flag, CallbackInfo ci) {
      this.augustus$patch$MapRenderer_Texture$draw(flag);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_96459994;Lnet/minecraft/unmapped/C_88220120;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_96459994 value, C_88220120 value2, CallbackInfo ci) {
      this.mapItemRenderer = value;
   }
}
