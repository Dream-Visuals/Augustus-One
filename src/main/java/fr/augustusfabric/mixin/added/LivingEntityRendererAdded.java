package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GameRendererStatics;
import fr.augustusfabric.added.GlStateManagerStatics;
import fr.augustusfabric.added.LivingEntityRendererStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.CustomEntityModels;
import fr.augustusfabric.compat.optifine.EmissiveTextures;
import fr.augustusfabric.compat.optifine.Shaders;
import java.nio.Buffer;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventEntityColor;
import net.augustus.events.listeners.EntityColorListener;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.render.RenderUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43033811;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_51467731;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82280655;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_72624737.C_57654234;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_71252617.class)
public abstract class LivingEntityRendererAdded extends C_71252617 {
   @Shadow @Final private static org.apache.logging.log4j.Logger f_00993959;
   protected LivingEntityRendererAdded() {
      super((net.minecraft.unmapped.C_32232284)null, (net.minecraft.unmapped.C_36076665)null, 0.0F);
   }

   @Shadow public abstract void renderOffsetLivingLabel(net.minecraft.unmapped.C_42232651 entity, double d, double d2, double d3, String str, double d4, boolean flag);

   public float renderAgeInTicks;
   public C_74425583 renderEntity;
   public float renderHeadPitch;
   public float renderHeadYaw;
   public float renderLimbSwing;
   public float renderLimbSwingAmount;
   public boolean renderModelPushMatrix;
   public float renderPartialTicks;
   public float renderScaleFactor;

   public void renderEntityModel(C_74425583 entity, float f, double d, double d2, double d3, boolean flag) {
      try {
         this.f_16171538.f_34563511 = entity.m_44255174();
         this.f_16171538.f_48140049 = this.m_98863281(entity, f);
         this.f_16171538.f_12948580 = entity.m_38054694();
         if (this.f_16171538 instanceof C_82280655) {
            C_82280655 mainModel2 = (C_82280655)this.f_16171538;
            mainModel2.f_60604394 = entity.m_40164672();
            C_88708284 stack = entity instanceof C_57778754 ? SilentSlotManager.heldItemStack : entity.m_68650840();
            if (stack == null) {
               mainModel2.f_91462512 = 0;
            } else {
               mainModel2.f_91462512 = 1;
               if (entity instanceof C_40996800 && ((C_40996800)entity).m_91163182() > 0) {
                  C_51467731 itemUseAction = stack.m_34822152();
                  if (itemUseAction == C_51467731.f_88008583) {
                     mainModel2.f_91462512 = 3;
                  } else if (itemUseAction == C_51467731.f_91029082) {
                     mainModel2.f_73607057 = true;
                  }
               }
            }
         }

         GL11.glPushMatrix();
         float f2 = this.m_12164881(entity.f_14416847, entity.f_21972499, f);
         float f3 = this.m_12164881(entity.f_28781883, entity.f_50412996, f);
         float f4 = f3 - f2;
         if (this.f_16171538.f_12948580 && entity.f_03824457 instanceof C_74425583) {
            C_74425583 ridingEntity = (C_74425583)entity.f_03824457;
            f2 = this.m_12164881(ridingEntity.f_14416847, ridingEntity.f_21972499, f);
            f4 = f3 - f2;
            float f5 = C_45510667.m_83449261(f4);
            if (f5 < -85.0F) {
               f5 = -85.0F;
            }

            if (f5 >= 85.0F) {
               f5 = 85.0F;
            }

            f2 = f3 - f5;
            if (f5 * f5 > 2500.0F) {
               f2 += f5 * 0.2F;
            }
         }

         float f6;
         if (entity == super.f_93698334.f_95552023) {
            f6 = entity.prevRotationPitchHead + (entity.rotationPitchHead - entity.prevRotationPitchHead) * f;
         } else {
            f6 = entity.f_45219594 + (entity.f_03549461 - entity.f_45219594) * f;
         }

         this.m_79396045(entity, d - super.f_93698334.getRenderPosX(), d2 - super.f_93698334.getRenderPosY(), d3 - super.f_93698334.getRenderPosZ());
         float f7 = this.m_09836634(entity, f);
         this.m_31392796(entity, f7, f2, f);
         C_37925375.m_64123799();
         C_37925375.m_77345436(-1.0F, -1.0F, 1.0F);
         this.m_02593339(entity, f);
         float f8 = 0.0625F;
         C_37925375.m_36201038(0.0F, -1.5078125F, 0.0F);
         float f9 = entity.f_47083104 + (entity.f_18020014 - entity.f_47083104) * f;
         float f10 = entity.f_00715684 - entity.f_18020014 * (1.0F - f);
         if (entity.m_44255174()) {
            f10 *= 3.0F;
         }

         if (f9 > 1.0F) {
            f9 = 1.0F;
         }

         C_37925375.m_65692258();
         this.f_16171538.m_47190805(entity, f10, f9, f);
         this.f_16171538.m_42818616(f10, f9, f7, f4, f6, 0.0625F, entity);
         if (this.f_44076704) {
            boolean flag2 = this.m_88630402(entity);
            this.renderModel(entity, f10, f9, f7, f4, f6, 0.0625F, false, true);
            if (flag2) {
               this.m_04737958();
            }
         } else {
            boolean flag3 = this.m_72848849(entity, f);
            this.renderModel(entity, f10, f9, f7, f4, f6, 0.0625F, false, true);
            if (flag3) {
               this.m_61621617();
            }

            C_37925375.m_94091499(true);
            if ((!(entity instanceof C_40996800) || !((C_40996800)entity).m_13836848()) && flag) {
               this.m_27449623(entity, f10, f9, f, f7, f4, f6, 0.0625F);
            }
         }

         C_37925375.m_73776498();
         GL11.glPopMatrix();
      } catch (Exception e) {
         f_00993959.error("Couldn't render entity", e);
      }
   }

   public void renderModel(C_74425583 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag, boolean flag2) {
      boolean flag3 = !entity.m_69151229();
      boolean flag4 = !flag3 && !entity.m_92789396(Minecraft.m_20213497().f_28396371);
      if (flag3 || flag4 || flag) {
         if (!this.m_62969686(entity)) {
            return;
         }

         if (flag4) {
            C_37925375.m_55305366();
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 0.15F);
            C_37925375.m_94091499(false);
            C_37925375.m_94088189();
            C_37925375.m_12614319(770, 771);
            C_37925375.m_65380947(516, 0.003921569F);
         }

         this.f_16171538.render(entity, f, f2, f3, f4, f5, f6, flag2);
         if (flag4) {
            C_37925375.m_72824863();
            C_37925375.m_65380947(516, 0.1F);
            C_37925375.m_23590488();
            C_37925375.m_94091499(true);
         }
      }
   }

   public float[] setupModelPose(C_36076665 modelBase, C_74425583 entity, float f, double d, double d2, double d3) {
      try {
         modelBase.f_34563511 = entity.m_44255174();
         modelBase.f_48140049 = this.m_98863281(entity, f);
         modelBase.f_12948580 = entity.m_38054694();
         if (modelBase instanceof C_82280655) {
            C_82280655 modelBiped = (C_82280655)modelBase;
            modelBiped.f_60604394 = entity.m_40164672();
            C_88708284 stack = entity instanceof C_57778754 ? SilentSlotManager.heldItemStack : entity.m_68650840();
            if (stack == null) {
               modelBiped.f_91462512 = 0;
            } else {
               modelBiped.f_91462512 = 1;
               if (entity instanceof C_40996800 && ((C_40996800)entity).m_91163182() > 0) {
                  C_51467731 itemUseAction = stack.m_34822152();
                  if (itemUseAction == C_51467731.f_88008583) {
                     modelBiped.f_91462512 = 3;
                  } else if (itemUseAction == C_51467731.f_91029082) {
                     modelBiped.f_73607057 = true;
                  }
               }
            }
         }

         float f2 = this.m_12164881(entity.f_14416847, entity.f_21972499, f);
         float f3 = this.m_12164881(entity.f_28781883, entity.f_50412996, f);
         float f4 = f3 - f2;
         if (modelBase.f_12948580 && entity.f_03824457 instanceof C_74425583) {
            C_74425583 ridingEntity = (C_74425583)entity.f_03824457;
            f2 = this.m_12164881(ridingEntity.f_14416847, ridingEntity.f_21972499, f);
            f4 = f3 - f2;
            float f5 = C_45510667.m_83449261(f4);
            if (f5 < -85.0F) {
               f5 = -85.0F;
            }

            if (f5 >= 85.0F) {
               f5 = 85.0F;
            }

            f2 = f3 - f5;
            if (f5 * f5 > 2500.0F) {
               f2 += f5 * 0.2F;
            }
         }

         float f6;
         if (entity == super.f_93698334.f_95552023) {
            f6 = entity.prevRotationPitchHead + (entity.rotationPitchHead - entity.prevRotationPitchHead) * f;
         } else {
            f6 = entity.f_45219594 + (entity.f_03549461 - entity.f_45219594) * f;
         }

         this.m_79396045(entity, d - super.f_93698334.getRenderPosX(), d2 - super.f_93698334.getRenderPosY(), d3 - super.f_93698334.getRenderPosZ());
         float f7 = this.m_09836634(entity, f);
         this.m_31392796(entity, f7, f2, f);
         C_37925375.m_64123799();
         C_37925375.m_77345436(-1.0F, -1.0F, 1.0F);
         this.m_02593339(entity, f);
         float f8 = 0.0625F;
         C_37925375.m_36201038(0.0F, -1.5078125F, 0.0F);
         float f9 = entity.f_47083104 + (entity.f_18020014 - entity.f_47083104) * f;
         float f10 = entity.f_00715684 - entity.f_18020014 * (1.0F - f);
         if (entity.m_44255174()) {
            f10 *= 3.0F;
         }

         if (f9 > 1.0F) {
            f9 = 1.0F;
         }

         C_37925375.m_65692258();
         modelBase.m_47190805(entity, f10, f9, f);
         modelBase.m_42818616(f10, f9, f7, f4, f6, 0.0625F, entity);
         return new float[]{f10, f9, f7, f4, f6, 0.0625F};
      } catch (Exception e) {
         f_00993959.error("Couldn't render entity", e);
         return new float[0];
      }
   }

   public List getLayerRenderers() {
      return this.f_75827670;
   }

   public boolean augustus$patch$LivingEntityRenderer$setupSolidState(C_74425583 entity) {
      int n = 16777215;
      if (entity instanceof C_40996800) {
         C_97595263 team = (C_97595263)entity.m_00786958();
         if (team != null) {
            String formatFromString = C_23014920.m_68052299(team.m_92719207());
            if (formatFromString.length() >= 2) {
               n = this.m_43404092().m_66924653(formatFromString.charAt(1));
            }
         }
      }

      float f = (n >> 16 & 0xFF) / 255.0F;
      float f2 = (n >> 8 & 0xFF) / 255.0F;
      float f3 = (n & 0xFF) / 255.0F;
      C_37925375.m_04437956();
      C_37925375.m_79158255(C_16155876.f_46745136);
      float f4 = 1.0F;
      if (ClientManagers.moduleManager.esp.isToggled()) {
         if (ClientManagers.moduleManager.esp.vanillaHitColorBool.getValue() && entity.f_51635995 > 0) {
            int colorInt = ClientManagers.moduleManager.esp.hitColor5.getColorInt(0);
            f = ColorUtil.getRedFloat(colorInt);
            f2 = ColorUtil.getGreenFloat(colorInt);
            f3 = ColorUtil.getBlueFloat(colorInt);
         } else if (!ClientManagers.moduleManager.esp.vanillaTeamColor.getValue()) {
            int colorInt2 = ClientManagers.moduleManager.esp.vanillaColor.getColorInt(0);
            f = ColorUtil.getRedFloat(colorInt2);
            f2 = ColorUtil.getGreenFloat(colorInt2);
            f3 = ColorUtil.getBlueFloat(colorInt2);
         }
      }

      C_37925375.m_64365553(f, f2, f3, f4);
      C_37925375.m_52015173();
      C_37925375.m_79158255(C_16155876.f_37399854);
      C_37925375.m_52015173();
      C_37925375.m_79158255(C_16155876.f_46745136);
      return true;
   }

   @Inject(method = "m_88630402(Lnet/minecraft/unmapped/C_74425583;)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setupSolidState$0(C_74425583 value, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$LivingEntityRenderer$setupSolidState(value);
      cir.setReturnValue(result);
   }

   public boolean augustus$patch$LivingEntityRenderer$setupOverlayColor(C_74425583 entity, float f, boolean flag) {
      if (Config.isShaderPackLoaded()) {
         Shaders.setEntityColor(0.0F, 0.0F, 0.0F, 0.0F);
      }

      float f2 = 0.3F;
      float f3 = 0.0F;
      float f4 = 0.0F;
      EventEntityColor event = EntityColorListener.onEntityColor(entity, 1.0F, f4, f3, f2);
      int colorMultiplier = this.m_42124033(entity, entity.m_95186532(f), f);
      boolean flag2 = (colorMultiplier >> 24 & 0xFF) > 0;
      boolean flag3 = entity.f_51635995 > 0 || entity.f_74213954 > 0;
      if (!flag2 && !flag3 && !event.isOverrideColor()) {
         return false;
      } else if (!flag2 && !flag && !event.isOverrideColor()) {
         return false;
      } else {
         C_37925375.m_79158255(C_16155876.f_46745136);
         C_37925375.m_33736929();
         GL11.glTexEnvi(8960, 8704, C_16155876.f_35825039);
         GL11.glTexEnvi(8960, C_16155876.f_75576345, 8448);
         GL11.glTexEnvi(8960, C_16155876.f_00025418, C_16155876.f_46745136);
         GL11.glTexEnvi(8960, C_16155876.f_12273186, C_16155876.f_41698755);
         GL11.glTexEnvi(8960, C_16155876.f_46896304, 768);
         GL11.glTexEnvi(8960, C_16155876.f_04149705, 768);
         GL11.glTexEnvi(8960, C_16155876.f_79691753, 7681);
         GL11.glTexEnvi(8960, C_16155876.f_83994298, C_16155876.f_46745136);
         GL11.glTexEnvi(8960, C_16155876.f_41745420, 770);
         C_37925375.m_79158255(C_16155876.f_37399854);
         C_37925375.m_33736929();
         GL11.glTexEnvi(8960, 8704, C_16155876.f_35825039);
         GL11.glTexEnvi(8960, C_16155876.f_75576345, C_16155876.f_39956884);
         GL11.glTexEnvi(8960, C_16155876.f_00025418, C_16155876.f_69878237);
         GL11.glTexEnvi(8960, C_16155876.f_12273186, C_16155876.f_43770440);
         GL11.glTexEnvi(8960, C_16155876.f_74966178, C_16155876.f_69878237);
         GL11.glTexEnvi(8960, C_16155876.f_46896304, 768);
         GL11.glTexEnvi(8960, C_16155876.f_04149705, 768);
         GL11.glTexEnvi(8960, C_16155876.f_12473910, 770);
         GL11.glTexEnvi(8960, C_16155876.f_79691753, 7681);
         GL11.glTexEnvi(8960, C_16155876.f_83994298, C_16155876.f_43770440);
         GL11.glTexEnvi(8960, C_16155876.f_41745420, 770);
         ((Buffer)this.f_11878251).position(0);
         if (!flag3 && !event.isOverrideColor()) {
            float f6 = (colorMultiplier >> 24 & 0xFF) / 255.0F;
            float f7 = (colorMultiplier >> 16 & 0xFF) / 255.0F;
            float f8 = (colorMultiplier >> 8 & 0xFF) / 255.0F;
            float f9 = (colorMultiplier & 0xFF) / 255.0F;
            this.f_11878251.put(f7);
            this.f_11878251.put(f8);
            this.f_11878251.put(f9);
            this.f_11878251.put(1.0F - f6);
            if (Config.isShaderPackLoaded()) {
               Shaders.setEntityColor(f7, f8, f9, 1.0F - f6);
            }
         } else {
            this.f_11878251.put(event.getRed());
            this.f_11878251.put(event.getGreen());
            this.f_11878251.put(event.getBlue());
            this.f_11878251.put(event.getAlpha());
            if (Config.isShaderPackLoaded()) {
               Shaders.setEntityColor(event.getRed(), event.getGreen(), event.getBlue(), event.getAlpha());
            }
         }

         ((Buffer)this.f_11878251).flip();
         GL11.glTexEnv(8960, 8705, this.f_11878251);
         C_37925375.m_79158255(C_16155876.f_13326673);
         C_37925375.m_33736929();
         C_37925375.m_20466433(LivingEntityRendererStatics.TEXTURE_BRIGHTNESS.m_94041999());
         GL11.glTexEnvi(8960, 8704, C_16155876.f_35825039);
         GL11.glTexEnvi(8960, C_16155876.f_75576345, 8448);
         GL11.glTexEnvi(8960, C_16155876.f_00025418, C_16155876.f_43770440);
         GL11.glTexEnvi(8960, C_16155876.f_12273186, C_16155876.f_37399854);
         GL11.glTexEnvi(8960, C_16155876.f_46896304, 768);
         GL11.glTexEnvi(8960, C_16155876.f_04149705, 768);
         GL11.glTexEnvi(8960, C_16155876.f_79691753, 7681);
         GL11.glTexEnvi(8960, C_16155876.f_83994298, C_16155876.f_43770440);
         GL11.glTexEnvi(8960, C_16155876.f_41745420, 770);
         C_37925375.m_79158255(C_16155876.f_46745136);
         return true;
      }
   }

   @Inject(method = "m_07703373(Lnet/minecraft/unmapped/C_74425583;FZ)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setupOverlayColor$1(C_74425583 value, float f, boolean flag, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$LivingEntityRenderer$setupOverlayColor(value, f, flag);
      cir.setReturnValue(result);
   }

   public boolean augustus$patch$LivingEntityRenderer$shouldRenderNameTag(C_74425583 entity) {
      C_57778754 thePlayer = Minecraft.m_20213497().f_28396371;
      boolean flag = entity != thePlayer || ClientManagers.moduleManager.nameTags.isToggled() && ClientManagers.moduleManager.nameTags.myself.getValue();
      if (entity instanceof C_40996800 && flag) {
         if (ClientManagers.moduleManager.antiBot.isBot(entity)) {
            return false;
         }

         C_72624737 team = entity.m_00786958();
         C_72624737 team2 = thePlayer.m_00786958();
         if (team != null) {
            if (ClientManagers.moduleManager.nameTags.isToggled() && ClientManagers.moduleManager.nameTags.invisibleTeam.getValue()) {
               return true;
            }

            C_57654234 nameTagVisibility = team.m_57369594();
            switch (nameTagVisibility) {
               case f_06524193:
                  return true;
               case f_95438097:
                  return false;
               case f_34109530:
                  return team2 == null || team.m_06445273(team2);
               case f_46908401:
                  return team2 == null || !team.m_06445273(team2);
               default:
                  return true;
            }
         }
      }

      return Minecraft.m_28306370()
         && flag
         && (!entity.m_92789396(thePlayer) || ClientManagers.moduleManager.nameTags.isToggled() && ClientManagers.moduleManager.nameTags.invisible.getValue())
         && entity.f_31600557 == null;
   }

   @Inject(method = "m_00180693(Lnet/minecraft/unmapped/C_74425583;)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$shouldRenderNameTag$2(C_74425583 value, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$LivingEntityRenderer$shouldRenderNameTag(value);
      cir.setReturnValue(result);
   }

   public void augustus$patch$LivingEntityRenderer$render(C_74425583 entity, double d, double d2, double d3, float f, float f2) {
      if (ClientManagers.moduleManager.chams.isToggled()) {
         ClientManagers.moduleManager.chams.beginEntityChams(entity);
      }

      if (LivingEntityRendererStatics.ANIMATE_MODEL_LIVING) {
         entity.f_18020014 = 1.0F;
      }

      C_37925375.m_55305366();
      C_37925375.m_96682108();
      this.f_16171538.f_48140049 = this.m_98863281(entity, f2);
      this.f_16171538.f_12948580 = entity.m_38054694();
      this.f_16171538.f_34563511 = entity.m_44255174();

      try {
         GL11.glPushMatrix();
         float f3 = this.m_12164881(entity.f_14416847, entity.f_21972499, f2);
         float f4 = this.m_12164881(entity.f_28781883, entity.f_50412996, f2);
         float f5 = f4 - f3;
         if (this.f_16171538.f_12948580 && entity.f_03824457 instanceof C_74425583) {
            C_74425583 ridingEntity = (C_74425583)entity.f_03824457;
            f3 = this.m_12164881(ridingEntity.f_14416847, ridingEntity.f_21972499, f2);
            f5 = f4 - f3;
            float f6 = C_45510667.m_83449261(f5);
            if (f6 < -85.0F) {
               f6 = -85.0F;
            }

            if (f6 >= 85.0F) {
               f6 = 85.0F;
            }

            f3 = f4 - f6;
            if (f6 * f6 > 2500.0F) {
               f3 += f6 * 0.2F;
            }

            f5 = f4 - f3;
         }

         float f7;
         if (entity == super.f_93698334.f_95552023) {
            f7 = entity.prevRotationPitchHead + (entity.rotationPitchHead - entity.prevRotationPitchHead) * f2;
         } else {
            f7 = entity.f_45219594 + (entity.f_03549461 - entity.f_45219594) * f2;
         }

         this.m_79396045(entity, d, d2, d3);
         float f8 = this.m_09836634(entity, f2);
         this.m_31392796(entity, f8, f3, f2);
         C_37925375.m_64123799();
         C_37925375.m_77345436(-1.0F, -1.0F, 1.0F);
         this.m_02593339(entity, f2);
         float f9 = 0.0625F;
         C_37925375.m_36201038(0.0F, -1.5078125F, 0.0F);
         float f10 = entity.f_47083104 + (entity.f_18020014 - entity.f_47083104) * f2;
         float f11 = entity.f_00715684 - entity.f_18020014 * (1.0F - f2);
         if (entity.m_44255174()) {
            f11 *= 3.0F;
         }

         if (f10 > 1.0F) {
            f10 = 1.0F;
         }

         C_37925375.m_65692258();
         this.f_16171538.m_47190805(entity, f11, f10, f2);
         this.f_16171538.m_42818616(f11, f10, f8, f5, f7, 0.0625F, entity);
         if (CustomEntityModels.isActive()) {
            this.renderEntity = entity;
            this.renderLimbSwing = f11;
            this.renderLimbSwingAmount = f10;
            this.renderAgeInTicks = f8;
            this.renderHeadYaw = f5;
            this.renderHeadPitch = f7;
            this.renderScaleFactor = f9;
            this.renderPartialTicks = f2;
         }

         if (this.f_44076704) {
            boolean flag = this.m_88630402(entity);
            this.renderModel(
               entity,
               f11,
               f10,
               f8,
               f5,
               f7,
               0.0625F,
               ClientManagers.moduleManager.esp.isToggled() && ClientManagers.moduleManager.esp.isValidTargetEntity(entity),
               true
            );
            if (flag) {
               this.m_04737958();
            }
         } else {
            boolean flag2 = this.m_72848849(entity, f2);
            if (EmissiveTextures.isActive()) {
               EmissiveTextures.beginRender();
            }

            if (this.renderModelPushMatrix) {
               C_37925375.m_55305366();
            }

            if (ClientManagers.moduleManager.chams.isToggled()
               && ClientManagers.moduleManager.chams.shouldRenderEntityChams(entity)
               && ClientManagers.moduleManager.chams.coloredEntityChams.getValue()) {
               if (Config.isShaderPackLoaded() && GameRendererStatics.shaderProgramSwitchEnabled) {
                  Shaders.useProgram(Shaders.ProgramNone);
               }

               if (ClientManagers.moduleManager.chams.renderTextureEntity.getValue() && !ClientManagers.moduleManager.chams.onlyThroughWallsEntities.getValue()
                  )
                {
                  this.renderModel(
                     entity,
                     f11,
                     f10,
                     f8,
                     f5,
                     f7,
                     0.0625F,
                     ClientManagers.moduleManager.antiInvisibles.isToggled() && ClientManagers.moduleManager.antiInvisibles.shouldRevealEntity(entity),
                     true
                  );
               }

               boolean isLightingEnabled = GlStateManagerStatics.isLightingEnabled();
               boolean isDepthEnabled = GlStateManagerStatics.isDepthEnabled();
               boolean isTexture2DEnabled = GlStateManagerStatics.isTexture2DEnabled();
               C_37925375.m_94088189();
               C_37925375.m_55656894(770, 771, 0, 0);
               C_37925375.m_04437956();
               C_37925375.m_21251773();
               RenderUtil.setGlColor(ClientManagers.moduleManager.chams.entityColor.getColorInt(0));
               C_37925375.m_52015173();
               this.renderModel(
                  entity,
                  f11,
                  f10,
                  f8,
                  f5,
                  f7,
                  0.0625F,
                  ClientManagers.moduleManager.antiInvisibles.isToggled() && ClientManagers.moduleManager.antiInvisibles.shouldRevealEntity(entity),
                  false
               );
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
               if (ClientManagers.moduleManager.chams.onlyThroughWallsEntities.getValue()) {
                  this.renderModel(
                     entity,
                     f11,
                     f10,
                     f8,
                     f5,
                     f7,
                     0.0625F,
                     ClientManagers.moduleManager.antiInvisibles.isToggled() && ClientManagers.moduleManager.antiInvisibles.shouldRevealEntity(entity),
                     true
                  );
               }

               if (Config.isShaderPackLoaded() && GameRendererStatics.shaderProgramSwitchEnabled) {
                  Shaders.useProgram(Shaders.activeProgram);
               }
            } else {
               this.renderModel(
                  entity,
                  f11,
                  f10,
                  f8,
                  f5,
                  f7,
                  0.0625F,
                  ClientManagers.moduleManager.antiInvisibles.isToggled() && ClientManagers.moduleManager.antiInvisibles.shouldRevealEntity(entity),
                  true
               );
            }

            if (this.renderModelPushMatrix) {
               C_37925375.m_23590488();
            }

            if (EmissiveTextures.isActive()) {
               if (EmissiveTextures.hasEmissive()) {
                  this.renderModelPushMatrix = true;
                  EmissiveTextures.beginRenderEmissive();
                  C_37925375.m_55305366();
                  this.renderModel(entity, f11, f10, f8, f5, f7, f9, false, true);
                  C_37925375.m_23590488();
                  EmissiveTextures.endRenderEmissive();
               }

               EmissiveTextures.endRender();
            }

            if (flag2) {
               this.m_61621617();
            }

            C_37925375.m_94091499(true);
            if (!(entity instanceof C_40996800) || !((C_40996800)entity).m_13836848()) {
               this.m_27449623(entity, f11, f10, f2, f8, f5, f7, 0.0625F);
            }

            if (CustomEntityModels.isActive()) {
               this.renderEntity = null;
            }
         }

         C_37925375.m_73776498();
         GL11.glPopMatrix();
      } catch (Exception e) {
         f_00993959.error("Couldn't render entity", e);
      }

      RenderEntityListener.onRenderEntity(entity, this, f2, d, d2, d3);
      C_37925375.m_79158255(C_16155876.f_37399854);
      C_37925375.m_33736929();
      C_37925375.m_79158255(C_16155876.f_46745136);
      C_37925375.m_15324905();
      C_37925375.m_23590488();
      if (!this.f_44076704) {
         this.m_58971924(entity, d, d2, d3, f, f2);
      }

      if (ClientManagers.moduleManager.chams.isToggled()) {
         ClientManagers.moduleManager.chams.endEntityChams();
      }
   }

   @Inject(method = "m_91367739(Lnet/minecraft/unmapped/C_74425583;DDDFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$3(C_74425583 value, double d, double d2, double d3, float f, float f2, CallbackInfo ci) {
      this.augustus$patch$LivingEntityRenderer$render(value, d, d2, d3, f, f2);
      ci.cancel();
   }

   public void augustus$patch$LivingEntityRenderer$renderNameTag(C_74425583 entity, double d, double d2, double d3) {
      if (this.m_00180693(entity)
         && (
            entity instanceof C_40996800
               ? !ClientManagers.moduleManager.antiStrike.shouldHidePlayerNameTags()
               : !ClientManagers.moduleManager.antiStrike.shouldHideOtherNameTags()
         )
         && entity.isRenderNameTag()) {
         double distanceSqToEntity = entity.m_10588239(super.f_93698334.f_95552023);
         float f = entity.m_40164672() ? LivingEntityRendererStatics.NAME_TAG_RANGE_SNEAK : LivingEntityRendererStatics.NAME_TAG_RANGE;
         boolean flag = entity instanceof C_40996800 && ClientManagers.moduleManager.nameTags.isToggled();
         if (distanceSqToEntity < f * f || flag) {
            if (Config.isShaderPackLoaded() && GameRendererStatics.shaderNameTagFix) {
               Shaders.useProgram(Shaders.ProgramNone);
            }

            String displayNameString = entity.getDisplayNameString();
            if (entity instanceof C_23527099) {
               String name = ((C_40996800)entity).m_37763343().getName();
               if (ClientManagers.moduleManager.midClick.isFriend(name, true) && ClientManagers.moduleManager.midClick.isToggled()) {
                  String str = StringUtils.replace(displayNameString, name, (ClientManagers.moduleManager.midClick.simple.getValue() ? "§l" : "§a§l") + name);
                  if (!ClientManagers.moduleManager.midClick.simple.getValue()) {
                     displayNameString = "§7[§2§lFriend§7]§9 " + str;
                  } else {
                     displayNameString = str;
                  }
               }

               if (ClientManagers.moduleManager.murdererFinder.isMurderer(name)) {
                  displayNameString = displayNameString + " §7[§4Murderer§7]§9";
               }
            }

            float f2 = 0.02666667F;
            C_37925375.m_65380947(516, 0.1F);
            if (entity.m_40164672() && !Augustus.getInstance().getModuleManager().nameTags.isToggled()) {
               C_23014920 fontRenderer = this.m_43404092();
               C_37925375.m_55305366();
               C_37925375.m_36201038((float)d, (float)d2 + entity.f_80245663 + 0.5F - (entity.m_44255174() ? entity.f_80245663 / 2.0F : 0.0F), (float)d3);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               C_37925375.m_51248307(-super.f_93698334.f_72637476, 0.0F, 1.0F, 0.0F);
               C_37925375.m_51248307(super.f_93698334.f_56957493, 1.0F, 0.0F, 0.0F);
               C_37925375.m_77345436(-0.02666667F, -0.02666667F, 0.02666667F);
               C_37925375.m_36201038(0.0F, 9.374999F, 0.0F);
               C_37925375.m_04437956();
               C_37925375.m_94091499(false);
               C_37925375.m_94088189();
               C_37925375.m_52015173();
               C_37925375.m_55656894(770, 771, 1, 0);
               int n = fontRenderer.m_09235706(displayNameString) / 2;
               C_96603444 instance = C_96603444.m_23865043();
               C_93396801 worldRenderer = instance.m_74061400();
               worldRenderer.m_90389466(7, C_90362304.f_58409821);
               worldRenderer.m_07150154(-n - 1, -1.0, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
               worldRenderer.m_07150154(-n - 1, 8.0, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
               worldRenderer.m_07150154(n + 1, 8.0, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
               worldRenderer.m_07150154(n + 1, -1.0, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
               instance.m_70070273();
               C_37925375.m_33736929();
               C_37925375.m_94091499(true);
               fontRenderer.m_72964882(displayNameString, -n, 0, 553648127);
               C_37925375.m_58735801();
               C_37925375.m_72824863();
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               C_37925375.m_23590488();
            } else {
               this.renderOffsetLivingLabel(
                  entity, d, d2 - (entity.m_44255174() ? entity.f_80245663 / 2.0F : 0.0), d3, displayNameString, distanceSqToEntity, false
               );
            }

            if (Config.isShaderPackLoaded() && GameRendererStatics.shaderNameTagFix) {
               Shaders.useProgram(Shaders.activeProgram);
            }
         }
      }
   }

   @Inject(method = "m_57999929(Lnet/minecraft/unmapped/C_74425583;DDD)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderNameTag$4(C_74425583 value, double d, double d2, double d3, CallbackInfo ci) {
      this.augustus$patch$LivingEntityRenderer$renderNameTag(value, d, d2, d3);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_32232284;Lnet/minecraft/unmapped/C_36076665;F)V", at = @At("RETURN"), require = 0)
   private void augustus$initFields$0(C_32232284 value, C_36076665 value2, float f, CallbackInfo ci) {
      this.renderModelPushMatrix = this.f_16171538 instanceof C_43033811;
   }
}
