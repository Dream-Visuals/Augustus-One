package baritone.api.utils;

import baritone.api.BaritoneAPI;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_06007608.C_36868821;

public interface IPlayerController {
   boolean processRightClick(C_40996800 value, C_64041439 value2, C_88708284 value3);

   void syncHeldItem();

   boolean clickBlock(C_32594356 value, C_28786548 value2);

   C_88708284 windowClick(int n, int n2, int n3, int n4, C_40996800 value);

   boolean hasBrokenBlock();

   C_36868821 getGameType();

   void setHittingBlock(boolean flag);

   default double getBlockReachDistance() {
      return this.getGameType().m_86131637() ? 5.0 : ((Float)BaritoneAPI.getSettings().blockReachDistance.value).floatValue();
   }

   boolean processRightClickBlock(C_57778754 value, C_34399650 value2, C_88708284 value3, C_32594356 value4, C_28786548 value5, C_94584382 value6);

   boolean onPlayerDamageBlock(C_32594356 value, C_28786548 value2);

   void resetBlockRemoving();
}
