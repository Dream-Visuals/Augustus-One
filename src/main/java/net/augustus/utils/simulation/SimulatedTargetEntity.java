package net.augustus.utils.simulation;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class SimulatedTargetEntity extends LivingEntity {
   public SimulatedTargetEntity(World world) {
      super(world);
   }

   @Override
   public ItemStack[] getEquipment() {
      return new ItemStack[0];
   }

   @Override
   public ItemStack getDisplayItemInHand() {
      return null;
   }

   @Override
   public ItemStack getEquipment(int n) {
      return null;
   }

   @Override
   public void setEquipment(int n, ItemStack stack) {
   }

   @Override
   public ItemStack getArmor(int n) {
      return null;
   }
}
