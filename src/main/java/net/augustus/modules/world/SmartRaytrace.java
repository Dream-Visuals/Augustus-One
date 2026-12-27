package net.augustus.modules.world;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class SmartRaytrace extends Module {
   public SmartRaytrace() {
      super("SmartRaytrace", "SchlauerRaytrace", Color.black, Categorys.WORLD);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public void updateSmartRaytrace() {
      if (mc.player != null && mc.gameRenderer != null) {
         ItemStack currentEquippedItem = mc.player.getItemInHand();
         if (!PlayerUtil.canPlaceHeldItemAtMouseOver(currentEquippedItem) && (mc.crosshairTarget == null || mc.crosshairTarget.type != Type.ENTITY)) {
            boolean flag = false;
            ArrayList list = new ArrayList();
            HitResult hit = null;

            for (float i = 0.05F; i < 1.0F; i += 0.05F) {
               mc.gameRenderer.getMouseOver(i, false);
               currentEquippedItem = mc.player.getItemInHand();
               if (PlayerUtil.canPlaceHeldItemAtMouseOver(currentEquippedItem)) {
                  if (hit == null) {
                     hit = mc.crosshairTarget;
                  }

                  if (mc.crosshairTarget.face != Direction.UP) {
                     flag = true;
                     list.add(mc.crosshairTarget);
                  }
               }
            }

            if (flag) {
               mc.crosshairTarget = (HitResult)list.get(DefaultRandomGenerator.instance.nextInt(0, list.size() - 1));
            }

            if (hit != null && !flag) {
               mc.crosshairTarget = hit;
            }

            if (!flag && hit == null) {
               mc.gameRenderer.getMouseOver(1.0F, false);
            }
         }
      }
   }
}
