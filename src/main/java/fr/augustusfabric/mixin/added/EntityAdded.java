package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.dietrichevents2.StateTypes;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.EventWebSlowDown;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.events.listeners.StepListener;
import net.augustus.events.listeners.WebSlowDownListener;
import net.augustus.modules.modes.killaura.unoise3.UNoise3RotationEngine;
import net.augustus.modules.render.esp.EntityEspBox;
import net.augustus.utils.BoundedHistoryList;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.YawPitchHelper;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_94377999;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_97987537;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_42232651.class)
public abstract class EntityAdded extends C_42232651 {
   protected EntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   @Shadow private int f_29354730;
   @Shadow private int f_56993461;
   @Shadow protected abstract void m_98543178();

   public float clientFallDistance;
   public C_82690114 collidedYBoundingBox;
   public EntityEspBox entityEspBox;
   public long lastAttackTime;
   public long lastDamageAttackTime;
   public BoundedHistoryList positionHistory;
   public boolean renderNameTag;

   public float getDistanceSqToEntityFloat(C_42232651 entity) {
      float f = (float)(this.f_78826675 - entity.f_78826675);
      float f2 = (float)(this.f_31030949 - entity.f_31030949);
      float f3 = (float)(this.f_97691941 - entity.f_97691941);
      return f * f + f2 * f2 + f3 * f3;
   }

   public float getDistanceToEntityBox(C_42232651 entity) {
      C_94584382 positionEyes = this.m_53162711(1.0F);
      float collisionBorderSize = entity.m_27118460();
      C_82690114 box = entity.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
      double d = C_45510667.m_07556073(positionEyes.f_96140729, box.f_87518512, box.f_89130367);
      double d2 = C_45510667.m_07556073(positionEyes.f_95060918, box.f_80314167, box.f_98553650);
      double d3 = C_45510667.m_07556073(positionEyes.f_88390642, box.f_85940458, box.f_24562106);
      C_94584382 vec = new C_94584382(d, d2, d3);
      return (float)new C_94584382(this.f_78826675, this.f_31030949 + this.m_75246573(), this.f_97691941).m_74339345(vec);
   }

   public double getDistanceToVec(C_94584382 vec) {
      double d = this.f_78826675 - vec.f_96140729;
      double d2 = this.f_31030949 - vec.f_95060918;
      double d3 = this.f_97691941 - vec.f_88390642;
      return C_45510667.m_14578936(d * d + d2 * d2 + d3 * d3);
   }

   public C_28786548 getHorizontalFacing(float f) {
      return C_28786548.m_59313059(C_45510667.m_80489169(f * 4.0F / 360.0F + 0.5) & 3);
   }

   public C_94584382 getInterpolatedPos(float f) {
      if (f == 1.0F) {
         return new C_94584382(this.f_78826675, this.f_31030949, this.f_97691941);
      } else {
         double d = this.f_59999765 + (this.f_78826675 - this.f_59999765) * f;
         double d2 = this.f_90348373 + (this.f_31030949 - this.f_90348373) * f;
         double d3 = this.f_88346412 + (this.f_97691941 - this.f_88346412) * f;
         return new C_94584382(d, d2, d3);
      }
   }

   public C_94584382 getLookCustom2(float f, float f2, float f3) {
      return f != 1.0F && f != 2.0F
         ? this.m_17149604(this.f_45219594 + (this.f_03549461 - this.f_45219594) * f, this.f_74900774 + (this.f_80130373 - this.f_74900774) * f)
         : this.m_17149604(f3, f2);
   }

   public boolean isInWeb() {
      return this.f_75651799;
   }

   public void setRenderNameTag(boolean flag) {
      this.renderNameTag = flag;
   }

   public boolean isRenderNameTag() {
      return this.renderNameTag;
   }

   public C_24654288 rayTraceCustom(double d, float f, float f2, float f3) {
      C_94584382 positionEyes = this.m_53162711(f);
      C_94584382 lookCustom2 = this.getLookCustom2(f, f2, f3);
      C_94584382 vec = positionEyes.m_88858529(lookCustom2.f_96140729 * d, lookCustom2.f_95060918 * d, lookCustom2.f_88390642 * d);
      return this.f_94306729
         .rayTraceBlocks(
            positionEyes.f_96140729, positionEyes.f_95060918, positionEyes.f_88390642, vec.f_96140729, vec.f_95060918, vec.f_88390642, false, false, true
         );
   }

   public C_24654288 rayTraceCustom(double d, float f, float f2, float f3, double d2, double d3, double d4) {
      d2 = f == 1.0F ? d2 : this.f_59999765 + (this.f_78826675 - this.f_59999765) * f;
      d3 = f == 1.0F ? d3 + this.m_75246573() : this.f_90348373 + (this.f_31030949 - this.f_90348373) * f + this.m_75246573();
      d4 = f == 1.0F ? d4 : this.f_88346412 + (this.f_97691941 - this.f_88346412) * f;
      if (f != 1.0F && f != 2.0F) {
         f3 = this.f_45219594 + (this.f_03549461 - this.f_45219594) * f;
         f2 = this.f_74900774 + (this.f_80130373 - this.f_74900774) * f;
      }

      float f4 = C_45510667.m_64246150(-f2 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = C_45510667.m_61414107(-f2 * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f6 = -C_45510667.m_64246150(-f3 * (float) (Math.PI / 180.0));
      float f7 = C_45510667.m_61414107(-f3 * (float) (Math.PI / 180.0));
      double d5 = f5 * f6;
      double d6 = f7;
      double d7 = f4 * f6;
      double d8 = d2 + d5 * d;
      double d9 = d3 + d6 * d;
      double d10 = d4 + d7 * d;
      return this.f_94306729.rayTraceBlocks(d2, d3, d4, d8, d9, d10, false, false, true);
   }

   public String getDisplayNameString() {
      return this.m_98997855() + C_49122968.f_97748739;
   }

   public void augustus$patch$Entity$setPositionAndAngles(double d, double d2, double d3, float f, float f2) {
      this.positionHistory.add(new C_94584382(d, d2, d3));
      this.f_09368719 = this.f_59999765 = this.f_78826675 = d;
      this.f_93723721 = this.f_90348373 = this.f_31030949 = d2;
      this.f_84066837 = this.f_88346412 = this.f_97691941 = d3;
      this.f_80130373 = f;
      this.f_03549461 = f2;
      this.m_70517412(this.f_78826675, this.f_31030949, this.f_97691941);
   }

   @Inject(method = "m_12877971(DDDFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setPositionAndAngles$0(double d, double d2, double d3, float f, float f2, CallbackInfo ci) {
      this.augustus$patch$Entity$setPositionAndAngles(d, d2, d3, f, f2);
      ci.cancel();
   }

   public void augustus$patch$Entity$setRotation(float f, float f2) {
      this.f_80130373 = f % 360.0F;
      this.f_03549461 = f2 % 360.0F;
      if (((Object)this) == Minecraft.m_20213497().f_28396371) {
         UNoise3RotationEngine.syncAllEngines(f, f2);
      }
   }

   @Inject(method = "m_35311407(FF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setRotation$1(float f, float f2, CallbackInfo ci) {
      this.augustus$patch$Entity$setRotation(f, f2);
      ci.cancel();
   }

   public float augustus$patch$Entity$getPickRadius() {
      return ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)
            || Augustus.getInstance().getModuleManager().hitBox.isToggled() && Augustus.getInstance().getModuleManager().hitBox.n18Hitbox.getValue()
         ? 0.1F
         : 0.0F;
   }

   @Inject(method = "m_27118460()F", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getPickRadius$2(CallbackInfoReturnable cir) {
      Float result = this.augustus$patch$Entity$getPickRadius();
      cir.setReturnValue(result);
   }

   public void augustus$patch$Entity$updateLocalPlayerCamera(float f, float f2) {
      if (((Object)this) instanceof C_57778754) {
         Rotation rotation = ClientManagers.rotationController.applyMouseLookDelta(f, f2);
         YawPitchHelper yawPitchHelper = Augustus.getInstance().getYawPitchHelper();
         float realPitch = yawPitchHelper.realPitch;
         float realYaw = yawPitchHelper.realYaw;
         yawPitchHelper.realYaw = (float)(yawPitchHelper.realYaw + f * 0.15);
         yawPitchHelper.realPitch = (float)(yawPitchHelper.realPitch - f2 * 0.15);
         yawPitchHelper.realPitch = C_45510667.m_08389758(yawPitchHelper.realPitch, -90.0F, 90.0F);
         yawPitchHelper.realLastPitch = yawPitchHelper.realLastPitch + (yawPitchHelper.realPitch - realPitch);
         yawPitchHelper.realLastYaw = yawPitchHelper.realLastYaw + (yawPitchHelper.realYaw - realYaw);
         float yaw = rotation.yaw;
         float f3 = yawPitchHelper.alignYawToReference(yawPitchHelper.realLastYaw, yaw);
         this.f_80130373 = rotation.yaw;
         this.f_03549461 = rotation.pitch;
         this.f_45219594 = yawPitchHelper.realLastPitch;
         this.f_74900774 = f3;
      } else {
         float rotationPitch2 = this.f_03549461;
         float rotationYaw2 = this.f_80130373;
         this.f_80130373 = (float)(this.f_80130373 + f * 0.15);
         this.f_03549461 = (float)(this.f_03549461 - f2 * 0.15);
         this.f_03549461 = C_45510667.m_08389758(this.f_03549461, -90.0F, 90.0F);
         this.f_45219594 = this.f_45219594 + (this.f_03549461 - rotationPitch2);
         this.f_74900774 = this.f_74900774 + (this.f_80130373 - rotationYaw2);
      }
   }

   @Inject(method = "m_74052865(FF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$updateLocalPlayerCamera$3(float f, float f2, CallbackInfo ci) {
      this.augustus$patch$Entity$updateLocalPlayerCamera(f, f2);
      ci.cancel();
   }

   public void augustus$patch$Entity$setPositionFromShape() {
      this.f_78826675 = (this.m_41837471().f_87518512 + this.m_41837471().f_89130367) / 2.0;
      this.f_31030949 = this.m_41837471().f_80314167;
      this.f_97691941 = (this.m_41837471().f_85940458 + this.m_41837471().f_24562106) / 2.0;
      this.positionHistory.add(new C_94584382(this.f_78826675, this.f_31030949, this.f_97691941));
   }

   @Inject(method = "m_98543178()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setPositionFromShape$4(CallbackInfo ci) {
      this.augustus$patch$Entity$setPositionFromShape();
      ci.cancel();
   }

   public void augustus$patch$Entity$setPosition(double d, double d2, double d3) {
      this.positionHistory.add(new C_94584382(d, d2, d3));
      this.f_78826675 = d;
      this.f_31030949 = d2;
      this.f_97691941 = d3;
      float f = this.f_89295741 / 2.0F;
      float height2 = this.f_80245663;
      this.m_19555511(new C_82690114(d - f, d2, d3 - f, d + f, d2 + height2, d3 + f));
   }

   @Inject(method = "m_70517412(DDD)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setPosition$5(double d, double d2, double d3, CallbackInfo ci) {
      this.augustus$patch$Entity$setPosition(d, d2, d3);
      ci.cancel();
   }

   public void augustus$patch$Entity$updatePositionAndAngles(double d, double d2, double d3, float f, float f2) {
      if (((Object)this) instanceof C_57778754 && ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_17)) {
         double d4 = C_45510667.m_07556073(d, -3.0E7, 3.0E7);
         double d5 = C_45510667.m_07556073(d3, -3.0E7, 3.0E7);
         this.f_59999765 = d4;
         this.f_90348373 = d2;
         this.f_88346412 = d5;
         this.m_70517412(d, d2, d3);
         this.f_80130373 = f % 360.0F;
         this.f_03549461 = C_45510667.m_08389758(f2, -90.0F, 90.0F) % 360.0F;
         this.f_74900774 = f;
         this.f_45219594 = f2;
      } else {
         this.positionHistory.add(new C_94584382(d, d2, d3));
         this.f_59999765 = this.f_78826675 = d;
         this.f_90348373 = this.f_31030949 = d2;
         this.f_88346412 = this.f_97691941 = d3;
         this.f_74900774 = this.f_80130373 = f;
         this.f_45219594 = this.f_03549461 = f2;
         double d6 = this.f_74900774 - f;
         if (d6 < -180.0) {
            this.f_74900774 += 360.0F;
         }

         if (d6 >= 180.0) {
            this.f_74900774 -= 360.0F;
         }

         this.m_70517412(this.f_78826675, this.f_31030949, this.f_97691941);
         this.m_35311407(f, f2);
      }
   }

   @Inject(method = "m_03000503(DDDFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$updatePositionAndAngles$6(double d, double d2, double d3, float f, float f2, CallbackInfo ci) {
      this.augustus$patch$Entity$updatePositionAndAngles(d, d2, d3, f, f2);
      ci.cancel();
   }

   public void augustus$patch$Entity$move(double d, double d2, double d3) {
      if (this.f_95719371) {
         this.m_19555511(this.m_41837471().m_64578311(d, d2, d3));
         this.m_98543178();
      } else {
         this.f_94306729.f_68173051.m_31706472("move");
         double posX2 = this.f_78826675;
         double posY2 = this.f_31030949;
         double posZ2 = this.f_97691941;
         if (this.f_75651799) {
            this.f_75651799 = false;
            EventWebSlowDown event = WebSlowDownListener.onWebSlowDown(0.25, 0.05F, false, false);
            d *= event.getHorizontalFactor();
            d2 *= event.getVerticalFactor();
            d3 *= event.getHorizontalFactor();
            if (!event.isKeepHorizontalMotion()) {
               this.f_24826402 = 0.0;
               this.f_21201587 = 0.0;
            }

            if (!event.isKeepVerticalMotion()) {
               this.f_35148123 = 0.0;
            }
         }

         double d4 = d;
         double d5 = d2;
         double d6 = d3;
         boolean isSneaking = this.m_40164672();
         boolean flag = false;
         if (((Object)this) instanceof C_57778754) {
            EventSafeWalk event2 = SafeWalkListener.onSafeWalk(StateTypes.PRE, false);
            if (event2.isDisableSneakSafeWalk()) {
               isSneaking = false;
            }

            flag = event2.isSafeWalk();
         }

         double d7 = d;
         double d8 = d3;
         boolean flag3 = (this.f_47825615 && isSneaking || flag) && ((Object)this) instanceof C_40996800;
         if (flag3) {
            double d9;
            for (d9 = 0.05; d != 0.0 && this.f_94306729.getCollidingBoundingBoxesCapped(this, this.m_41837471().m_64578311(d, -1.0, 0.0)).isEmpty(); d4 = d) {
               if (d < d9 && d >= -d9) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d9;
               } else {
                  d += d9;
               }
            }

            for (; d3 != 0.0 && this.f_94306729.getCollidingBoundingBoxesCapped(this, this.m_41837471().m_64578311(0.0, -1.0, d3)).isEmpty(); d6 = d3) {
               if (d3 < d9 && d3 >= -d9) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d9;
               } else {
                  d3 += d9;
               }
            }

            for (;
               d != 0.0 && d3 != 0.0 && this.f_94306729.getCollidingBoundingBoxesCapped(this, this.m_41837471().m_64578311(d, -1.0, d3)).isEmpty();
               d6 = d3
            ) {
               if (d < d9 && d >= -d9) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d9;
               } else {
                  d += d9;
               }

               d4 = d;
               if (d3 < d9 && d3 >= -d9) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d9;
               } else {
                  d3 += d9;
               }
            }
         }

         if (((Object)this) instanceof C_57778754) {
            boolean flag4 = d7 != d || d8 != d3;
            SafeWalkListener.onSafeWalk(StateTypes.POST, flag4);
         }

         List list = this.f_94306729.getCollidingBoundingBoxesCapped(this, this.m_41837471().m_92810883(d, d2, d3));
         C_82690114 entityBoundingBox = this.m_41837471();
         C_82690114 box = null;
         double d10 = d2;

         for (C_82690114 box2 : (Iterable<C_82690114>)list) {
            d2 = box2.m_08070438(this.m_41837471(), d2);
            if (d2 != d10) {
               box = box2;
            }

            d10 = d2;
         }

         this.collidedYBoundingBox = box;
         this.m_19555511(this.m_41837471().m_64578311(0.0, d2, 0.0));
         boolean flag5 = this.f_47825615 || d5 != d2 && d5 < 0.0;

         for (C_82690114 box3 : (Iterable<C_82690114>)list) {
            d = box3.m_02398608(this.m_41837471(), d);
         }

         this.m_19555511(this.m_41837471().m_64578311(d, 0.0, 0.0));

         for (C_82690114 box4 : (Iterable<C_82690114>)list) {
            d3 = box4.m_03668526(this.m_41837471(), d3);
         }

         this.m_19555511(this.m_41837471().m_64578311(0.0, 0.0, d3));
         float stepHeight2 = this.f_02077150;
         if (((Object)this) instanceof C_57778754) {
            stepHeight2 = StepListener.onStep(this.f_02077150, StateTypes.PRE).getStepHeight();
         }

         if (stepHeight2 > 0.0F && flag5 && (d4 != d || d6 != d3)) {
            double d11 = d;
            double d12 = d2;
            double d13 = d3;
            C_82690114 entityBoundingBox2 = this.m_41837471();
            this.m_19555511(entityBoundingBox);
            d2 = stepHeight2;
            List list2 = this.f_94306729.getCollidingBoundingBoxesCapped(this, this.m_41837471().m_92810883(d4, d2, d6));
            C_82690114 entityBoundingBox3 = this.m_41837471();
            C_82690114 box5 = entityBoundingBox3.m_92810883(d4, 0.0, d6);
            double d14 = d2;

            for (C_82690114 box6 : (Iterable<C_82690114>)list2) {
               d14 = box6.m_08070438(box5, d14);
            }

            entityBoundingBox3 = entityBoundingBox3.m_64578311(0.0, d14, 0.0);
            double d15 = d4;

            for (C_82690114 box7 : (Iterable<C_82690114>)list2) {
               d15 = box7.m_02398608(entityBoundingBox3, d15);
            }

            entityBoundingBox3 = entityBoundingBox3.m_64578311(d15, 0.0, 0.0);
            double d16 = d6;

            for (C_82690114 box8 : (Iterable<C_82690114>)list2) {
               d16 = box8.m_03668526(entityBoundingBox3, d16);
            }

            entityBoundingBox3 = entityBoundingBox3.m_64578311(0.0, 0.0, d16);
            C_82690114 entityBoundingBox4 = this.m_41837471();
            double d17 = d2;

            for (C_82690114 box9 : (Iterable<C_82690114>)list2) {
               d17 = box9.m_08070438(entityBoundingBox4, d17);
            }

            entityBoundingBox4 = entityBoundingBox4.m_64578311(0.0, d17, 0.0);
            double d18 = d4;

            for (C_82690114 box10 : (Iterable<C_82690114>)list2) {
               d18 = box10.m_02398608(entityBoundingBox4, d18);
            }

            entityBoundingBox4 = entityBoundingBox4.m_64578311(d18, 0.0, 0.0);
            double d19 = d6;

            for (C_82690114 box11 : (Iterable<C_82690114>)list2) {
               d19 = box11.m_03668526(entityBoundingBox4, d19);
            }

            entityBoundingBox4 = entityBoundingBox4.m_64578311(0.0, 0.0, d19);
            if (d15 * d15 + d16 * d16 > d18 * d18 + d19 * d19) {
               d = d15;
               d3 = d16;
               d2 = -d14;
               this.m_19555511(entityBoundingBox3);
            } else {
               d = d18;
               d3 = d19;
               d2 = -d17;
               this.m_19555511(entityBoundingBox4);
            }

            for (C_82690114 box12 : (Iterable<C_82690114>)list2) {
               d2 = box12.m_08070438(this.m_41837471(), d2);
            }

            this.m_19555511(this.m_41837471().m_64578311(0.0, d2, 0.0));
            if (d11 * d11 + d13 * d13 >= d * d + d3 * d3) {
               d = d11;
               d2 = d12;
               d3 = d13;
               this.m_19555511(entityBoundingBox2);
            }

            if (((Object)this) instanceof C_57778754) {
               StepListener.postPostStep(StateTypes.POST);
            }
         }

         this.f_94306729.f_68173051.m_05582507();
         this.f_94306729.f_68173051.m_31706472("rest");
         this.m_98543178();
         this.f_76585361 = d4 != d || d6 != d3;
         this.f_09676126 = d5 != d2;
         this.f_47825615 = this.f_09676126 && d5 < 0.0;
         this.f_86800074 = this.f_76585361 || this.f_09676126;
         int n = C_45510667.m_80489169(this.f_78826675);
         int n2 = C_45510667.m_80489169(this.f_31030949 - 0.2F);
         int n3 = C_45510667.m_80489169(this.f_97691941);
         C_32594356 pos = new C_32594356(n, n2, n3);
         C_81592558 block = this.f_94306729.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = this.f_94306729.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         this.m_40493886(d2, this.f_47825615, block, pos);
         if (d4 != d) {
            this.f_24826402 = 0.0;
         }

         if (d6 != d3) {
            this.f_21201587 = 0.0;
         }

         if (d5 != d2) {
            block.m_01409158(this.f_94306729, this);
         }

         if (this.m_24660344() && !flag3 && this.f_03824457 == null) {
            double d22 = this.f_78826675 - posX2;
            double d23 = this.f_31030949 - posY2;
            double d24 = this.f_97691941 - posZ2;
            if (block != C_53524147.f_29789050) {
               d23 = 0.0;
            }

            if (block != null && this.f_47825615) {
               block.m_25225777(this.f_94306729, pos, this);
            }

            this.f_37851489 = (float)(this.f_37851489 + C_45510667.m_14578936(d22 * d22 + d24 * d24) * 0.6);
            this.f_15876555 = (float)(this.f_15876555 + C_45510667.m_14578936(d22 * d22 + d23 * d23 + d24 * d24) * 0.6);
            if (this.f_15876555 > this.f_29354730 && block.m_80029306() != C_89604096.f_74758574) {
               this.f_29354730 = (int)this.f_15876555 + 1;
               if (this.m_26067036()) {
                  float f = C_45510667.m_14578936(
                        this.f_24826402 * this.f_24826402 * 0.2F + this.f_35148123 * this.f_35148123 + this.f_21201587 * this.f_21201587 * 0.2F
                     )
                     * 0.35F;
                  if (f > 1.0F) {
                     f = 1.0F;
                  }

                  this.m_78335131(this.m_07022682(), f, 1.0F + (this.f_08409563.nextFloat() - this.f_08409563.nextFloat()) * 0.4F);
               }

               this.m_04616312(pos, block);
            }
         }

         try {
            this.m_33702178();
         } catch (Throwable e) {
            C_95807626 crashReport = C_95807626.m_88527793(e, "Checking entity block collision");
            this.m_93978925(crashReport.m_56707617("Entity being checked for collision"));
            throw new C_94377999(crashReport);
         }

         boolean isWet = this.m_48886985();
         if (this.f_94306729.m_17671767(this.m_41837471().m_06884845(0.001, 0.001, 0.001))) {
            this.m_29258630(1);
            if (!isWet) {
               this.f_56993461++;
               if (this.f_56993461 == 0) {
                  this.m_18799204(8);
               }
            }
         } else if (this.f_56993461 <= 0) {
            this.f_56993461 = -this.f_46415554;
         }

         if (isWet && this.f_56993461 > 0) {
            this.m_78335131("random.fizz", 0.7F, 1.6F + (this.f_08409563.nextFloat() - this.f_08409563.nextFloat()) * 0.4F);
            this.f_56993461 = -this.f_46415554;
         }

         this.f_94306729.f_68173051.m_05582507();
      }
   }

   @Inject(method = "m_15512507(DDD)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$move$7(double d, double d2, double d3, CallbackInfo ci) {
      this.augustus$patch$Entity$move(d, d2, d3);
      ci.cancel();
   }

   public boolean augustus$patch$Entity$shouldRender(double d) {
      double averageEdgeLength = this.m_41837471().m_96315807();
      if (Double.isNaN(averageEdgeLength)) {
         averageEdgeLength = 1.0;
      }

      averageEdgeLength = averageEdgeLength * 64.0 * this.f_46101576;
      return d < averageEdgeLength * averageEdgeLength || Augustus.getInstance().getModuleManager().itemESP.isToggled();
   }

   @Inject(method = "m_42189360(D)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$shouldRender$8(double d, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$Entity$shouldRender(d);
      cir.setReturnValue(result);
   }

   public boolean augustus$patch$Entity$isInWall() {
      if (!this.f_95719371 && !Augustus.getInstance().getModuleManager().freeCam.isToggled()) {
         C_55814880 pos = new C_55814880(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);

         for (int i = 0; i < 8; i++) {
            int n = C_45510667.m_80489169(this.f_31030949 + ((i >> 0) % 2 - 0.5F) * 0.1F + this.m_75246573());
            int n2 = C_45510667.m_80489169(this.f_78826675 + ((i >> 1) % 2 - 0.5F) * this.f_89295741 * 0.8F);
            int n3 = C_45510667.m_80489169(this.f_97691941 + ((i >> 2) % 2 - 0.5F) * this.f_89295741 * 0.8F);
            if (pos.m_32364273() != n2 || pos.m_62825721() != n || pos.m_23514936() != n3) {
               pos.m_53471696(n2, n, n3);
               if (this.f_94306729.m_77852500(pos).m_41958956().m_67905340()) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Inject(method = "m_64566061()Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$isInWall$9(CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$Entity$isInWall();
      cir.setReturnValue(result);
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_64041439;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_64041439 value, CallbackInfo ci) {
      this.positionHistory = new BoundedHistoryList(23);
      this.renderNameTag = true;
      this.lastDamageAttackTime = 0L;
      this.lastAttackTime = 0L;
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_64041439;)V", at = @At("RETURN"), require = 0)
   private void augustus$initFields$1(C_64041439 value, CallbackInfo ci) {
      this.entityEspBox = EntityEspBox.fromEntity(this);
   }
}
