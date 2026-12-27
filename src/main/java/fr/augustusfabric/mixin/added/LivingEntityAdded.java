package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.Ctors;
import java.util.HashMap;
import java.util.Iterator;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventLiquidJump;
import net.augustus.events.EventLiquidPhysics;
import net.augustus.events.listeners.EntityHurtListener;
import net.augustus.events.listeners.LadderListener;
import net.augustus.events.listeners.LiquidJumpListener;
import net.augustus.events.listeners.LiquidPhysicsListener;
import net.augustus.events.listeners.PotionParticleListener;
import net.augustus.events.listeners.SwimListener;
import net.augustus.utils.BoundedHistoryList;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.YawPitchHelper;
import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_08321986;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_83334639;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_74425583.class)
public abstract class LivingEntityAdded extends C_74425583 {
   protected LivingEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   @Shadow private boolean f_02181795;
   @Shadow private net.minecraft.unmapped.C_33220211 f_25545269;
   @Shadow @Final private net.minecraft.unmapped.C_88708284[] f_28617902;
   @Shadow @Final private java.util.Map f_48626175;
   @Shadow private int f_72766308;

   public double predictedPosX;
   public double predictedPosY;
   public double realPosX;
   public double realPosY;
   public BoundedHistoryList extraSnapshotHistory;
   public double lastMotionX;
   public double lastMotionZ;
   public int prevHurtTime;
   public float prevRotationPitchHead;
   public float rotationPitchHead;
   public BoundedHistoryList tickSnapshotHistory;
   public int ticksSinceJump;
   public C_94584382 interpolatedServerPos;
   public BoundedHistoryList motionSnapshotHistory;
   public C_94584382 prevInterpolatedServerPos;
   public C_94584382 prevRawServerPos;
   public C_94584382 rawServerPos;
   public int realPosRotationIncrements;
   public double realPosZ;
   public C_82690114 serverBoundingBox;
   public int age;
   public int clientHurtTime;
   public AnimationUtil colorAnimation;
   public int hurtAnimationCount;
   public int hurtStatusCount;
   public int lastHurtStatusTick;
   public double lastMotionY;
   public HashMap<Object, C_94584382> packetPositionMap;
   public double predictedPosZ;
   public int realServerPosX;
   public int realServerPosY;
   public int realServerPosZ;
   public BoundedHistoryList<C_94584382> targetPosHistory;
   public int totalHurtEvents;
   public double trackedPosX;
   public double trackedPosY;
   public double trackedPosZ;
   public int unclampedHurtTime;

   public boolean canEntityBeSeen(double d, double d2, double d3) {
      return super.f_94306729.rayTraceBlocks(super.f_78826675, super.f_31030949 + this.m_75246573(), super.f_97691941, d, d2, d3) == null;
   }

   public float getCurrentHealth() {
      return super.f_88296653.m_40840740(6);
   }

   public int getJumpTicks() {
      return this.f_72766308;
   }

   public void setJumpTicks(int n) {
      this.f_72766308 = n;
   }

   public void setInitialServerPosition(int n, int n2, int n3) {
      this.realPosX = this.predictedPosX = this.trackedPosX = n / 32.0;
      this.realPosY = this.predictedPosY = this.trackedPosY = n2 / 32.0;
      this.realPosZ = this.predictedPosZ = this.trackedPosZ = n3 / 32.0;
      this.realServerPosX = n;
      this.realServerPosY = n2;
      this.realServerPosZ = n3;
      this.interpolatedServerPos = new C_94584382(this.realPosX, this.realPosY, this.realPosZ);
      this.prevInterpolatedServerPos = Ctors.new_Vec3d(this.interpolatedServerPos);
      this.rawServerPos = Ctors.new_Vec3d(this.prevInterpolatedServerPos);
      this.prevRawServerPos = Ctors.new_Vec3d(this.prevRawServerPos);
   }

   public C_94584382 getPredictedPosition() {
      if (this.realPosRotationIncrements > 0) {
         double d = super.f_78826675 + (this.f_50328601 - super.f_78826675) / this.f_30673679;
         double d2 = super.f_31030949 + (this.f_76898687 - super.f_31030949) / this.f_30673679;
         double d3 = super.f_97691941 + (this.f_20716028 - super.f_97691941) / this.f_30673679;
         return new C_94584382(d, d2, d3);
      } else {
         return new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
      }
   }

   public void handleJumpLava(EventLiquidJump event) {
      super.f_35148123 += 0.04F;
   }

   public void handleJumpWater(EventLiquidJump event) {
      super.f_35148123 += 0.04F;
   }

   public int augustus$patch$LivingEntity$getArmSwingDuration() {
      int n = this.m_27258118(C_26934808.f_17080843)
         ? 6 - (1 + this.m_71815087(C_26934808.f_17080843).m_93377630())
         : (this.m_27258118(C_26934808.f_69062312) ? 6 + (1 + this.m_71815087(C_26934808.f_69062312).m_93377630()) * 2 : 6);
      if (ClientManagers.moduleManager.blockAnimation.isToggled() && ((Object)this) instanceof C_57778754) {
         n = (int)(n / ClientManagers.moduleManager.blockAnimation.speed.getValue());
      }

      return n;
   }

   @Inject(method = "m_81297517()I", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getArmSwingDuration$0(CallbackInfoReturnable cir) {
      Integer integer = this.augustus$patch$LivingEntity$getArmSwingDuration();
      cir.setReturnValue(integer);
   }

   public void augustus$patch$LivingEntity$mobTick() {
      if (this.f_72766308 > 0) {
         this.f_72766308--;
      }

      this.prevInterpolatedServerPos = new C_94584382(
         this.interpolatedServerPos.f_96140729, this.interpolatedServerPos.f_95060918, this.interpolatedServerPos.f_88390642
      );
      this.prevRawServerPos = new C_94584382(this.rawServerPos.f_96140729, this.rawServerPos.f_95060918, this.rawServerPos.f_88390642);
      if (this.realPosRotationIncrements > 0) {
         double d = this.interpolatedServerPos.f_96140729 + (this.realPosX - this.interpolatedServerPos.f_96140729) / this.realPosRotationIncrements;
         double d2 = this.interpolatedServerPos.f_95060918 + (this.realPosY - this.interpolatedServerPos.f_95060918) / this.realPosRotationIncrements;
         double d3 = this.interpolatedServerPos.f_88390642 + (this.realPosZ - this.interpolatedServerPos.f_88390642) / this.realPosRotationIncrements;
         this.realPosRotationIncrements--;
         this.interpolatedServerPos = new C_94584382(d, d2, d3);
         float f = super.f_89295741 / 2.0F;
         float height2 = super.f_80245663;
         this.serverBoundingBox = new C_82690114(d - f, d2, d3 - f, d + f, d2 + height2, d3 + f);
         if (((Object)this) == Minecraft.m_20213497().f_28396371) {
            float rotationPitch2 = super.f_03549461;
            float rotationYaw2 = super.f_80130373;
            ClientManagers.moduleManager.killAura.rotationUtil.bezierRotationEngine.syncCurrentRotation(rotationYaw2, rotationPitch2, false);
         }
      }

      this.rawServerPos = new C_94584382(this.realPosX, this.realPosY, this.realPosZ);
      if (this.f_30673679 > 0) {
         double d4 = super.f_78826675 + (this.f_50328601 - super.f_78826675) / this.f_30673679;
         double d5 = super.f_31030949 + (this.f_76898687 - super.f_31030949) / this.f_30673679;
         double d6 = super.f_97691941 + (this.f_20716028 - super.f_97691941) / this.f_30673679;
         double d7 = C_45510667.m_26112402(this.f_78195516 - super.f_80130373);
         super.f_80130373 = (float)(super.f_80130373 + d7 / this.f_30673679);
         super.f_03549461 = (float)(super.f_03549461 + (this.f_88095020 - super.f_03549461) / this.f_30673679);
         this.f_30673679--;
         this.m_70517412(d4, d5, d6);
         this.m_35311407(super.f_80130373, super.f_03549461);
         if (((Object)this) instanceof C_57778754) {
            Augustus.getInstance().getRotationController().forceRotation(new Rotation(super.f_80130373, super.f_03549461));
         }
      } else if (!this.m_08790626()) {
         super.f_24826402 *= 0.98;
         super.f_35148123 *= 0.98;
         super.f_21201587 *= 0.98;
      }

      if (super.f_41909716 > 5 && Minecraft.m_20213497().m_33616981()) {
         this.motionSnapshotHistory.add(new EntityMotionSnapshot(this));
      }

      double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
      if (Math.abs(super.f_24826402) < motionZeroThreshold) {
         super.f_24826402 = 0.0;
      }

      if (Math.abs(super.f_35148123) < motionZeroThreshold) {
         super.f_35148123 = 0.0;
      }

      if (Math.abs(super.f_21201587) < motionZeroThreshold) {
         super.f_21201587 = 0.0;
      }

      super.f_94306729.f_68173051.m_31706472("ai");
      if (this.m_10356437()) {
         this.f_69621501 = false;
         this.f_33223369 = 0.0F;
         this.f_21699669 = 0.0F;
         this.f_09571014 = 0.0F;
      } else if (this.m_08790626()) {
         super.f_94306729.f_68173051.m_31706472("newAi");
         this.m_86516838();
         super.f_94306729.f_68173051.m_05582507();
      }

      super.f_94306729.f_68173051.m_05582507();
      super.f_94306729.f_68173051.m_31706472("jump");
      EventLiquidJump event = LiquidJumpListener.onLiquidJump(((Object)this) instanceof C_57778754, false, false, 0.04F);
      if (this.f_69621501) {
         if (this.m_26067036() && !event.isIgnoreWater()) {
            this.handleJumpWater(event);
         } else if (this.m_16897760() && !event.isIgnoreLava()) {
            this.handleJumpLava(event);
         } else if (super.f_47825615 && this.f_72766308 == 0) {
            this.m_47773948();
            this.f_72766308 = 10;
         }
      } else {
         this.f_72766308 = 0;
      }

      super.f_94306729.f_68173051.m_05582507();
      super.f_94306729.f_68173051.m_31706472("travel");
      this.f_33223369 *= 0.98F;
      this.f_21699669 *= 0.98F;
      this.f_09571014 *= 0.9F;
      this.m_52468627(this.f_33223369, this.f_21699669);
      this.lastMotionX = super.f_24826402;
      this.lastMotionY = super.f_35148123;
      this.lastMotionZ = super.f_21201587;
      super.f_94306729.f_68173051.m_05582507();
      super.f_94306729.f_68173051.m_31706472("push");
      if (!super.f_94306729.f_50876584) {
         this.m_57387292();
      }

      super.f_94306729.f_68173051.m_05582507();
   }

   @Inject(method = "m_11642923()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mobTick$1(CallbackInfo ci) {
      this.augustus$patch$LivingEntity$mobTick();
      ci.cancel();
   }

   public void augustus$patch$LivingEntity$animateDamage() {
      this.f_51635995 = this.f_08273840 = 10;
      this.clientHurtTime = this.f_08273840 = 10;
      this.unclampedHurtTime = this.f_08273840 = 10;
      this.f_13392142 = 0.0F;
      EntityHurtListener.postEntityHurt(this);
   }

   @Inject(method = "m_72822103()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$animateDamage$2(CallbackInfo ci) {
      this.augustus$patch$LivingEntity$animateDamage();
      ci.cancel();
   }

   public void augustus$patch$LivingEntity$tickStatusEffects() {
      Iterator it = this.f_48626175.keySet().iterator();

      while (it.hasNext()) {
         Integer num = (Integer)it.next();
         C_30281404 potionEffect = (C_30281404)this.f_48626175.get(num);
         if (!potionEffect.m_40604870(this)) {
            if (!super.f_94306729.f_50876584) {
               it.remove();
               this.m_00344646(potionEffect);
            }
         } else if (potionEffect.m_58936292() % 600 == 0) {
            this.m_45944797(potionEffect, false);
         }
      }

      if (this.f_02181795) {
         if (!super.f_94306729.f_50876584) {
            this.m_09384116();
         }

         this.f_02181795 = false;
      }

      if (!PotionParticleListener.postPotionParticle(this).isCancelled()) {
         int watchableObjectInt = super.f_88296653.m_09089969(7);
         boolean flag = super.f_88296653.m_26990188(8) > 0;
         if (watchableObjectInt > 0) {
            boolean flag2 = false;
            if (!this.m_69151229()) {
               flag2 = super.f_08409563.nextBoolean();
            } else {
               flag2 = super.f_08409563.nextInt(15) == 0;
            }

            if (flag) {
               flag2 &= super.f_08409563.nextInt(5) == 0;
            }

            if (flag2 && watchableObjectInt > 0) {
               double d = (watchableObjectInt >> 16 & 0xFF) / 255.0;
               double d2 = (watchableObjectInt >> 8 & 0xFF) / 255.0;
               double d3 = (watchableObjectInt >> 0 & 0xFF) / 255.0;
               super.f_94306729
                  .m_35448615(
                     flag ? C_53395757.f_88678479 : C_53395757.f_11036874,
                     super.f_78826675 + (super.f_08409563.nextDouble() - 0.5) * super.f_89295741,
                     super.f_31030949 + super.f_08409563.nextDouble() * super.f_80245663,
                     super.f_97691941 + (super.f_08409563.nextDouble() - 0.5) * super.f_89295741,
                     d,
                     d2,
                     d3,
                     new int[0]
                  );
            }
         }
      }
   }

   @Inject(method = "m_93633888()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tickStatusEffects$3(CallbackInfo ci) {
      this.augustus$patch$LivingEntity$tickStatusEffects();
      ci.cancel();
   }

   public void augustus$patch$LivingEntity$tick() {
      super.m_24884718();
      if (!super.f_94306729.f_50876584) {
         int arrowCountInEntity = this.m_43812093();
         if (arrowCountInEntity > 0) {
            if (this.f_70694233 <= 0) {
               this.f_70694233 = 20 * (30 - arrowCountInEntity);
            }

            this.f_70694233--;
            if (this.f_70694233 <= 0) {
               this.m_25482445(arrowCountInEntity - 1);
            }
         }

         for (int i = 0; i < 5; i++) {
            C_88708284 stack = this.f_28617902[i];
            C_88708284 equipmentInSlot = this.m_92665564(i);
            if (!C_88708284.m_43197284(equipmentInSlot, stack)) {
               ((C_70668269)super.f_94306729).m_55398598().m_67399431(this, new C_21829382(this.m_27036738(), i, equipmentInSlot));
               if (stack != null) {
                  this.f_25545269.m_52860291(stack.m_24733087());
               }

               if (equipmentInSlot != null) {
                  this.f_25545269.m_43808086(equipmentInSlot.m_24733087());
               }

               this.f_28617902[i] = equipmentInSlot == null ? null : equipmentInSlot.m_73216943();
            }
         }

         if (super.f_41909716 % 20 == 0) {
            this.m_24337135().m_03109847();
         }
      }

      this.m_11642923();
      double d = super.f_78826675 - super.f_59999765;
      double d2 = super.f_97691941 - super.f_88346412;
      float f = (float)(d * d + d2 * d2);
      float renderYawOffset2 = this.f_21972499;
      float f2 = 0.0F;
      this.f_00878427 = this.f_63867904;
      float f3 = 0.0F;
      if (f > 0.0025000002F) {
         f3 = 1.0F;
         f2 = (float)Math.sqrt(f) * 3.0F;
         renderYawOffset2 = (float)C_45510667.m_25598974(d2, d) * 180.0F / (float) Math.PI - 90.0F;
      }

      if (this.f_19026405 > 0.0F) {
         renderYawOffset2 = super.f_80130373;
      }

      if (!super.f_47825615) {
         f3 = 0.0F;
      }

      this.f_63867904 = this.f_63867904 + (f3 - this.f_63867904) * 0.3F;
      super.f_94306729.f_68173051.m_31706472("headTurn");
      f2 = this.m_98066391(renderYawOffset2, f2);
      super.f_94306729.f_68173051.m_05582507();
      super.f_94306729.f_68173051.m_31706472("rangeChecks");

      while (super.f_80130373 - super.f_74900774 < -180.0F) {
         super.f_74900774 -= 360.0F;
      }

      while (super.f_80130373 - super.f_74900774 >= 180.0F) {
         super.f_74900774 += 360.0F;
      }

      while (this.f_21972499 - this.f_14416847 < -180.0F) {
         this.f_14416847 -= 360.0F;
      }

      while (this.f_21972499 - this.f_14416847 >= 180.0F) {
         this.f_14416847 += 360.0F;
      }

      while (super.f_03549461 - super.f_45219594 < -180.0F) {
         super.f_45219594 -= 360.0F;
      }

      while (super.f_03549461 - super.f_45219594 >= 180.0F) {
         super.f_45219594 += 360.0F;
      }

      while (this.f_50412996 - this.f_28781883 < -180.0F) {
         this.f_28781883 -= 360.0F;
      }

      while (this.f_50412996 - this.f_28781883 >= 180.0F) {
         this.f_28781883 += 360.0F;
      }

      if (((Object)this) instanceof C_57778754) {
         YawPitchHelper yawPitchHelper = Augustus.getInstance().getYawPitchHelper();
         float realLastYaw = yawPitchHelper.realLastYaw;
         yawPitchHelper.realLastYaw = yawPitchHelper.wrapRelativeYaw(yawPitchHelper.realYaw, realLastYaw);
         float realLastPitch = yawPitchHelper.realLastPitch;
         yawPitchHelper.realLastPitch = yawPitchHelper.wrapRelativeYaw(yawPitchHelper.realPitch, realLastPitch);
      }

      this.lastMotionX = super.f_24826402;
      this.lastMotionY = super.f_35148123;
      this.lastMotionZ = super.f_21201587;
      super.f_94306729.f_68173051.m_05582507();
      this.f_48153616 += f2;
   }

   @Inject(method = "m_24884718()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$4(CallbackInfo ci) {
      this.augustus$patch$LivingEntity$tick();
      ci.cancel();
   }

   public boolean augustus$patch$LivingEntity$takeDamage(C_83334639 damageSource, float f) {
      if (this.m_74739400(damageSource)) {
         return false;
      } else if (super.f_94306729.f_50876584) {
         return false;
      } else {
         this.age = 0;
         if (this.getCurrentHealth() <= 0.0F) {
            return false;
         } else if (damageSource.m_46866312() && this.m_27258118(C_26934808.f_74852733)) {
            return false;
         } else {
            if ((damageSource == C_83334639.f_19037000 || damageSource == C_83334639.f_09949435) && this.m_92665564(4) != null) {
               this.m_92665564(4).m_90945036((int)(f * 4.0F + super.f_08409563.nextFloat() * f * 2.0F), this);
               f *= 0.75F;
            }

            this.f_18020014 = 1.5F;
            boolean flag = true;
            if (super.f_02385719 > this.f_64952793 / 2.0F) {
               if (f <= this.f_81229305) {
                  return false;
               }

               this.m_38176589(damageSource, f - this.f_81229305);
               this.f_81229305 = f;
               flag = false;
            } else {
               this.f_81229305 = f;
               super.f_02385719 = this.f_64952793;
               this.m_38176589(damageSource, f);
               this.f_51635995 = this.f_08273840 = 10;
               this.clientHurtTime = this.f_08273840 = 10;
               this.unclampedHurtTime = this.f_08273840 = 10;
               EntityHurtListener.postEntityHurt(this);
            }

            this.f_13392142 = 0.0F;
            C_42232651 entity = damageSource.m_24947399();
            if (entity != null) {
               if (entity instanceof C_74425583) {
                  this.m_00266645((C_74425583)entity);
               }

               if (entity instanceof C_40996800) {
                  this.f_07705361 = 100;
                  this.f_84243672 = (C_40996800)entity;
               } else if (entity instanceof C_08321986 && ((C_08321986)entity).m_58078044()) {
                  this.f_07705361 = 100;
                  this.f_84243672 = null;
               }
            }

            if (flag) {
               super.f_94306729.m_38340391(this, (byte)2);
               if (damageSource != C_83334639.f_77870955) {
                  this.m_04453811();
               }

               if (entity != null) {
                  double d = entity.f_78826675 - super.f_78826675;

                  double d2;
                  for (d2 = entity.f_97691941 - super.f_97691941; d * d + d2 * d2 < 1.0E-4; d2 = (Math.random() - Math.random()) * 0.01) {
                     d = (Math.random() - Math.random()) * 0.01;
                  }

                  this.f_13392142 = (float)(C_45510667.m_25598974(d2, d) * 180.0 / Math.PI - super.f_80130373);
                  this.m_16413573(entity, f, d, d2);
               } else {
                  this.f_13392142 = (int)(Math.random() * 2.0) * 180;
               }
            }

            if (this.getCurrentHealth() <= 0.0F) {
               String deathSound = this.m_64027168();
               if (flag && deathSound != null) {
                  this.m_78335131(deathSound, this.m_71980539(), this.m_36970763());
               }

               this.m_21437816(damageSource);
            } else {
               String hurtSound = this.m_52063198();
               if (flag && hurtSound != null) {
                  this.m_78335131(hurtSound, this.m_71980539(), this.m_36970763());
               }
            }

            return true;
         }
      }
   }

   @Inject(method = "m_40469716(Lnet/minecraft/unmapped/C_83334639;F)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$takeDamage$5(C_83334639 value, float f, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$LivingEntity$takeDamage(value, f);
      cir.setReturnValue(result);
   }

   public void augustus$patch$LivingEntity$doEvent(byte b) {
      if (b == 2) {
         this.f_18020014 = 1.5F;
         super.f_02385719 = this.f_64952793;
         this.f_51635995 = this.f_08273840 = 10;
         this.clientHurtTime = this.f_08273840 = 10;
         this.unclampedHurtTime = this.f_08273840 = 10;
         EntityHurtListener.postEntityHurt(this);
         this.f_13392142 = 0.0F;
         if (this.m_52063198() != null) {
            this.m_78335131(this.m_52063198(), this.m_71980539(), (super.f_08409563.nextFloat() - super.f_08409563.nextFloat()) * 0.2F + 1.0F);
         }

         this.m_40469716(C_83334639.f_38698910, 0.0F);
      } else if (b == 3) {
         if (this.m_64027168() != null) {
            this.m_78335131(this.m_64027168(), this.m_71980539(), (super.f_08409563.nextFloat() - super.f_08409563.nextFloat()) * 0.2F + 1.0F);
         }

         this.m_40441167(0.0F);
         this.m_21437816(C_83334639.f_38698910);
      } else {
         super.m_48967522(b);
      }
   }

   @Inject(method = "m_48967522(B)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$doEvent$6(byte b, CallbackInfo ci) {
      this.augustus$patch$LivingEntity$doEvent(b);
      ci.cancel();
   }

   public void augustus$patch$LivingEntity$moveRelative(float f, float f2) {
      if (this.m_08790626()) {
         this.ticksSinceJump++;
         EventLiquidPhysics event = LiquidPhysicsListener.onLiquidPhysics(((Object)this) instanceof C_57778754, 0.8F, 0.8F, 0.02, false, 0.5, 0.5, 0.02, false, 0.08);
         if (!this.m_26067036() || event.isIgnoreWater() || ((Object)this) instanceof C_40996800 && ((C_40996800)((Object)this)).f_77844715.f_86452611) {
            if (!this.m_16897760() || event.isIgnoreLava() || ((Object)this) instanceof C_40996800 && ((C_40996800)((Object)this)).f_77844715.f_86452611) {
               float f3 = 0.91F;
               if (super.f_47825615) {
                  f3 = super.f_94306729
                        .m_77852500(
                           new C_32594356(
                              C_45510667.m_80489169(super.f_78826675),
                              C_45510667.m_80489169(this.m_41837471().f_80314167) - 1,
                              C_45510667.m_80489169(super.f_97691941)
                           )
                        )
                        .m_41958956()
                        .f_87235200
                     * 0.91F;
               }

               float f4 = 0.16277136F / (f3 * f3 * f3);
               float f5;
               if (super.f_47825615) {
                  f5 = this.m_77759738() * f4;
               } else {
                  f5 = this.f_12506421;
               }

               this.m_66390769(f, f2, f5);
               f3 = 0.91F;
               if (super.f_47825615) {
                  f3 = super.f_94306729
                        .m_77852500(
                           new C_32594356(
                              C_45510667.m_80489169(super.f_78826675),
                              C_45510667.m_80489169(this.m_41837471().f_80314167) - 1,
                              C_45510667.m_80489169(super.f_97691941)
                           )
                        )
                        .m_41958956()
                        .f_87235200
                     * 0.91F;
               }

               if (this.m_05676876()) {
                  float f6 = 0.15F;
                  super.f_24826402 = C_45510667.m_07556073(super.f_24826402, -f6, f6);
                  super.f_21201587 = C_45510667.m_07556073(super.f_21201587, -f6, f6);
                  super.f_80036488 = 0.0F;
                  if (super.f_35148123 < -0.15) {
                     super.f_35148123 = -0.15;
                  }

                  if (this.m_40164672() && ((Object)this) instanceof C_40996800 && super.f_35148123 < 0.0) {
                     super.f_35148123 = 0.0;
                  }
               }

               this.m_15512507(super.f_24826402, super.f_35148123, super.f_21201587);
               if (super.f_76585361 && this.m_05676876()) {
                  if (((Object)this) instanceof C_57778754) {
                     super.f_35148123 = LadderListener.postLadder(0.2).getMotionY();
                  } else {
                     super.f_35148123 = 0.2;
                  }
               }

               if (super.f_94306729.f_50876584
                  && (
                     !super.f_94306729.m_09893682(new C_32594356((int)super.f_78826675, 0, (int)super.f_97691941))
                        || !super.f_94306729.m_41814513(new C_32594356((int)super.f_78826675, 0, (int)super.f_97691941)).m_78175674()
                  )) {
                  if (super.f_31030949 > 0.0) {
                     super.f_35148123 = -0.1;
                  } else {
                     super.f_35148123 = 0.0;
                  }
               } else {
                  super.f_35148123 = super.f_35148123 - event.getAirGravity();
               }

               super.f_35148123 *= 0.98F;
               super.f_24826402 *= f3;
               super.f_21201587 *= f3;
            } else {
               double posY2 = super.f_31030949;
               this.m_66390769(f, f2, 0.02F);
               this.m_15512507(super.f_24826402, super.f_35148123, super.f_21201587);
               super.f_24826402 = super.f_24826402 * event.getLavaHorizontalFriction();
               super.f_35148123 = super.f_35148123 * event.getLavaVerticalFriction();
               super.f_21201587 = super.f_21201587 * event.getLavaHorizontalFriction();
               super.f_35148123 = super.f_35148123 - event.getLavaGravity();
               if (super.f_76585361 && this.m_96655813(super.f_24826402, super.f_35148123 + 0.6F - super.f_31030949 + posY2, super.f_21201587)) {
                  super.f_35148123 = 0.3F;
               }
            }
         } else if (((Object)this) instanceof C_57778754) {
            if (!SwimListener.onSwim(f2, f).isCancelled()) {
               double posY3 = super.f_31030949;
               float f7 = event.getWaterHorizontalFriction();
               float f8 = 0.02F;
               float depthStriderModifier = C_47465897.m_04992863(this);
               if (depthStriderModifier > 3.0F) {
                  depthStriderModifier = 3.0F;
               }

               if (!super.f_47825615) {
                  depthStriderModifier *= 0.5F;
               }

               if (depthStriderModifier > 0.0F) {
                  f7 += (0.54600006F - f7) * depthStriderModifier / 3.0F;
                  f8 += (this.m_77759738() - f8) * depthStriderModifier / 3.0F;
               }

               this.m_66390769(f, f2, f8);
               this.m_15512507(super.f_24826402, super.f_35148123, super.f_21201587);
               super.f_24826402 *= f7;
               super.f_35148123 = super.f_35148123 * event.getWaterVerticalFriction();
               super.f_21201587 *= f7;
               super.f_35148123 = super.f_35148123 - event.getWaterGravity();
               if (super.f_76585361 && this.m_96655813(super.f_24826402, super.f_35148123 + 0.6F - super.f_31030949 + posY3, super.f_21201587)) {
                  super.f_35148123 = 0.3F;
               }
            }
         } else {
            double posY4 = super.f_31030949;
            float f9 = 0.8F;
            float f10 = 0.02F;
            float depthStriderModifier2 = C_47465897.m_04992863(this);
            if (depthStriderModifier2 > 3.0F) {
               depthStriderModifier2 = 3.0F;
            }

            if (!super.f_47825615) {
               depthStriderModifier2 *= 0.5F;
            }

            if (depthStriderModifier2 > 0.0F) {
               f9 += (0.54600006F - f9) * depthStriderModifier2 / 3.0F;
               f10 += (this.m_77759738() - f10) * depthStriderModifier2 / 3.0F;
            }

            this.m_66390769(f, f2, f10);
            this.m_15512507(super.f_24826402, super.f_35148123, super.f_21201587);
            super.f_24826402 *= f9;
            super.f_35148123 *= 0.8F;
            super.f_21201587 *= f9;
            super.f_35148123 -= 0.02;
            if (super.f_76585361 && this.m_96655813(super.f_24826402, super.f_35148123 + 0.6F - super.f_31030949 + posY4, super.f_21201587)) {
               super.f_35148123 = 0.3F;
            }
         }
      }

      this.f_47083104 = this.f_18020014;
      double d = super.f_78826675 - super.f_59999765;
      double d2 = super.f_97691941 - super.f_88346412;
      float f11 = C_45510667.m_14578936(d * d + d2 * d2) * 4.0F;
      if (f11 > 1.0F) {
         f11 = 1.0F;
      }

      this.f_18020014 = this.f_18020014 + (f11 - this.f_18020014) * 0.4F;
      this.f_00715684 = this.f_00715684 + this.f_18020014;
   }

   @Inject(method = "m_52468627(FF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$moveRelative$7(float f, float f2, CallbackInfo ci) {
      this.augustus$patch$LivingEntity$moveRelative(f, f2);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_64041439;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_64041439 value, CallbackInfo ci) {
      this.targetPosHistory = new BoundedHistoryList(23);
      this.motionSnapshotHistory = new BoundedHistoryList(23);
      this.tickSnapshotHistory = new BoundedHistoryList(23);
      this.extraSnapshotHistory = new BoundedHistoryList(23);
      this.packetPositionMap = new HashMap();
      this.clientHurtTime = 0;
      this.unclampedHurtTime = 0;
      this.realPosX = 0.0;
      this.realPosY = 0.0;
      this.realPosZ = 0.0;
      this.predictedPosX = 0.0;
      this.predictedPosY = 0.0;
      this.predictedPosZ = 0.0;
      this.trackedPosX = 0.0;
      this.trackedPosY = 0.0;
      this.trackedPosZ = 0.0;
      this.hurtAnimationCount = 0;
      this.hurtStatusCount = 0;
      this.lastHurtStatusTick = 0;
      this.totalHurtEvents = 0;
      this.colorAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
      this.realServerPosX = 0;
      this.realServerPosY = 0;
      this.realServerPosZ = 0;
      this.lastMotionX = 0.0;
      this.lastMotionY = 0.0;
      this.lastMotionZ = 0.0;
      this.serverBoundingBox = null;
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_64041439;)V", at = @At("RETURN"), require = 0)
   private void augustus$initFields$1(C_64041439 value, CallbackInfo ci) {
      this.interpolatedServerPos = new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
      this.prevInterpolatedServerPos = new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
      this.rawServerPos = new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
      this.prevRawServerPos = new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
   }
}
