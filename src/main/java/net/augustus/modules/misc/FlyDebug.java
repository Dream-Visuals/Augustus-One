package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos.Mutable;

public class FlyDebug extends Module implements ClickListener, TickListener, MoveInputListener {
   private boolean wasInWater;
   private int lastWaterLevel;

   public FlyDebug() {
      super("FlyDebug", "FlyDebug", Color.BLACK, Categorys.MISC);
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
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.options.useKey.isPressed()) {
         System.out.println("Right Click " + mc.player.ticks);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onEarlyTick() {
      if (Augustus.getInstance().getModuleManager().fly.isToggled() || !mc.player.onGround) {
         System.out.println("In Air Ticks: " + mc.player.airTicks + " " + mc.player.ticks);
         System.out.println("Is in water: " + mc.player.isInWater() + " " + mc.player.ticks);
      }

      this.wasInWater = mc.player.isInWater();
      this.lastWaterLevel = this.getMinIntersectingWaterLevel();
   }

   @Override
   public void onLateTick() {
      int n = Integer.MAX_VALUE;
      if (!Augustus.getInstance().getModuleManager().fly.isToggled() && (n = this.getMinIntersectingWaterLevel()) > 0 && n < 10 && mc.player.onGround) {
         Augustus.getInstance().getModuleManager().fly.setToggled(true);
         this.sendChatMessage(mc.player.velocityX + " " + mc.player.velocityY + " " + mc.player.velocityZ);
         this.sendChatMessage(n);
      }
   }

   public int getMinIntersectingWaterLevel() {
      Box entityBoundingBox = mc.player.getShape();
      int n = MathHelper.floor(entityBoundingBox.minX);
      int n2 = MathHelper.floor(entityBoundingBox.maxX + 1.0);
      int n3 = MathHelper.floor(entityBoundingBox.minY);
      int n4 = MathHelper.floor(entityBoundingBox.maxY + 1.0);
      int n5 = MathHelper.floor(entityBoundingBox.minZ);
      int n6 = MathHelper.floor(entityBoundingBox.maxZ + 1.0);
      Mutable pos = new Mutable();
      int n7 = Integer.MAX_VALUE;

      for (int i = n; i < n2; i++) {
         for (int j = n3; j < n4; j++) {
            for (int k = n5; k < n6; k++) {
               BlockState blockState = mc.world.getBlockState(pos.set(i, j, k));
               if (blockState.getBlock().getMaterial() == Material.WATER) {
                  int value = (Integer)blockState.get(LiquidBlock.LEVEL);
                  double d = j + 1;
                  if (value < 8) {
                     d = j + 1 - value / 8.0;
                  }

                  if (d >= entityBoundingBox.minY && value <= n7) {
                     n7 = value;
                  }
               }
            }
         }
      }

      return n7;
   }
}
