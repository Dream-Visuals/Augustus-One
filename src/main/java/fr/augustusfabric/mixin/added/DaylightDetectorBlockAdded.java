package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_39027719;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_39027719.class)
public abstract class DaylightDetectorBlockAdded extends C_39027719 {
   protected DaylightDetectorBlockAdded() {
      super(false);
   }

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return player.m_21240230() ? true : this.m_39069644(world, pos, state, player, facing, f, f2, f3);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
   }
}
