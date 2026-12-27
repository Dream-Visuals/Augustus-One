package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.cls.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_64074579;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_99660737;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_99660737.class)
public abstract class ServerPlayNetworkHandlerAdded extends C_99660737 {
   protected ServerPlayNetworkHandlerAdded() {
      super((net.minecraft.server.MinecraftServer)null, (net.minecraft.unmapped.C_05587068)null, (net.minecraft.unmapped.C_49202226)null);
   }

   @Shadow @Final private net.minecraft.server.MinecraftServer f_61925799;

   public void processSwingHand(C0APacketSwingHand packet) {
      C_64074579.m_11206230(packet, this, this.f_49078788.m_46190900());
      this.f_49078788.m_17302810();
      this.f_49078788.m_68509015();
   }

   public void processTryUseItemOnBlock(CPacketPlayerTryUseItemOnBlock block) {
      C_64074579.m_11206230(block, this, this.f_49078788.m_46190900());
      C_70668269 world = this.f_61925799.m_54705229(this.f_49078788.f_11819711);
      C_88708284 heldItem = this.f_49078788.m_68650840();
      C_32594356 position = block.getPosition();
      C_28786548 placedBlockDirection = block.getPlacedBlockDirection();
      this.f_49078788.m_17302810();
      if (position.m_62825721() < this.f_61925799.m_91931638() - 1
         || placedBlockDirection != C_28786548.f_59813843 && position.m_62825721() < this.f_61925799.m_91931638()) {
         if (this.f_49078788.m_84092620(position.m_32364273() + 0.5, position.m_62825721() + 0.5, position.m_23514936() + 0.5) < 64.0
            && !this.f_61925799.m_29549752(world, position, this.f_49078788)
            && world.m_03846112().m_17500029(position)) {
            this.f_49078788
               .f_52681801
               .m_96830245(this.f_49078788, world, heldItem, position, placedBlockDirection, block.getFacingX(), block.getFacingY(), block.getFacingZ());
         }
      } else {
         C_52592795 chatComponentTranslation = new C_52592795("build.tooHigh", new Object[]{this.f_61925799.m_91931638()});
         chatComponentTranslation.m_07293437().m_28212849(C_49122968.f_40250287);
         this.f_49078788.f_70275341.m_61088315(new C_47185453(chatComponentTranslation));
      }

      this.f_49078788.f_70275341.m_61088315(new C_92666871(world, position));
      this.f_49078788.f_70275341.m_61088315(new C_92666871(world, position.m_39481470(placedBlockDirection)));
   }
}
