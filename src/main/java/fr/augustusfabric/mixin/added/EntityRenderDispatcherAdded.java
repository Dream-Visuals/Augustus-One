package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.WorldRendererStatics;
import fr.augustusfabric.compat.optifine.CustomEntityModels;
import fr.augustusfabric.compat.optifine.Shaders;
import java.util.Collections;
import java.util.Map;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventPlayerView;
import net.augustus.events.listeners.PlayerViewListener;
import net.augustus.settings.ColorSetting;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_29057998;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_52791181;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94377999;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_32232284.class)
public abstract class EntityRenderDispatcherAdded extends C_32232284 {
   protected EntityRenderDispatcherAdded() {
      super((net.minecraft.unmapped.C_82920792)null, (net.minecraft.unmapped.C_84615110)null);
   }

   @Shadow private boolean f_04123089;
   @Shadow private java.util.Map f_27709945;
   @Shadow private net.minecraft.unmapped.C_34859172 f_51928510;
   @Shadow private net.minecraft.unmapped.C_23014920 f_58629486;
   @Shadow private double f_68565178;
   @Shadow private double f_74828668;
   @Shadow private double f_85791452;
   @Shadow private boolean f_93250883;

   public C_53593123 renderRender;

   public double getRenderPosX() {
      return this.f_68565178;
   }

   public double getRenderPosY() {
      return this.f_74828668;
   }

   public double getRenderPosZ() {
      return this.f_85791452;
   }

   public Map getSkinMap() {
      return Collections.unmodifiableMap(this.f_27709945);
   }

   public void renderDebugBoundingBox(C_42232651 entity, double d, double d2, double d3, float f, float f2, boolean flag, int n, int n2, int n3, int n4) {
      if (!Shaders.isShadowPass) {
         C_37925375.m_94091499(false);
         C_37925375.m_52015173();
         C_37925375.m_04437956();
         C_37925375.m_96682108();
         C_37925375.m_72824863();
         float f3 = entity.f_89295741 / 2.0F;
         C_82690114 entityBoundingBox = entity.m_41837471();
         WorldRendererStatics.drawOutlinedBoundingBox(
            entityBoundingBox.f_87518512 - entity.f_78826675 + d,
            entityBoundingBox.f_80314167 - entity.f_31030949 + d2,
            entityBoundingBox.f_85940458 - entity.f_97691941 + d3,
            entityBoundingBox.f_89130367 - entity.f_78826675 + d,
            entityBoundingBox.f_98553650 - entity.f_31030949 + d2,
            entityBoundingBox.f_24562106 - entity.f_97691941 + d3,
            n,
            n2,
            n3,
            n4
         );
         if (entity instanceof C_74425583 && !ClientManagers.moduleManager.legacyAnimations.isLegacyDebugHitBoxEnabled()) {
            float f4 = 0.01F;
            WorldRendererStatics.drawOutlinedBoundingBox(
               d - f3, d2 + entity.m_75246573() - 0.01F, d3 - f3, d + f3, d2 + entity.m_75246573() + 0.01F, d3 + f3, 255, 0, 0, 255
            );
         }

         if (flag && !ClientManagers.moduleManager.legacyAnimations.isLegacyDebugHitBoxEnabled()) {
            C_96603444 instance = C_96603444.m_23865043();
            C_93396801 worldRenderer = instance.m_74061400();
            C_94584382 look = entity.m_95361306(f2);
            worldRenderer.m_90389466(3, C_90362304.f_58409821);
            worldRenderer.m_07150154(d, d2 + entity.m_75246573(), d3).m_78017585(0, 0, 255, 255).m_27858740();
            worldRenderer.m_07150154(d + look.f_96140729 * 2.0, d2 + entity.m_75246573() + look.f_95060918 * 2.0, d3 + look.f_88390642 * 2.0)
               .m_78017585(0, 0, 255, 255)
               .m_27858740();
            instance.m_70070273();
         }

         C_37925375.m_33736929();
         C_37925375.m_58735801();
         C_37925375.m_15324905();
         C_37925375.m_72824863();
         C_37925375.m_94091499(true);
      }
   }

   public C_53593123 augustus$patch$EntityRenderDispatcher$getRenderer(C_42232651 entity) {
      if (!(entity instanceof C_23527099)) {
         return this.m_50518716(entity.getClass());
      } else {
         String str;
         if (ClientManagers.moduleManager.customSkin.isToggled() && entity instanceof C_57778754) {
            str = ClientManagers.moduleManager.customSkin.skinMode.getSelectedValue();
         } else {
            str = ((C_23527099)entity).m_63406370();
         }

         C_34859172 renderPlayer = (C_34859172)this.f_27709945.get(str);
         return renderPlayer != null ? renderPlayer : this.f_51928510;
      }
   }

   @Inject(method = "m_12262986(Lnet/minecraft/unmapped/C_42232651;)Lnet/minecraft/unmapped/C_53593123;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getRenderer$0(C_42232651 value, CallbackInfoReturnable cir) {
      C_53593123 value2 = this.augustus$patch$EntityRenderDispatcher$getRenderer(value);
      cir.setReturnValue(value2);
   }

   public void augustus$patch$EntityRenderDispatcher$prepare(
      C_64041439 world, C_23014920 fontRenderer, C_42232651 entity, C_42232651 entity2, C_76792751 gameSettings, float f
   ) {
      this.f_66534697 = world;
      this.f_55506873 = gameSettings;
      this.f_95552023 = entity;
      this.f_37411277 = entity2;
      this.f_58629486 = fontRenderer;
      if (entity instanceof C_74425583 && ((C_74425583)entity).m_18110524()) {
         C_15815210 blockState = world.m_77852500(new C_32594356(entity));
         if (blockState.m_41958956() == C_53524147.f_43394770) {
            this.f_72637476 = ((C_28786548)blockState.m_55588988(C_75957563.f_68133861)).m_41789645() * 90 + 180;
            this.f_56957493 = 0.0F;
         }
      } else {
         this.f_72637476 = entity.f_74900774 + (entity.f_80130373 - entity.f_74900774) * f;
         this.f_56957493 = entity.f_45219594 + (entity.f_03549461 - entity.f_45219594) * f;
         EventPlayerView event = PlayerViewListener.onPlayerView(this.f_56957493, this.f_72637476, f);
         this.f_56957493 = event.getPlayerViewX();
         this.f_72637476 = event.getPlayerViewY();
      }

      if (gameSettings.f_33865429 == 2) {
         this.f_72637476 += 180.0F;
      }

      this.f_38088493 = entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * f;
      this.f_85335818 = entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * f;
      this.f_51446732 = entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * f;
   }

   @Inject(
      method = "m_62512441(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_23014920;Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_76792751;F)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$prepare$1(C_64041439 value, C_23014920 value2, C_42232651 value3, C_42232651 value4, C_76792751 value5, float f, CallbackInfo ci) {
      this.augustus$patch$EntityRenderDispatcher$prepare(value, value2, value3, value4, value5, f);
      ci.cancel();
   }

   public boolean augustus$patch$EntityRenderDispatcher$render(C_42232651 entity, double d, double d2, double d3, float f, float f2, boolean flag) {
      C_53593123 render = null;

      try {
         render = this.m_12262986(entity);
         if (render != null && this.f_60495800 != null) {
            try {
               if (render instanceof C_71252617) {
                  ((C_71252617)render).m_77412046(this.f_04123089);
               }

               if (CustomEntityModels.isActive()) {
                  this.renderRender = render;
               }

               render.m_58971924(entity, d, d2, d3, f, f2);
            } catch (Throwable e) {
               throw new C_94377999(C_95807626.m_88527793(e, "Rendering entity in world"));
            }

            try {
               if (!this.f_04123089) {
                  render.m_33586647(entity, d, d2, d3, f, f2);
               }
            } catch (Throwable e) {
               throw new C_94377999(C_95807626.m_88527793(e, "Post-rendering entity in world"));
            }

            boolean flag2 = false;
            boolean flag3 = true;
            int n = 255;
            int n2 = 255;
            int n3 = 255;
            int n4 = 255;
            if ((this.f_93250883 || (flag2 = !(flag3 = !Augustus.getInstance().getModuleManager().arrowHitboxes.isToggled()) && entity instanceof C_29057998))
               && !entity.m_69151229()
               && !flag) {
               if (flag2) {
                  ColorSetting boxColor = Augustus.getInstance().getModuleManager().arrowHitboxes.boxColor;
                  boxColor.getColorInt(0);
                  n = boxColor.getRed();
                  n2 = boxColor.getGreen();
                  n3 = boxColor.getBlue();
                  n4 = boxColor.getAlpha();
                  GL11.glLineWidth((float)Augustus.getInstance().getModuleManager().arrowHitboxes.lineWidth.getValue());
               }

               try {
                  this.renderDebugBoundingBox(entity, d, d2, d3, f, f2, flag3, n, n2, n3, n4);
               } catch (Throwable e) {
                  throw new C_94377999(C_95807626.m_88527793(e, "Rendering entity hitbox in world"));
               }

               if (flag2) {
                  GL11.glLineWidth(2.0F);
               }
            }
         } else if (this.f_60495800 != null) {
            return false;
         }

         return true;
      } catch (Throwable e) {
         C_95807626 crashReport = C_95807626.m_88527793(e, "Rendering entity in world");
         entity.m_93978925(crashReport.m_56707617("Entity being rendered"));
         C_52791181 crashReportCategory2 = crashReport.m_56707617("Renderer details");
         crashReportCategory2.m_32997861("Assigned renderer", render);
         crashReportCategory2.m_32997861("Location", C_52791181.m_00133758(d, d2, d3));
         crashReportCategory2.m_32997861("Rotation", f);
         crashReportCategory2.m_32997861("Delta", f2);
         throw new C_94377999(crashReport);
      }
   }

   @Inject(method = "m_94187705(Lnet/minecraft/unmapped/C_42232651;DDDFFZ)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$2(
      C_42232651 value, double d, double d2, double d3, float f, float f2, boolean flag, CallbackInfoReturnable cir
   ) {
      Boolean result = this.augustus$patch$EntityRenderDispatcher$render(value, d, d2, d3, f, f2, flag);
      cir.setReturnValue(result);
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_82920792;Lnet/minecraft/unmapped/C_84615110;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_82920792 value, C_84615110 value2, CallbackInfo ci) {
      this.renderRender = null;
   }
}
