package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.List;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_07875330;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_07875330.class)
public abstract class LilyPadBlockAdded extends C_07875330 {
   @Shadow public abstract void setBlockBounds2(double d, double d2, double d3, double d4, double d5, double d6);

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)
         ? new C_82690114(n + 0.0625, n2 + 0.0, n3 + 0.0625, n + 0.9375, n2 + 0.09375, n3 + 0.9375)
         : new C_82690114(
            n + super.f_74837862, n2 + super.f_00542268, n3 + super.f_37253879, n + super.f_38964709, n2 + super.f_93913410, n3 + super.f_01628275
         );
   }

   public void augustus$patch$LilyPadBlock$addCollisions(C_64041439 world, C_32594356 pos, C_15815210 state, C_82690114 box, List list, C_42232651 entity) {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
         this.setBlockBounds2(0.0625, 0.0, 0.0625, 0.9375, 0.09375, 0.9375);
      } else {
         float f = 0.5F;
         float f2 = 0.015625F;
         this.m_86422250(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, f2, 0.5F + f);
      }

      if (!(entity instanceof C_13860305)) {
         super.m_64404227(world, pos, state, box, list, entity);
      }
   }

   @Inject(
      method = "m_64404227(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_15815210;Lnet/minecraft/unmapped/C_82690114;Ljava/util/List;Lnet/minecraft/unmapped/C_42232651;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$addCollisions$0(
      C_64041439 value, C_32594356 value2, C_15815210 value3, C_82690114 value4, List list, C_42232651 value5, CallbackInfo ci
   ) {
      this.augustus$patch$LilyPadBlock$addCollisions(value, value2, value3, value4, list, value5);
      ci.cancel();
   }
}
