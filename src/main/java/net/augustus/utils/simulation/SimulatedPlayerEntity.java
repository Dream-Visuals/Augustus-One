package net.augustus.utils.simulation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.stat.PlayerStats;
import net.minecraft.world.World;

public class SimulatedPlayerEntity extends LocalClientPlayerEntity {
   public SimulatedPlayerEntity(Minecraft mc2, World world, ClientPlayNetworkHandler netHandlerPlayClient, PlayerStats statFileWriter) {
      super(mc2, world, netHandlerPlayClient, statFileWriter);
   }
}
