package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GlStateManagerStatics;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_83623978;
import net.minecraft.unmapped.C_85546361;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_83623978.class)
public abstract class EnderChestRendererAdded extends C_83623978 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_59452513;
   @Shadow private net.minecraft.unmapped.C_81079132 f_24159510;

   public void augustus$patch$EnderChestRenderer$render(C_85546361 tileEntityEnderChest, double d, double d2, double d3, float f, int n) {
      int n2 = 0;
      boolean flag = true;
      if (tileEntityEnderChest.m_86106940()) {
         n2 = tileEntityEnderChest.m_99453028();
         flag = false;
      }

      if (n >= 0) {
         this.m_45260840(C_83623978.f_45652470[n]);
         C_37925375.m_76931806(5890);
         C_37925375.m_55305366();
         C_37925375.m_77345436(4.0F, 4.0F, 1.0F);
         C_37925375.m_36201038(0.0625F, 0.0625F, 0.0625F);
         C_37925375.m_76931806(5888);
      } else {
         this.m_45260840(f_59452513);
      }

      C_37925375.m_55305366();
      C_37925375.m_64123799();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_36201038((float)d, (float)d2 + 1.0F, (float)d3 + 1.0F);
      C_37925375.m_77345436(1.0F, -1.0F, -1.0F);
      C_37925375.m_36201038(0.5F, 0.5F, 0.5F);
      short s = 0;
      if (n2 == 2) {
         s = 180;
      }

      if (n2 == 3) {
         s = 0;
      }

      if (n2 == 4) {
         s = 90;
      }

      if (n2 == 5) {
         s = -90;
      }

      C_37925375.m_51248307(s, 0.0F, 1.0F, 0.0F);
      C_37925375.m_36201038(-0.5F, -0.5F, -0.5F);
      float f2 = tileEntityEnderChest.f_50473126 + (tileEntityEnderChest.f_22238538 - tileEntityEnderChest.f_50473126) * f;
      f2 = 1.0F - f2;
      f2 = 1.0F - f2 * f2 * f2;
      this.f_24159510.f_13088915.f_15806199 = -(f2 * (float) Math.PI / 2.0F);
      if (!ClientManagers.moduleManager.chams.isToggled() || !ClientManagers.moduleManager.chams.chests.getValue() || flag) {
         this.f_24159510.m_46999313();
      } else if (ClientManagers.moduleManager.chams.coloredChestChams.getValue()) {
         if (ClientManagers.moduleManager.chams.renderTexture.getValue() && !ClientManagers.moduleManager.chams.onlyThroughWalls.getValue()) {
            this.f_24159510.m_46999313();
         }

         boolean isLightingEnabled = GlStateManagerStatics.isLightingEnabled();
         boolean isDepthEnabled = GlStateManagerStatics.isDepthEnabled();
         boolean isTexture2DEnabled = GlStateManagerStatics.isTexture2DEnabled();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 0, 0);
         C_37925375.m_04437956();
         C_37925375.m_21251773();
         RenderUtil.setGlColor(ClientManagers.moduleManager.chams.enderChestColor.getColorInt(0));
         C_37925375.m_52015173();
         this.f_24159510.m_46999313();
         C_37925375.m_62426402();
         if (isLightingEnabled) {
            C_37925375.m_58735801();
         }

         if (!isDepthEnabled) {
            C_37925375.m_21251773();
         }

         if (isTexture2DEnabled) {
            C_37925375.m_33736929();
         }

         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         if (ClientManagers.moduleManager.chams.onlyThroughWalls.getValue()) {
            this.f_24159510.m_46999313();
         }
      } else {
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1100000.0F);
         this.f_24159510.m_46999313();
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, 1100000.0F);
      }

      C_37925375.m_73776498();
      C_37925375.m_23590488();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      if (n >= 0) {
         C_37925375.m_76931806(5890);
         C_37925375.m_23590488();
         C_37925375.m_76931806(5888);
      }
   }

   @Inject(method = "m_08145964(Lnet/minecraft/unmapped/C_85546361;DDDFI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(C_85546361 value, double d, double d2, double d3, float f, int n, CallbackInfo ci) {
      this.augustus$patch$EnderChestRenderer$render(value, d, d2, d3, f, n);
      ci.cancel();
   }
}
