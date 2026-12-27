package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_13509111;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_64125631;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89496465;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_97645581.C_40495590;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_89496465.class)
public abstract class CauldronBlockAdded extends C_89496465 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      if (world.f_50876584) {
         return true;
      } else {
         C_88708284 currentItem = player.f_29439708.m_27760697();
         if (currentItem == null) {
            return true;
         } else {
            int value = (Integer)state.m_55588988(C_89496465.f_02207911);
            C_98888256 item = currentItem.m_23235460();
            if (item == C_97448347.f_13410684) {
               return true;
            } else if (item == C_97448347.f_38999372) {
               return true;
            } else {
               if (value > 0 && item instanceof C_97645581) {
                  C_97645581 itemArmor = (C_97645581)item;
                  if (itemArmor.m_71370362() == C_40495590.f_06228876 && itemArmor.m_12416499(currentItem)) {
                     return true;
                  }
               }

               return value > 0 && item instanceof C_64125631 && C_13509111.m_51640893(currentItem) > 0;
            }
         }
      }
   }
}
