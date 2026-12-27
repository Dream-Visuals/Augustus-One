package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57199446;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_57199446.class)
public abstract class FarmlandBlockAdded extends C_57199446 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_10)
         ? new C_82690114(n, n2, n3, n + 1.0, n2 + 0.9375, n3 + 1.0)
         : new C_82690114(n, n2, n3, n + 1, n2 + 1, n3 + 1);
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      switch (facing) {
         case f_59813843:
            return true;
         case f_85894169:
         case f_69435489:
         case f_22873477:
         case f_13837784:
            C_81592558 block = ((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956();
            return !block.m_57757663() && block != C_53524147.f_91423975;
         default:
            return super.shouldSideBeRendered(world, n, n2, n3, facing);
      }
   }
}
