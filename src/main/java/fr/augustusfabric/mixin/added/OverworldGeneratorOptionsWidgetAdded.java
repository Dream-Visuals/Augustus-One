package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_63401380;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_63401380.class)
public abstract class OverworldGeneratorOptionsWidgetAdded extends C_63401380 {
   protected OverworldGeneratorOptionsWidgetAdded() {
      super((net.minecraft.client.Minecraft)null, (int)0, (int)0, (int)0, (int)0, (int)0, (net.minecraft.unmapped.C_63401380.C_46965160)null, (net.minecraft.unmapped.C_63401380.C_47061926[][])null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_31402669 f_77216272;

   public C_29058632 getComponent(int n) {
      return (C_29058632)this.f_77216272.m_27254692(n);
   }
}
