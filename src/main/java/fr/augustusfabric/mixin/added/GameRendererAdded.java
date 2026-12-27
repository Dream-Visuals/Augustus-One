package fr.augustusfabric.mixin.added;

import com.google.common.base.Predicates;
import fr.augustusfabric.compat.Ctors;
import fr.augustusfabric.compat.optifine.Config;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventZoom;
import net.augustus.events.listeners.ZoomListener;
import net.augustus.modules.movement.FreeCam;
import net.augustus.modules.render.CustomZoom;
import net.augustus.modules.render.FovModifier;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.animation.AnimationUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_11036025;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_54930763;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_93577926;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_03140863.class)
public abstract class GameRendererAdded extends C_03140863 {
   protected GameRendererAdded() {
      super((net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_52500310)null);
   }

   @Shadow private net.minecraft.unmapped.C_54930763 f_03716156;
   @Shadow private boolean f_03957374;
   @Shadow private float f_40701228;
   @Shadow private boolean f_41773555;
   @Shadow private net.minecraft.unmapped.C_54930763 f_52160030;
   @Shadow private net.minecraft.client.Minecraft f_61271335;
   @Shadow private float f_94566859;

   public float clipDistance;
   public boolean fogStandard;
   public boolean wasZooming;

   public void getMouseOver(float f, boolean flag) {
      C_42232651 renderViewEntity = this.f_61271335.m_67314413();
      if (renderViewEntity != null && this.f_61271335.f_26407825 != null) {
         this.f_61271335.f_40149437.m_31706472("pick");
         this.f_61271335.f_30642501 = (C_42232651)null;
         double buildRange = ClientManagers.moduleManager.range.getBuildRange(this.f_61271335.f_17639899.m_36718273());
         if (ClientManagers.moduleManager.teleport.isToggled()) {
            buildRange = 200.0;
         }

         boolean flag2 = false;
         double d = 0.0;
         double d2 = 0.0;
         double d3 = 0.0;
         double d4 = 0.0;
         double d5 = 0.0;
         double d6 = 0.0;
         if (ClientManagers.moduleManager.freeCam.isToggled() && ClientManagers.moduleManager.freeCam.updateRaytrace.getValue()) {
            FreeCam freeCam = ClientManagers.moduleManager.freeCam;
            d = renderViewEntity.f_78826675;
            d3 = renderViewEntity.f_31030949;
            d5 = renderViewEntity.f_97691941;
            renderViewEntity.f_78826675 = freeCam.cameraPos.f_96140729;
            renderViewEntity.f_31030949 = freeCam.cameraPos.f_95060918;
            renderViewEntity.f_97691941 = freeCam.cameraPos.f_88390642;
            renderViewEntity.f_59999765 = freeCam.prevCameraPos.f_96140729;
            renderViewEntity.f_90348373 = freeCam.prevCameraPos.f_95060918;
            renderViewEntity.f_88346412 = freeCam.prevCameraPos.f_88390642;
            flag2 = true;
         }

         this.f_61271335.f_81460813 = renderViewEntity.m_85711859(buildRange, f);
         double d7 = buildRange;
         C_94584382 positionEyes = renderViewEntity.m_53162711(f);
         boolean flag3 = false;
         if (this.f_61271335.f_17639899.m_13345205()) {
            buildRange = 6.0;
            d7 = 6.0;
         } else if (buildRange > 3.0) {
            flag3 = true;
         }

         if (this.f_61271335.f_81460813 == null
            || ClientManagers.moduleManager.range.isCombatRangeActive() && ClientManagers.moduleManager.range.throughWalls.getValue()) {
            if (ClientManagers.moduleManager.range.isCombatRangeActive()) {
               if (ClientManagers.moduleManager.fixes.isIntaveFixEnabled()) {
                  d7 = 6.0;
               }

               d7 = Math.max(d7, ClientManagers.moduleManager.range.getCurrentRange());
            }
         } else {
            d7 = this.f_61271335.f_81460813.f_94083482.m_74339345(positionEyes);
         }

         if (ClientManagers.moduleManager.fixes.isIntaveFixEnabled()) {
            buildRange = 6.0;
         }

         buildRange = Math.max(buildRange, ClientManagers.moduleManager.range.getCurrentRange());
         C_94584382 look = renderViewEntity.m_95361306(f);
         C_94584382 vec = positionEyes.m_88858529(look.f_96140729 * buildRange, look.f_95060918 * buildRange, look.f_88390642 * buildRange);
         this.f_53007848 = null;
         C_94584382 vec2 = null;
         float f2 = 1.0F;
         List list = this.f_61271335
            .f_26407825
            .m_37011560(
               renderViewEntity,
               renderViewEntity.m_41837471()
                  .m_92810883(look.f_96140729 * buildRange, look.f_95060918 * buildRange, look.f_88390642 * buildRange)
                  .m_76425512(f2, f2, f2),
               Predicates.and(C_11036025.f_92919607, new EntityCollidablePredicate(this))
            );
         double d8 = d7;

         for (int i = 0; i < list.size(); i++) {
            C_42232651 entity = (C_42232651)list.get(i);
            float collisionBorderSize = entity.m_27118460();
            C_82690114 entityBoundingBox = entity.m_41837471();
            if (ClientManagers.moduleManager.hitBox.isToggled()) {
               entityBoundingBox = ClientManagers.moduleManager.hitBox.getExpandedBoundingBox(entity, collisionBorderSize);
            } else {
               entityBoundingBox = entityBoundingBox.m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            }

            C_24654288 hit2 = entityBoundingBox.m_06512568(positionEyes, vec);
            if (entityBoundingBox.m_95858943(positionEyes)) {
               if (d8 >= 0.0) {
                  this.f_53007848 = entity;
                  vec2 = hit2 == null ? positionEyes : hit2.f_94083482;
                  d8 = 0.0;
               }
            } else if (hit2 != null) {
               double d9 = positionEyes.m_74339345(hit2.f_94083482);
               if (d9 < d8 || d8 == 0.0) {
                  if (entity == renderViewEntity.f_03824457) {
                     if (d8 == 0.0) {
                        this.f_53007848 = entity;
                        vec2 = hit2.f_94083482;
                     }
                  } else {
                     this.f_53007848 = entity;
                     vec2 = hit2.f_94083482;
                     d8 = d9;
                  }
               }
            }
         }

         if (this.f_61271335.f_17639899 != null && this.f_61271335.f_28396371 != null && ClientManagers.moduleManager.noMiningTrace.shouldIgnoreEntities()
            || flag) {
            this.f_53007848 = null;
         }

         if (this.f_53007848 != null
            && flag3
            && positionEyes.m_74339345(vec2)
               > (
                  ClientManagers.moduleManager.range.isCombatRangeActive() && this.f_61271335.f_28396371.m_22973163(this.f_53007848) < 6.0F
                     ? ClientManagers.moduleManager.range.getCurrentRange()
                     : 3.0
               )) {
            this.f_53007848 = null;
            this.f_61271335.f_81460813 = new C_24654288(C_25850426.f_05942551, vec2, (C_28786548)null, new C_32594356(vec2));
         }

         if (this.f_53007848 != null && (d8 < d7 || this.f_61271335.f_81460813 == null)) {
            this.f_61271335.f_81460813 = new C_24654288(this.f_53007848, vec2);
            if (this.f_53007848 instanceof C_74425583 || this.f_53007848 instanceof C_26894433) {
               C_42232651 pointedEntity2 = this.f_53007848;
               this.f_61271335.f_30642501 = pointedEntity2;
            }
         }

         if (flag2) {
            renderViewEntity.f_78826675 = d;
            renderViewEntity.f_31030949 = d3;
            renderViewEntity.f_97691941 = d5;
            renderViewEntity.f_59999765 = d2;
            renderViewEntity.f_90348373 = d4;
            renderViewEntity.f_88346412 = d6;
         }
      }

      if (f == 1.0F) {
         this.f_61271335.lastObjectMouseOver = Ctors.new_HitResult(this.f_61271335.f_81460813);
      }
   }

   public void setupOverlayRendering(C_43718703 sr) {
      C_37925375.m_10221654(256);
      C_37925375.m_76931806(5889);
      C_37925375.m_89802155();
      C_37925375.m_80062613(0.0, sr.m_31221441(), sr.m_98453558(), 0.0, 1000.0, 3000.0);
      C_37925375.m_76931806(5888);
      C_37925375.m_89802155();
      C_37925375.m_36201038(0.0F, 0.0F, -2000.0F);
   }

   public float augustus$patch$GameRenderer$getFov(float f, boolean flag) {
      if (this.f_03957374) {
         return 90.0F;
      } else {
         C_42232651 renderViewEntity = this.f_61271335.m_67314413();
         float f2 = 70.0F;
         if (flag) {
            f2 = this.f_61271335.f_58088711.f_24379561;
            FovModifier fovModifier = ClientManagers.moduleManager.fovModifier;
            if (fovModifier.isToggled()) {
               f2 = (float)fovModifier.defaultFov.getValue();
               boolean flag2 = this.f_61271335.f_28396371.m_27258118(C_26934808.f_83121517) && MoveUtil.isMoving();
               boolean isSprinting = this.f_61271335.f_28396371.m_27780286();
               float f3 = f2;
               if (isSprinting || flag2) {
                  f3 = flag2 ? (float)fovModifier.speedFov.getValue() : (float)fovModifier.sprintFov.getValue();
               }

               if (isSprinting != fovModifier.wasSprinting || flag2 != fovModifier.wasSpeedActive) {
                  fovModifier.fovAnimation
                     .start(
                        Math.max(1, (int)fovModifier.animationTime.getValue()),
                        AnimationUtil.parseEasingType(fovModifier.animationModes.getSelectedValue()),
                        f3 > fovModifier.previousFov ? 1 : 0,
                        false
                     );
               }

               f2 = (float)(f3 + (fovModifier.previousFov - f3) * fovModifier.fovAnimation.getEasedProgress());
               if (isSprinting != fovModifier.wasSprinting || flag2 != fovModifier.wasSpeedActive) {
                  fovModifier.previousFov = fovModifier.targetFov;
                  fovModifier.targetFov = f3;
               }

               fovModifier.wasSprinting = isSprinting;
               fovModifier.wasSpeedActive = flag2;
            }

            if (Config.isDynamicFov()
               && (!ClientManagers.moduleManager.fovModifier.isToggled() || !ClientManagers.moduleManager.fovModifier.ignoreDynamicFov.getValue())) {
               f2 *= this.f_40701228 + (this.f_94566859 - this.f_40701228) * f;
            }
         }

         boolean flag3 = false;
         if (this.f_61271335.f_70816363 == null) {
            flag3 = C_76792751.m_40094820(this.f_61271335.f_58088711.ofKeyBindZoom);
         }

         boolean flag4 = flag3;
         if (ClientManagers.moduleManager.customZoom.isToggled()) {
            CustomZoom customZoom = ClientManagers.moduleManager.customZoom;
            if (flag3 != this.wasZooming) {
               AnimationUtil zoomAnimation = customZoom.getZoomAnimation();
               int value = (int)customZoom.animationTime.getValue();
               customZoom.getZoomAnimation();
               zoomAnimation.start(value, AnimationUtil.parseEasingType(customZoom.animationModes.getSelectedValue()), flag3 ? 1 : 0, true);
            }

            if (!flag3
               && customZoom.getZoomAnimation().getLinearProgress() < 1.0
               && Config.zoomMode
               && !customZoom.animationModes.getSelectedValue().equals("None")) {
               flag3 = true;
            }
         }

         this.wasZooming = flag4;
         if (flag3) {
            if (!Config.zoomMode) {
               Config.zoomMode = true;
               Config.zoomSmoothCamera = this.f_61271335.f_58088711.f_49392766;
               this.f_61271335.f_58088711.f_49392766 = true;
               this.f_61271335.f_48619021.f_25652939 = true;
            }

            if (Config.zoomMode) {
               EventZoom event = ZoomListener.postZoom(4.0F);
               f2 /= event.getFovMultiplier();
            }
         } else if (Config.zoomMode) {
            Config.zoomMode = false;
            this.f_61271335.f_58088711.f_49392766 = false;
            this.f_03716156 = new C_54930763();
            this.f_52160030 = new C_54930763();
            this.f_61271335.f_48619021.f_25652939 = true;
         }

         if (renderViewEntity instanceof C_74425583 && ((C_74425583)renderViewEntity).getCurrentHealth() <= 0.0F) {
            float f5 = ((C_74425583)renderViewEntity).f_74213954 + f;
            f2 /= (1.0F - 500.0F / (f5 + 500.0F)) * 2.0F + 1.0F;
         }

         if (C_93577926.m_96885764(this.f_61271335.f_26407825, renderViewEntity, f).m_80029306() == C_89604096.f_99458234) {
            f2 = f2 * 60.0F / 70.0F;
         }

         return f2;
      }
   }

   @Inject(method = "m_68068742(FZ)F", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getFov$0(float f, boolean flag, CallbackInfoReturnable cir) {
      Float result = this.augustus$patch$GameRenderer$getFov(f, flag);
      cir.setReturnValue(result);
   }

   public boolean augustus$patch$GameRenderer$shouldRenderBlockOutline() {
      if (!this.f_41773555) {
         return false;
      } else {
         C_42232651 renderViewEntity = this.f_61271335.m_67314413();
         boolean flag = renderViewEntity instanceof C_40996800 && !this.f_61271335.f_58088711.f_06955029;
         if (flag
            && !((C_40996800)renderViewEntity).f_77844715.f_90521408
            && (
               !ClientManagers.moduleManager.blockOverlay.isToggled()
                  || ClientManagers.moduleManager.blockOverlay.isToggled() && !ClientManagers.moduleManager.blockOverlay.inAdventureMode.getValue()
            )) {
            C_88708284 currentEquippedItem = ((C_40996800)renderViewEntity).m_01577449();
            if (this.f_61271335.f_81460813 != null && this.f_61271335.f_81460813.f_92820457 == C_25850426.f_13890456) {
               C_32594356 blockPos = this.f_61271335.f_81460813.m_76126067();
               C_15815210 blockState = this.f_61271335.f_26407825.m_77852500(blockPos);
               C_81592558 block = blockState.m_41958956();
               if (this.f_61271335.f_17639899.m_01999747() == C_36868821.f_72834269) {
                  flag = blockState.m_41958956().m_48193954() && this.f_61271335.f_26407825.m_40611090(blockPos) instanceof C_43616774;
               } else {
                  flag = currentEquippedItem != null && (currentEquippedItem.m_68410444(block) || currentEquippedItem.m_77583857(block));
               }
            }
         }

         return flag;
      }
   }

   @Inject(method = "m_02087150()Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$shouldRenderBlockOutline$1(CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$GameRenderer$shouldRenderBlockOutline();
      cir.setReturnValue(result);
   }

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/unmapped/C_52500310;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(Minecraft mc, C_52500310 value, CallbackInfo ci) {
      this.fogStandard = false;
      this.clipDistance = 128.0F;
   }
}
