package net.augustus.modules.modes.fly;

import java.util.OptionalInt;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AirPlaceFlyMode extends FlyMode {
   private int targetYLevel = 0;
   private int verticalStepDir = 0;

   public AirPlaceFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.targetYLevel = (int)mc.player.lastGroundY;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (mc.player.airTicks == 1) {
         this.targetYLevel = this.targetYLevel + this.verticalStepDir;
         System.out.println(this.verticalStepDir);
      }

      this.verticalStepDir = 0;
      if (event.isJump()) {
         this.verticalStepDir = 1;
      } else if (event.isSneak()) {
         event.setSneak(false);
         this.verticalStepDir = -1;
      }

      event.setJump(true);
   }

   @Override
   public void onClick(EventClick event) {
      event.setBlockAllClicks(true);
      event.setIgnoreVanillaClicks(true);
      if (mc.player.y - 0.5 < this.targetYLevel && !mc.player.onGround && mc.player.velocityY < 0.0) {
         double d = mc.player.x + mc.player.lastMotionX * 2.0;
         double d2 = mc.player.z + mc.player.lastMotionZ * 2.0;
         BlockPos pos = new BlockPos(d, this.targetYLevel - 1, d2);
         if (mc.world.getBlockState(pos).getBlock().getMaterial() == Material.AIR
            && mc.player.getItemInHand() != null
            && mc.player.getItemInHand().getItem() instanceof BlockItem
            && mc.interactionManager.useBlock(mc.player, mc.world, mc.player.getItemInHand(), pos, Direction.UP, new Vec3d(d, pos.getY(), d2))) {
            mc.player.swingArm();
         }
      }
   }

   @Override
   public void onEarlyTick() {
      RotationController rotationController = Augustus.getInstance().getRotationController();
      Fly fly2 = Augustus.getInstance().getModuleManager().fly;
      rotationController.requestPitch(90.0F, -100, fly2);
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onSilentSlot() {
      int n = this.findBlockHotbarSlot();
      if (n != -1) {
         SilentSlotManager.requestSlot(Augustus.getInstance().getModuleManager().fly, -1000, n);
      }
   }

   private int findBlockHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      containerSlotQuery = containerSlotQuery.filterItem(obj -> obj instanceof BlockItem);
      OptionalInt optionalInt = containerSlotQuery.filterStackAndSlot((obj2, obj3) -> isValidPlaceableBlock((ItemStack)obj2, (Integer)obj3))
         .findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() - 36 : -1;
   }

   private static boolean isValidPlaceableBlock(ItemStack stack, Integer num) {
      return stack != null && stack.size > 0 && BlockUtil.isValidScaffoldBlock(stack);
   }
}
