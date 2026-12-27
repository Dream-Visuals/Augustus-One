package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.cls.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.augustus.viaversion.packet.C0APacketSwingHand;
import net.minecraft.unmapped.C_72786824;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_72786824.class)
public interface ServerPlayPacketHandlerAdded {
   void processSwingHand(C0APacketSwingHand c0APacketSwingHand);

   void processTryUseItemOnBlock(CPacketPlayerTryUseItemOnBlock cPacketPlayerTryUseItemOnBlock);
}
