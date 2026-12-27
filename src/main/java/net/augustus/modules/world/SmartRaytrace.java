package net.augustus.modules.world;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_24654288.C_25850426;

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
      if (mc.f_28396371 != null && mc.f_19113424 != null) {
         C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
         if (!PlayerUtil.canPlaceHeldItemAtMouseOver(currentEquippedItem) && (mc.f_81460813 == null || mc.f_81460813.f_92820457 != C_25850426.f_19478796)) {
            boolean flag = false;
            ArrayList list = new ArrayList();
            C_24654288 hit = null;

            for (float i = 0.05F; i < 1.0F; i += 0.05F) {
               mc.f_19113424.getMouseOver(i, false);
               currentEquippedItem = mc.f_28396371.m_01577449();
               if (PlayerUtil.canPlaceHeldItemAtMouseOver(currentEquippedItem)) {
                  if (hit == null) {
                     hit = mc.f_81460813;
                  }

                  if (mc.f_81460813.f_72698539 != C_28786548.f_59813843) {
                     flag = true;
                     list.add(mc.f_81460813);
                  }
               }
            }

            if (flag) {
               mc.f_81460813 = (C_24654288)list.get(DefaultRandomGenerator.instance.nextInt(0, list.size() - 1));
            }

            if (hit != null && !flag) {
               mc.f_81460813 = hit;
            }

            if (!flag && hit == null) {
               mc.f_19113424.getMouseOver(1.0F, false);
            }
         }
      }
   }
}
