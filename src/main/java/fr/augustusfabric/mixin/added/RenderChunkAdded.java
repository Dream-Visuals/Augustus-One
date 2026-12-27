package fr.augustusfabric.mixin.added;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.utils.IPlayerContext;
import fr.augustusfabric.compat.Ctors;
import fr.augustusfabric.compat.optifine.AabbFrame;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.CustomBlockLayers;
import net.augustus.Augustus;
import net.augustus.events.listeners.ChunkUnloadListener;
import net.augustus.utils.MutableReference;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_25036739;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_51265047;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;
import net.minecraft.unmapped.C_80821451;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_81669619;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_97313606;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_68333747.class)
public abstract class RenderChunkAdded extends C_68333747 {
   protected RenderChunkAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (net.minecraft.unmapped.C_24384787)null, (net.minecraft.unmapped.C_32594356)null, (int)0);
   }

   @Shadow private net.minecraft.unmapped.C_64041439 f_34233742;
   @Shadow private net.minecraft.unmapped.C_32594356 f_93931534;
   @Shadow protected abstract void m_35290162();

   public C_77523700[] blockLayersSingle;
   public C_14917579 chunk;
   public boolean isMipmaps;
   public C_32594356[] positionOffsets16;
   public int regionX;
   public int regionZ;
   public C_68333747[] renderChunkNeighbours;
   public boolean renderChunkNeighboursUpdated;
   public boolean renderChunksOffset16Updated;
   public AabbFrame boundingBoxParent;

   public C_81669619 createRegionRenderCache(C_64041439 world2, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
      return Ctors.new_RenderChunkRegion(world2, n, n2, n3, n4, n5, n6, n7);
   }

   public C_77523700 fixBlockLayer(C_15815210 state, C_77523700 enumWorldBlockLayer) {
      if (CustomBlockLayers.isActive()) {
         C_77523700 renderLayer = CustomBlockLayers.getRenderLayer(state);
         if (renderLayer != null) {
            return renderLayer;
         }
      }

      if (this.isMipmaps) {
         if (enumWorldBlockLayer == C_77523700.f_49326711) {
            C_81592558 block = state.m_41958956();
            if (block instanceof C_51265047) {
               return enumWorldBlockLayer;
            }

            if (block instanceof C_80821451) {
               return enumWorldBlockLayer;
            }

            return C_77523700.f_85080407;
         }
      } else if (enumWorldBlockLayer == C_77523700.f_85080407) {
         return C_77523700.f_49326711;
      }

      return enumWorldBlockLayer;
   }

   public C_14917579 getChunk(C_32594356 pos) {
      C_14917579 chunk2 = this.chunk;
      if (chunk2 != null && chunk2.m_78175674()) {
         return chunk2;
      } else {
         chunk2 = this.f_34233742.m_41814513(pos);
         this.chunk = chunk2;
         return chunk2;
      }
   }

   public boolean isChunkEmpty(C_32594356 pos) {
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()
         && (Boolean)Baritone.settings().renderCachedChunks.value
         && !Minecraft.m_20213497().m_10057689()) {
         Baritone primaryBaritone = (Baritone)BaritoneAPI.getProvider().getPrimaryBaritone();
         IPlayerContext playerContext = primaryBaritone.getPlayerContext();
         if (playerContext.player() != null && playerContext.world() != null && primaryBaritone.bsi != null) {
            C_32594356 position2 = this.m_08421318();

            for (int i = -1; i <= 1; i++) {
               for (int j = -1; j <= 1; j++) {
                  if (primaryBaritone.bsi.isLoaded(16 * i + position2.m_32364273(), 16 * j + position2.m_23514936())) {
                     return false;
                  }
               }
            }
         }
      }

      int y = pos.m_62825721();
      int n = y + 15;
      return this.getChunk(pos).m_90247949(y, n);
   }

   public void postRenderOverlay(C_77523700 enumWorldBlockLayer, C_25036739 regionRenderCacheBuilder, C_78125257 compiledChunk2, boolean[] flags) {
      if (regionRenderCacheBuilder.m_49391834(enumWorldBlockLayer).isDrawing()) {
         compiledChunk2.m_87241056(enumWorldBlockLayer);
         flags[enumWorldBlockLayer.ordinal()] = true;
      }
   }

   public void postRenderOverlays(C_25036739 regionRenderCacheBuilder, C_78125257 compiledChunk2, boolean[] flags) {
      this.postRenderOverlay(C_77523700.f_49326711, regionRenderCacheBuilder, compiledChunk2, flags);
      this.postRenderOverlay(C_77523700.f_85080407, regionRenderCacheBuilder, compiledChunk2, flags);
      this.postRenderOverlay(C_77523700.f_89803079, regionRenderCacheBuilder, compiledChunk2, flags);
   }

   public void preRenderBlocks(C_93396801 worldRenderer, int n, int n2, int n3) {
      worldRenderer.m_90389466(7, C_90362304.f_51724203);
      if (Config.isRenderRegions()) {
         byte b = 8;
         int n4 = n >> b << b;
         int n5 = n2 >> b << b;
         int n6 = n3 >> b << b;
         n4 = this.regionX;
         n6 = this.regionZ;
         worldRenderer.m_57169809(-n4, -n5, -n6);
      } else {
         worldRenderer.m_57169809(-n, -n2, -n3);
      }
   }

   public void setPosition(C_32594356 pos, MutableReference mutableReference) {
      if (mutableReference != null && (Boolean)mutableReference.getValue() && this.f_93931534 != null && this.chunk != null) {
         ChunkUnloadListener.postChunkUnload(C_97313606.m_72770831(this.chunk.f_61945954, this.chunk.f_46577147));
         Boolean bool = false;
         mutableReference.setValue(bool);
      }

      Augustus.getInstance().getModuleManager().chunkAnimator.onChunkPositionSet(this, pos);
      this.m_54542284();
      this.f_93931534 = pos;
      byte b = 8;
      this.regionX = pos.m_32364273() >> b << b;
      this.regionZ = pos.m_23514936() >> b << b;
      this.f_92982318 = new C_82690114(pos, pos.m_78204897(16, 16, 16));
      this.m_35290162();

      for (int i = 0; i < this.positionOffsets16.length; i++) {
         this.positionOffsets16[i] = null;
      }

      this.renderChunksOffset16Updated = false;
      this.renderChunkNeighboursUpdated = false;

      for (int j = 0; j < this.renderChunkNeighbours.length; j++) {
         C_68333747 renderChunk = this.renderChunkNeighbours[j];
         if (renderChunk != null) {
            ((RenderChunkAdded)renderChunk).renderChunkNeighboursUpdated = false;
         }
      }

      this.chunk = null;
      this.boundingBoxParent = null;
   }

   @Inject(
      method = "<init>(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_24384787;Lnet/minecraft/unmapped/C_32594356;I)V",
      at = @At("CTOR_HEAD"),
      require = 0
   )
   private void augustus$initFields$0(C_64041439 value, C_24384787 value2, C_32594356 value3, int n, CallbackInfo ci) {
      this.blockLayersSingle = new C_77523700[1];
      this.isMipmaps = Config.isMipmaps();
      this.positionOffsets16 = new C_32594356[C_28786548.f_89301433.length];
      this.renderChunksOffset16Updated = false;
      this.renderChunkNeighbours = new C_68333747[C_28786548.f_89301433.length];
      this.renderChunkNeighboursUpdated = false;
   }
}
