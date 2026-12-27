package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GameRendererStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import net.augustus.ClientManagers;
import net.augustus.modules.render.ItemESP;
import net.augustus.render.RenderUtil;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_81523983;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_83604618.C_68196853;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_81523983.class)
public abstract class ItemEntityRendererAdded extends C_81523983 {
   protected ItemEntityRendererAdded() {
      super((net.minecraft.unmapped.C_32232284)null, (net.minecraft.unmapped.C_84615110)null);
   }

   @Shadow private java.util.Random f_03308807;
   @Shadow @Final private net.minecraft.unmapped.C_84615110 f_71861008;

   public int getModelCount(C_88708284 stack) {
      byte b = 1;
      if (stack.f_60602012 > 48) {
         b = 5;
      } else if (stack.f_60602012 > 32) {
         b = 4;
      } else if (stack.f_60602012 > 16) {
         b = 3;
      } else if (stack.f_60602012 > 1) {
         b = 2;
      }

      return b;
   }

   public int transformItemModel(C_06774341 entityItem, double d, double d2, double d3, float f, C_41102159 bakedModel) {
      C_88708284 entityItem2 = entityItem.m_93160078();
      if (entityItem2.m_23235460() == null) {
         return 0;
      } else {
         boolean isGui3d = bakedModel.m_39719062();
         int modelCount = this.getModelCount(entityItem2);
         float f2 = 0.25F;
         float f3 = C_45510667.m_61414107((entityItem.m_53005721() + f) / 10.0F + entityItem.f_66400805) * 0.1F + 0.1F;
         float f4 = bakedModel.m_61455214().m_94436588(C_68196853.f_47230211).f_92987942.y;
         C_37925375.m_36201038((float)d, (float)d2 + f3 + 0.25F * f4, (float)d3);
         if (isGui3d || super.f_93698334.f_55506873 != null) {
            C_37925375.m_51248307(((entityItem.m_53005721() + f) / 20.0F + entityItem.f_66400805) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (!isGui3d) {
            C_37925375.m_36201038(-0.0F * (modelCount - 1) * 0.5F, -0.0F * (modelCount - 1) * 0.5F, -0.046875F * (modelCount - 1) * 0.5F);
         }

         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         return modelCount;
      }
   }

   public void augustus$patch$ItemEntityRenderer$render(C_06774341 entityItem, double d, double d2, double d3, float f, float f2) {
      if (!ClientManagers.moduleManager.m2DItems.isToggled()
         || !ClientManagers.moduleManager.m2DItems.remove3DItems.getValue()
         || entityItem.m_93160078() == null
         || !ClientManagers.moduleManager.m2DItems.shouldRenderItem2D(entityItem.m_93160078())) {
         C_88708284 entityItem3 = entityItem.m_93160078();
         this.f_03308807.setSeed(187L);
         boolean flag = false;
         if (this.m_62969686(entityItem)) {
            super.f_93698334.f_60495800.m_17123242(this.m_49080499(entityItem)).m_18572334(false, false);
            flag = true;
         }

         C_37925375.m_64123799();
         C_37925375.m_65380947(516, 0.1F);
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_55305366();
         C_41102159 itemModel = this.f_71861008.m_08567970().m_24478184(entityItem3);
         int n;
         if (ClientManagers.moduleManager.itemPhysics.isToggled()) {
            n = ClientManagers.moduleManager.itemPhysics.transformDroppedItem(entityItem, d, d2, d3, f2, itemModel);
         } else {
            n = this.transformItemModel(entityItem, d, d2, d3, f2, itemModel);
         }

         for (int i = 0; i < n; i++) {
            if (itemModel.m_39719062()) {
               C_37925375.m_55305366();
               if (i > 0) {
                  C_37925375.m_36201038(
                     (this.f_03308807.nextFloat() * 2.0F - 1.0F) * 0.15F,
                     (this.f_03308807.nextFloat() * 2.0F - 1.0F) * 0.15F,
                     (this.f_03308807.nextFloat() * 2.0F - 1.0F) * 0.15F
                  );
               }

               C_37925375.m_77345436(0.5F, 0.5F, 0.5F);
               itemModel.m_61455214().m_66581832(C_68196853.f_47230211);
               this.f_71861008.renderItem(entityItem3, itemModel, true, false, false);
               if (ClientManagers.moduleManager.itemESP.isToggled()
                  && ClientManagers.moduleManager.itemESP.mode.getSelectedValue().equals("Box")
                  && entityItem.m_93160078() != null
                  && ItemESP.isItemWhitelisted(entityItem.m_93160078().m_23235460())) {
                  if (Config.isShaderPackLoaded() && GameRendererStatics.shaderProgramSwitchEnabled) {
                     Shaders.useProgram(Shaders.ProgramNone);
                  }

                  C_37925375.m_55305366();
                  GL11.glPushMatrix();
                  float f6 = entityItem.f_89295741 / 2.0F;
                  RenderUtil.begin3DRender();
                  C_14999373.m_94129982();
                  GL11.glScaled(2.0, 2.0, 2.0);
                  RenderUtil.setGlColor(ClientManagers.moduleManager.itemESP.boxColor.getColorInt(0));
                  RenderUtil.drawFilledBox(0.0F - f6, entityItem.f_80245663 / -2.0F, 0.0F - f6, 0.0F + f6, entityItem.f_80245663 / 2.0F, 0.0F + f6);
                  RenderUtil.end3DRender();
                  C_37925375.m_58735801();
                  C_37925375.m_39744458(0);
                  C_37925375.m_39744458(1);
                  C_37925375.m_60522809();
                  RenderUtil.setGlColorRgba(1, 1, 1, 1);
                  GL11.glPopMatrix();
                  C_37925375.m_23590488();
                  if (Config.isShaderPackLoaded() && GameRendererStatics.shaderProgramSwitchEnabled) {
                     Shaders.useProgram(Shaders.activeProgram);
                  }
               }

               C_37925375.m_23590488();
            } else {
               C_37925375.m_55305366();
               itemModel.m_61455214().m_66581832(C_68196853.f_47230211);
               this.f_71861008.renderItem(entityItem3, itemModel, false, false, false);
               C_37925375.m_23590488();
               float f7 = itemModel.m_61455214().f_26589134.f_92987942.x;
               float f8 = itemModel.m_61455214().f_26589134.f_92987942.y;
               float f9 = itemModel.m_61455214().f_26589134.f_92987942.z;
               C_37925375.m_36201038(0.0F * f7, 0.0F * f8, 0.046875F * f9);
            }
         }

         if (!itemModel.m_39719062()
            && ClientManagers.moduleManager.itemESP.isToggled()
            && ClientManagers.moduleManager.itemESP.mode.getSelectedValue().equals("Box")
            && entityItem.m_93160078() != null
            && ItemESP.isItemWhitelisted(entityItem.m_93160078().m_23235460())) {
            if (Config.isShaderPackLoaded()) {
               Shaders.useProgram(Shaders.ProgramNone);
            }

            float f10 = 0.046875F * itemModel.m_61455214().f_26589134.f_92987942.z * -n;
            C_37925375.m_36201038(0.0F, 0.0F, f10 / 2.0F);
            C_37925375.m_55305366();
            GL11.glPushMatrix();
            float f11 = entityItem.f_89295741 / 2.0F;
            RenderUtil.begin3DRender();
            C_14999373.m_94129982();
            GL11.glScaled(2.0, 2.0, 2.0);
            RenderUtil.setGlColor(ClientManagers.moduleManager.itemESP.boxColor.getColorInt(0));
            RenderUtil.drawFilledBox(0.0F - f11, entityItem.f_80245663 / -2.0F, 0.0F - f11, 0.0F + f11, entityItem.f_80245663 / 2.0F, 0.0F + f11);
            RenderUtil.end3DRender();
            C_37925375.m_58735801();
            C_37925375.m_39744458(0);
            C_37925375.m_39744458(1);
            C_37925375.m_60522809();
            RenderUtil.setGlColorRgba(1, 1, 1, 1);
            GL11.glPopMatrix();
            C_37925375.m_23590488();
            if (Config.isShaderPackLoaded()) {
               Shaders.useProgram(Shaders.activeProgram);
            }
         }

         C_37925375.m_23590488();
         C_37925375.m_73776498();
         C_37925375.m_72824863();
         this.m_62969686(entityItem);
         if (flag) {
            super.f_93698334.f_60495800.m_17123242(this.m_49080499(entityItem)).m_10117816();
         }

         this.m_58971924(entityItem, d, d2, d3, f, f2);
      }
   }

   @Inject(method = "m_07166077(Lnet/minecraft/unmapped/C_06774341;DDDFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(C_06774341 value, double d, double d2, double d3, float f, float f2, CallbackInfo ci) {
      this.augustus$patch$ItemEntityRenderer$render(value, d, d2, d3, f, f2);
      ci.cancel();
   }
}
