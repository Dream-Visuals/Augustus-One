package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_95462098.class)
public abstract class TitleScreenAdded extends C_95462098 {
   public int openGLWarning1Width;
   public int openGLWarning2Width;
   public int openGLWarningX1;
   public int openGLWarningX2;
   public int openGLWarningY1;
   public int openGLWarningY2;
}
