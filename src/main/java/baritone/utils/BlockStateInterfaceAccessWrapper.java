package baritone.utils;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.WorldGeneratorType;

public final class BlockStateInterfaceAccessWrapper implements WorldView {
   private final BlockStateInterface bsi;
   private final WorldView world;

   public boolean isAirBlock(int n, int n2, int n3) {
      return this.bsi.get0(n, n2, n3).getBlock().getMaterial() == Material.AIR;
   }

   @Override
   public boolean isAir(BlockPos pos) {
      return this.bsi.get0(pos.getX(), pos.getY(), pos.getZ()).getBlock().getMaterial() == Material.AIR;
   }

   public BlockState getBlockState(double d, double d2, double d3) {
      return this.bsi.get0((int)d, (int)d2, (int)d3);
   }

   @Override
   public int getDirectSignal(BlockPos pos, Direction facing) {
      return 0;
   }

   @Override
   public WorldGeneratorType getGeneratorType() {
      return this.world.getGeneratorType();
   }

   public BlockStateInterfaceAccessWrapper(BlockStateInterface blockStateInterface, WorldView world2) {
      this.bsi = blockStateInterface;
      this.world = world2;
   }

   @Override
   public boolean isEmpty() {
      return false;
   }

   public int getCombinedLight(int n, int n2, int n3, int n4) {
      return 0;
   }

   // Port Fabric : méthode vanilla de WorldView (le jeu patché l'avait remplacée par getCombinedLight).
   @Override
   public int getLightColor(BlockPos pos, int n) {
      return 0;
   }

   @Override
   public Biome getBiome(BlockPos pos) {
      return Biome.FOREST;
   }

   public BlockState getBlockState2(int n, int n2, int n3) {
      return this.bsi.get0(n, n2, n3);
   }

   @Override
   public BlockState getBlockState(BlockPos pos) {
      return this.bsi.get0(pos.getX(), pos.getY(), pos.getZ());
   }

   @Override
   public BlockEntity getBlockEntity(BlockPos pos) {
      return null;
   }
}
