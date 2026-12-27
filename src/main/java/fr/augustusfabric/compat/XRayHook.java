package fr.augustusfabric.compat;

import net.augustus.modules.render.XRay;
import net.augustus.modules.render.helper.XRayRenderMode;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_81592558;

public final class XRayHook {
   private XRayHook() {
   }

   public static Boolean faceVisible(C_81592558 block, C_46108969 world, C_32594356 neighbor, C_28786548 face) {
      if (!XRay.enabled) {
         return null;
      } else {
         try {
            C_32594356 self = neighbor.m_39481470(face.m_12506097());
            C_15815210 state = world.m_77852500(self);
            XRayRenderMode mode = XRay.getBlockRenderMode(block, state, self);
            if (mode == XRayRenderMode.HIDE) {
               return false;
            }

            if (mode == XRayRenderMode.FORCE_VISIBLE) {
               return true;
            }
         } catch (Throwable e) {
         }

         return null;
      }
   }
}
