package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.DynamicLights;
import net.augustus.events.listeners.SoundListener;
import net.augustus.utils.network.ServerEntityPositionTracker;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_70106630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wdl.WDLHooks;

@Mixin(C_34399650.class)
public abstract class ClientWorldAdded extends C_34399650 {
   protected ClientWorldAdded() {
      super((net.minecraft.unmapped.C_88014908)null, (net.minecraft.unmapped.C_06007608)null, (int)0, (net.minecraft.unmapped.C_57526564)null, (net.minecraft.unmapped.C_27154081)null);
   }

   @Shadow @Final private java.util.Set f_46652831;
   @Shadow @Final private java.util.Set f_67364092;
   @Shadow @Final private net.minecraft.client.Minecraft f_96722633;

   public int getCombinedLight(int n, int n2, int n3, int n4) {
      int combinedLight = super.getCombinedLight(n, n2, n3, n4);
      if (Config.isDynamicLights()) {
         combinedLight = DynamicLights.getCombinedLight(n, n2, n3, combinedLight);
      }

      return combinedLight;
   }

   public void augustus$patch$ClientWorld$playSound(double d, double d2, double d3, String str, float f, float f2, boolean flag) {
      SoundListener.onSound(d, d2, d3, str);
      double distanceSq = this.f_96722633.m_67314413().m_84092620(d, d2, d3);
      C_70106630 positionedSoundRecord = new C_70106630(new C_22168528(str), f, f2, (float)d, (float)d2, (float)d3);
      if (flag && distanceSq > 100.0) {
         double d4 = Math.sqrt(distanceSq) / 40.0;
         this.f_96722633.m_08508000().m_31920319(positionedSoundRecord, (int)(d4 * 20.0));
      } else {
         this.f_96722633.m_08508000().m_76360080(positionedSoundRecord);
      }
   }

   @Inject(method = "m_70598418(DDDLjava/lang/String;FFZ)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$playSound$0(double d, double d2, double d3, String str, float f, float f2, boolean flag, CallbackInfo ci) {
      this.augustus$patch$ClientWorld$playSound(d, d2, d3, str, f, f2, flag);
      ci.cancel();
   }

   public void augustus$patch$ClientWorld$forceEntity(int n, C_42232651 entity) {
      C_42232651 entityByID = this.m_99124674(n);
      if (entityByID != null) {
         this.m_28736857(entityByID);
      }

      this.f_67364092.add(entity);
      entity.m_16450697(n);
      if (!this.m_09670988(entity)) {
         this.f_46652831.add(entity);
      }

      super.f_17415855.m_84318402(n, entity);
      ServerEntityPositionTracker.TRACKED_ENTITIES.put(n, entity);
   }

   @Inject(method = "m_34714727(ILnet/minecraft/unmapped/C_42232651;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$forceEntity$1(int n, C_42232651 value, CallbackInfo ci) {
      this.augustus$patch$ClientWorld$forceEntity(n, value);
      ci.cancel();
   }

   public C_42232651 augustus$patch$ClientWorld$removeEntity(int n) {
      WDLHooks.onWorldRemoveEntityFromWorld(this, n);
      C_42232651 entity = (C_42232651)super.f_17415855.m_50115992(n);
      ServerEntityPositionTracker.TRACKED_ENTITIES.remove(n);
      if (entity != null) {
         this.f_67364092.remove(entity);
         this.m_28736857(entity);
      }

      return entity;
   }

   @Inject(method = "m_89704395(I)Lnet/minecraft/unmapped/C_42232651;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$removeEntity$2(int n, CallbackInfoReturnable cir) {
      C_42232651 value = this.augustus$patch$ClientWorld$removeEntity(n);
      cir.setReturnValue(value);
   }
}
