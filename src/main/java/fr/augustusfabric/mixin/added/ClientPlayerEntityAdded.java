package fr.augustusfabric.mixin.added;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import net.augustus.Augustus;
import net.augustus.events.SprintEventType;
import net.augustus.events.listeners.SprintListener;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82850287;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_23527099.class)
public abstract class ClientPlayerEntityAdded extends C_23527099 {
   protected ClientPlayerEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (com.mojang.authlib.GameProfile)null);
   }

   public Map cosmetics;

   public Map<Integer, Object> getCosmetics() {
      return this.cosmetics;
   }

   public boolean hasCosmetics() {
      return this.cosmetics != null && !this.cosmetics.isEmpty();
   }

   public boolean augustus$patch$ClientPlayerEntity$isSpectator() {
      if (Augustus.getInstance().getModuleManager().fakeGamemode.isToggled()) {
         return Minecraft.m_20213497().f_17639899.m_01999747() == C_36868821.f_72834269;
      } else {
         C_97147141 playerInfo2 = Minecraft.m_20213497().m_55181026().m_00890679(this.m_37763343().getId());
         return playerInfo2 != null && playerInfo2.m_10134581() == C_36868821.f_72834269;
      }
   }

   @Inject(method = "m_13836848()Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$isSpectator$0(CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$ClientPlayerEntity$isSpectator();
      cir.setReturnValue(result);
   }

   public float augustus$patch$ClientPlayerEntity$getFovModifier() {
      float f = 1.0F;
      if (super.f_77844715.f_86452611) {
         f *= 1.1F;
      }

      double attributeValue = this.m_62786131(C_82850287.f_78205111).m_00130811();
      if (SprintListener.postSprint(SprintEventType.MOTION_SPRINT).isMotionSprint()) {
         attributeValue = 0.13000001F;
      }

      f = (float)(f * ((attributeValue / super.f_77844715.m_91400950() + 1.0) / 2.0));
      if (super.f_77844715.m_91400950() == 0.0F || Float.isNaN(f) || Float.isInfinite(f)) {
         f = 1.0F;
      }

      if (this.m_14571956() && this.m_60923905().m_23235460() == C_97448347.f_09748618) {
         float f2 = this.m_42839784() / 20.0F;
         if (f2 > 1.0F) {
            f2 = 1.0F;
         } else {
            f2 *= f2;
         }

         f *= 1.0F - f2 * 0.15F;
      }

      return f;
   }

   @Inject(method = "m_92598320()F", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getFovModifier$1(CallbackInfoReturnable cir) {
      Float result = this.augustus$patch$ClientPlayerEntity$getFovModifier();
      cir.setReturnValue(result);
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_64041439;Lcom/mojang/authlib/GameProfile;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_64041439 value, GameProfile gameProfile, CallbackInfo ci) {
      this.cosmetics = new HashMap();
   }
}
