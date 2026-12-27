package fr.augustusfabric.mixin.added;

import net.augustus.utils.interfaces.MC;
import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_54810664.class)
public abstract class RemoteClientPlayerEntityAdded extends C_54810664 implements MC {
   protected RemoteClientPlayerEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (com.mojang.authlib.GameProfile)null);
   }

   @Shadow private double f_64630394;
   @Shadow private double f_97942722;
   @Shadow private net.minecraft.unmapped.C_94584382 interpolatedServerPos;
   @Shadow private net.augustus.utils.BoundedHistoryList motionSnapshotHistory;
   @Shadow private net.minecraft.unmapped.C_94584382 prevInterpolatedServerPos;
   @Shadow private net.minecraft.unmapped.C_94584382 prevRawServerPos;
   @Shadow private net.minecraft.unmapped.C_94584382 rawServerPos;
   @Shadow private int realPosRotationIncrements;
   @Shadow private double realPosX;
   @Shadow private double realPosY;
   @Shadow private double realPosZ;
   @Shadow private net.minecraft.unmapped.C_82690114 serverBoundingBox;
   @Shadow public abstract float getCurrentHealth();

   public C_94584382 getPredictedPosition() {
      if (this.f_00652100 > 0) {
         double d = super.f_78826675 + (this.f_13718234 - super.f_78826675) / this.f_00652100;
         double d2 = super.f_31030949 + (this.f_98729689 - super.f_31030949) / this.f_00652100;
         double d3 = super.f_97691941 + (this.f_25686687 - super.f_97691941) / this.f_00652100;
         return new C_94584382(d, d2, d3);
      } else {
         return new C_94584382(super.f_78826675, super.f_31030949, super.f_97691941);
      }
   }

   public void augustus$patch$RemoteClientPlayerEntity$mobTick() {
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
      }

      this.rawServerPos = new C_94584382(this.realPosX, this.realPosY, this.realPosZ);
      if (this.f_00652100 > 0) {
         double d4 = super.f_78826675 + (this.f_13718234 - super.f_78826675) / this.f_00652100;
         double d5 = super.f_31030949 + (this.f_98729689 - super.f_31030949) / this.f_00652100;
         double d6 = super.f_97691941 + (this.f_25686687 - super.f_97691941) / this.f_00652100;
         double d7 = this.f_97942722 - super.f_80130373;

         while (d7 < -180.0) {
            d7 += 360.0;
         }

         while (d7 >= 180.0) {
            d7 -= 360.0;
         }

         super.f_80130373 = (float)(super.f_80130373 + d7 / this.f_00652100);
         super.f_03549461 = (float)(super.f_03549461 + (this.f_64630394 - super.f_03549461) / this.f_00652100);
         this.f_00652100--;
         this.m_70517412(d4, d5, d6);
         this.m_35311407(super.f_80130373, super.f_03549461);
      }

      if (super.f_41909716 > 5 && Minecraft.m_20213497().m_33616981()) {
         this.motionSnapshotHistory.add(new EntityMotionSnapshot(this));
      }

      super.f_50213638 = super.f_03780072;
      this.m_12218209();
      float f2 = C_45510667.m_14578936(super.f_24826402 * super.f_24826402 + super.f_21201587 * super.f_21201587);
      float f3 = (float)Math.atan(-super.f_35148123 * 0.2F) * 15.0F;
      if (f2 > 0.1F) {
         f2 = 0.1F;
      }

      if (!super.f_47825615 || this.getCurrentHealth() <= 0.0F) {
         f2 = 0.0F;
      }

      if (super.f_47825615 || this.getCurrentHealth() <= 0.0F) {
         f3 = 0.0F;
      }

      super.f_03780072 = super.f_03780072 + (f2 - super.f_03780072) * 0.4F;
      super.f_66910494 = super.f_66910494 + (f3 - super.f_66910494) * 0.8F;
   }

   @Inject(method = "m_11642923()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mobTick$0(CallbackInfo ci) {
      this.augustus$patch$RemoteClientPlayerEntity$mobTick();
      ci.cancel();
   }

   public void augustus$patch$RemoteClientPlayerEntity$sendMessage(C_95231345 component) {
      Minecraft.m_20213497().ingameGUI.m_20387035().m_01836522(component);
   }

   @Inject(method = "m_28323918(Lnet/minecraft/unmapped/C_95231345;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$sendMessage$1(C_95231345 value, CallbackInfo ci) {
      this.augustus$patch$RemoteClientPlayerEntity$sendMessage(value);
      ci.cancel();
   }
}
