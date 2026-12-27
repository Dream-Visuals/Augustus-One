package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_36401657;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_36401657.class)
public abstract class TntBlockAdded extends C_36401657 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      if (player.m_01577449() != null) {
         C_98888256 item = player.m_01577449().m_23235460();
         if (item == C_97448347.f_12482503 || item == C_97448347.f_46810376) {
            return true;
         }
      }

      return this.m_39069644(world, pos, state, player, facing, f, f2, f3);
   }
}
