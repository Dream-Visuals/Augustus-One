package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GlStateManagerStatics;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_54316295;
import net.minecraft.unmapped.C_57247398;
import net.minecraft.unmapped.C_81079132;
import net.minecraft.unmapped.C_81592558;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_54316295.class)
public abstract class ChestRendererAdded extends C_54316295 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_09513556;
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_49817777;
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_60341121;
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_62076755;
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_92946237;
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_94696030;
   @Shadow private net.minecraft.unmapped.C_81079132 f_49293745;
   @Shadow private net.minecraft.unmapped.C_81079132 f_75894914;
   @Shadow private boolean f_95331881;

   public void augustus$patch$ChestRenderer$render(C_51369719 tileEntityChest, double d, double d2, double d3, float f, int n) {
      C_37925375.m_62426402();
      C_37925375.m_85656715(515);
      C_37925375.m_94091499(true);
      boolean flag = false;
      int n2;
      if (!tileEntityChest.m_86106940()) {
         n2 = 0;
         flag = true;
      } else {
         C_81592558 blockType = tileEntityChest.m_17864208();
         n2 = tileEntityChest.m_99453028();
         if (blockType instanceof C_57247398 && n2 == 0) {
            ((C_57247398)blockType)
               .m_51138286(tileEntityChest.getWorldObj(), tileEntityChest.m_98430793(), tileEntityChest.getWorldObj().m_77852500(tileEntityChest.m_98430793()));
            n2 = tileEntityChest.m_99453028();
         }

         tileEntityChest.m_82283511();
      }

      if (tileEntityChest.f_51108160 == null && tileEntityChest.f_76573272 == null) {
         C_81079132 modelChest;
         if (tileEntityChest.f_70017841 == null && tileEntityChest.f_39924096 == null) {
            modelChest = this.f_49293745;
            if (n >= 0) {
               this.m_45260840(C_54316295.f_45652470[n]);
               C_37925375.m_76931806(5890);
               C_37925375.m_55305366();
               C_37925375.m_77345436(4.0F, 4.0F, 1.0F);
               C_37925375.m_36201038(0.0625F, 0.0625F, 0.0625F);
               C_37925375.m_76931806(5888);
            } else if (this.f_95331881) {
               this.m_45260840(f_60341121);
            } else if (tileEntityChest.m_33117904() == 1) {
               this.m_45260840(f_62076755);
            } else {
               this.m_45260840(f_49817777);
            }
         } else {
            modelChest = this.f_75894914;
            if (n >= 0) {
               this.m_45260840(C_54316295.f_45652470[n]);
               C_37925375.m_76931806(5890);
               C_37925375.m_55305366();
               C_37925375.m_77345436(8.0F, 4.0F, 1.0F);
               C_37925375.m_36201038(0.0625F, 0.0625F, 0.0625F);
               C_37925375.m_76931806(5888);
            } else if (this.f_95331881) {
               this.m_45260840(f_94696030);
            } else if (tileEntityChest.m_33117904() == 1) {
               this.m_45260840(f_92946237);
            } else {
               this.m_45260840(f_09513556);
            }
         }

         C_37925375.m_55305366();
         C_37925375.m_64123799();
         if (n < 0) {
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         }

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

         if (n2 == 2 && tileEntityChest.f_70017841 != null) {
            C_37925375.m_36201038(1.0F, 0.0F, 0.0F);
         }

         if (n2 == 5 && tileEntityChest.f_39924096 != null) {
            C_37925375.m_36201038(0.0F, 0.0F, -1.0F);
         }

         C_37925375.m_51248307(s, 0.0F, 1.0F, 0.0F);
         C_37925375.m_36201038(-0.5F, -0.5F, -0.5F);
         float f2 = tileEntityChest.f_82155738 + (tileEntityChest.f_30164962 - tileEntityChest.f_82155738) * f;
         if (tileEntityChest.f_51108160 != null) {
            float f3 = tileEntityChest.f_51108160.f_82155738 + (tileEntityChest.f_51108160.f_30164962 - tileEntityChest.f_51108160.f_82155738) * f;
            if (f3 > f2) {
               f2 = f3;
            }
         }

         if (tileEntityChest.f_76573272 != null) {
            float f4 = tileEntityChest.f_76573272.f_82155738 + (tileEntityChest.f_76573272.f_30164962 - tileEntityChest.f_76573272.f_82155738) * f;
            if (f4 > f2) {
               f2 = f4;
            }
         }

         f2 = 1.0F - f2;
         f2 = 1.0F - f2 * f2 * f2;
         modelChest.f_13088915.f_15806199 = -(f2 * (float) Math.PI / 2.0F);
         if (!ClientManagers.moduleManager.chams.isToggled() || !ClientManagers.moduleManager.chams.chests.getValue() || flag) {
            modelChest.m_46999313();
         } else if (ClientManagers.moduleManager.chams.coloredChestChams.getValue()) {
            if (ClientManagers.moduleManager.chams.renderTexture.getValue() && !ClientManagers.moduleManager.chams.onlyThroughWalls.getValue()) {
               modelChest.m_46999313();
            }

            boolean isLightingEnabled = GlStateManagerStatics.isLightingEnabled();
            boolean isDepthEnabled = GlStateManagerStatics.isDepthEnabled();
            boolean isTexture2DEnabled = GlStateManagerStatics.isTexture2DEnabled();
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 0, 0);
            C_37925375.m_04437956();
            C_37925375.m_21251773();
            RenderUtil.setGlColor(ClientManagers.moduleManager.chams.chestColor.getColorInt(0));
            C_37925375.m_52015173();
            modelChest.m_46999313();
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
               modelChest.m_46999313();
            }
         } else {
            boolean flag2 = GL11.glIsEnabled(32823);
            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, -1100000.0F);
            modelChest.m_46999313();
            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, 1100000.0F);
            if (!flag2) {
               GL11.glDisable(32823);
            }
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
   }

   @Inject(method = "m_74545598(Lnet/minecraft/unmapped/C_51369719;DDDFI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(C_51369719 value, double d, double d2, double d3, float f, int n, CallbackInfo ci) {
      this.augustus$patch$ChestRenderer$render(value, d, d2, d3, f, n);
      ci.cancel();
   }
}
