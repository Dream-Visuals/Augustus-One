package net.augustus.modules.legit;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult.Type;

public class AutoWater extends Module implements ClickListener, SilentSlotListener {
   private final BooleanValue autoSlot = (BooleanValue)new BooleanValue(this, "AutoSlot", true).markVisualOnly();
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private int bucketHotbarSlot = -1;
   private int ticksSinceLastUse;
   private BlockPos lastAimedBlockPos = null;

   public AutoWater() {
      super("AutoWater", "AutomatischesWasser", new Color(66, 135, 245), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onPostSilentSlot() {
      this.bucketHotbarSlot = -1;
      this.ticksSinceLastUse++;
      if (mc.player != null
         && ClientManagers.rotationController.hasNoActiveOwner()
         && mc.crosshairTarget != null
         && mc.crosshairTarget.type == Type.BLOCK
         && this.lastAimedBlockPos != null
         && this.lastAimedBlockPos.equalsPos(mc.crosshairTarget.getPos())) {
         BlockPos pos = mc.crosshairTarget.getPos().offset(mc.crosshairTarget.face);
         Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 0.9, pos.getZ() + 1);
         if (box.intersects(mc.player.getShape().grown(-0.1, 0.0, -0.1)) && mc.player.isOnFire()) {
            int n;
            if (this.autoSlot.getValue()) {
               n = this.findBucketHotbarSlot();
            } else {
               n = this.checkBucketSlot(mc.player.inventory.selectedSlot + 36);
            }

            this.bucketHotbarSlot = n;
         }

         boolean flag = false;
         BlockState blockState = mc.world.getBlockState(pos);
         if (blockState.getBlock() instanceof LiquidBlock) {
            flag = ((Integer)blockState.get(LiquidBlock.LEVEL)) == 0;
         }

         boolean flag2 = false;
         box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 4.5, pos.getZ() + 1);
         if (box.intersects(mc.player.getShape())) {
            flag2 = true;
         }

         if ((
               mc.player.fallDistance > 3.0F && mc.crosshairTarget.face == Direction.UP && flag2
                  || mc.player.fallDistance == 0.0F && mc.player.isInWater() && flag
            )
            && mc.crosshairTarget.type == Type.BLOCK) {
            int n4;
            if (this.autoSlot.getValue()) {
               n4 = this.findBucketHotbarSlot();
            } else {
               n4 = this.checkBucketSlot(mc.player.inventory.selectedSlot + 36);
            }

            this.bucketHotbarSlot = n4;
         }
      }

      this.lastAimedBlockPos = mc.crosshairTarget == null ? null : mc.crosshairTarget.getPos();
      if (this.autoSlot.getValue() && this.bucketHotbarSlot != -1) {
         SilentSlotManager.requestSlot(this, 5, this.bucketHotbarSlot, this.silentSlotSwitching.getValue());
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.bucketHotbarSlot != -1 && this.ticksSinceLastUse > 2) {
         event.addRightClicks(1);
         this.ticksSinceLastUse = 0;
      }
   }

   private int findBucketHotbarSlot() {
      for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null
            && (
               stack.getItem() == Item.byId(326) && !mc.player.isInWater()
                  || stack.getItem() == Item.byId(325) && mc.player.fallDistance < 1.0F && mc.player.isInWater()
            )) {
            return i - 36;
         }
      }

      return -1;
   }

   private int checkBucketSlot(int n) {
      ItemStack stack = mc.player.playerMenu.getSlot(n).getItem();
      return stack != null
            && (
               stack.getItem() == Item.byId(326) && !mc.player.isInWater()
                  || stack.getItem() == Item.byId(325) && mc.player.fallDistance < 1.0F && mc.player.isInWater()
            )
         ? n - 36
         : -1;
   }
}
