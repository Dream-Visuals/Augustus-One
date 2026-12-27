package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_43788474;
import net.minecraft.unmapped.C_54274409;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_54274409.class)
public abstract class CommandBlockAdded extends C_54274409 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return world.m_40611090(pos) instanceof C_43788474 && player.f_77844715.f_63336874;
   }
}
