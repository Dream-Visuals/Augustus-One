package fr.augustusfabric.mixin.added;

import baritone.Baritone;
import net.augustus.Augustus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_84578911;
import org.lwjgl.opengl.GL14;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_84578911.class)
public abstract class RenderChunkListAdded extends C_84578911 {
   public C_32594356 getRenderChunkPosition(C_68333747 renderChunk) {
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()
         && (Boolean)Baritone.settings().renderCachedChunks.value
         && !Minecraft.m_20213497().m_10057689()
         && Minecraft.m_20213497().f_26407825.m_41814513(renderChunk.m_08421318()).m_44951106()) {
         C_37925375.m_65692258();
         C_37925375.m_94088189();
         GL14.glBlendColor(0.0F, 0.0F, 0.0F, (Float)Baritone.settings().cachedChunksOpacity.value);
         C_37925375.m_55656894(32771, 32772, 1, 0);
      }

      return renderChunk.m_08421318();
   }
}
