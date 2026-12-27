package net.augustus.modules.render;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.awt.Color;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.HashSet;
import net.augustus.events.EventBlockChange;
import net.augustus.events.EventChunkLoad;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.BlockChangeListener;
import net.augustus.events.listeners.ChunkLoadListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_13378080;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_95143553;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_68899226.C_57602253;
import org.lwjgl.opengl.GL11;

public class MiniMap extends Module implements TickListener, RenderListener, PacketListener, BlockChangeListener, LoadWorldListener, ChunkLoadListener {
   private final DoubleValue height = new DoubleValue(this, "Height", 255.0, 0.0, 255.0, 0);
   private final DoubleValue posX = new DoubleValue(this, "PosX", 0.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 20.0, 0.0, 100.0, 2);
   private final DoubleValue size = new DoubleValue(this, "Size", 200.0, 10.0, 400.0, 0);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 100.0, 50.0, 400.0, 2);
   private final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this).removeBlurSetting().withCustomShadowColor(Color.black);
   private final Long2ObjectMap chunkMapCache = new Long2ObjectOpenHashMap();
   private int renderX = 5;
   private int renderY = 5;
   private int[][] pixelColors = (int[][])null;
   private ByteBuffer textureBuffer = null;
   private int textureId = -1;
   private int maxHeight = 255;

   public MiniMap() {
      super("MiniMap", "TomTom", new Color(92, 214, 98), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      if (mc.f_26407825 != null) {
         this.scanLoadedChunks();
      }
   }

   private void scanLoadedChunks() {
      if (mc.f_26407825.m_42764957() instanceof C_30731159) {
         C_30731159 chunkProvider = (C_30731159)mc.f_26407825.m_42764957();
         HashSet set = new HashSet();
         C_57602253[] hashArray = chunkProvider.f_83617896.f_16031248;
         int length = hashArray.length;

         for (int i = 0; i < length; i++) {
            for (C_57602253 j = hashArray[i]; j != null; j = j.f_87767751) {
               if (set.add(j)) {
                  C_14917579 value = (C_14917579)j.m_66429520();
                  this.scanChunkColumn(value.f_61945954 << 4, value.f_46577147 << 4);
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(55);
      this.toggleEventSubscription(56);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      int value = (int)this.size.getValue();
      this.renderX = (int)((mc.f_31800787 - (value + 2)) * (this.posX.getValue() / 100.0)) + 1;
      this.renderY = (int)((mc.f_74192110 - (value + 2)) * (this.posY.getValue() / 100.0)) + 1;
      BlurShadowManager.enableOneShotPass(false, this.blurShadowSettings.isShadowActive());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderMinimapPass(sr, value, shaderRenderPass));
      RenderUtil.resetGlColorState();
   }

   @Override
   public void onBlockChange(EventBlockChange event) {
      if (mc.f_26407825 != null) {
         int x = event.getX();
         int y = event.getY();
         int z = event.getZ();
         int n = x & 15;
         int n2 = z & 15;
         int[][][] orCreateChunkData = this.getOrCreateChunkData(x, z);
         if (y >= orCreateChunkData[1][n][n2]) {
            C_13378080 solidMapColor = this.getSolidMapColor(event.getBlockState());
            if (solidMapColor == null) {
               C_14917579 chunkFromChunkCoords = mc.f_26407825.m_27928573(x, z);

               for (int i = Math.min(this.maxHeight, chunkFromChunkCoords.getPrecipitationHeightY(x, z)); i >= 0; i--) {
                  C_15815210 blockStateFromChunk = mc.f_26407825.getBlockStateFromChunk(chunkFromChunkCoords, x, i, z);
                  C_81592558 block = blockStateFromChunk.m_41958956();
                  if (block.m_80029306() != C_89604096.f_74758574 && !(block instanceof C_95143553)) {
                     orCreateChunkData[1][n][n2] = i;
                     orCreateChunkData[0][n][n2] = blockStateFromChunk.m_41958956().m_97857476(blockStateFromChunk).f_09233878;
                     return;
                  }
               }

               orCreateChunkData[1][n][n2] = -1;
               orCreateChunkData[0][n][n2] = -8477711;
            } else {
               orCreateChunkData[1][n][n2] = y;
               orCreateChunkData[0][n][n2] = solidMapColor.f_09233878;
            }
         }
      }
   }

   @Override
   public void onPostTick() {
      if (mc.f_28396371 != null) {
         if ((int)this.height.getValue() != this.maxHeight && mc.f_28396371.f_41909716 % 5 == 0) {
            this.maxHeight = (int)this.height.getValue();
            this.clearMapCache();
            this.scanLoadedChunks();
         }

         this.updateMinimapTexture((int)this.scale.getValue());
      }
   }

   @Override
   public void onChunkLoad(EventChunkLoad event) {
      this.scanChunkColumn(event.getChunkX() << 4, event.getChunkZ() << 4);
   }

   private void scanChunkColumn(int n, int n2) {
      int[][][] orCreateChunkData = this.getOrCreateChunkData(n, n2);
      C_14917579 chunkFromBlockCoords = mc.f_26407825.getChunkFromBlockCoords(n, n2);

      for (int i = 0; i < 16; i++) {
         column:
         for (int j = 0; j < 16; j++) {
            for (int k = Math.min(this.maxHeight, chunkFromBlockCoords.getPrecipitationHeightY(n + i, n2 + j)); k >= 0; k--) {
               C_15815210 blockStateFromChunk = mc.f_26407825.getBlockStateFromChunk(chunkFromBlockCoords, n + i, k, n2 + j);
               C_81592558 block = blockStateFromChunk.m_41958956();
               if (block.m_80029306() != C_89604096.f_74758574 && !(block instanceof C_95143553)) {
                  orCreateChunkData[1][i][j] = k;
                  orCreateChunkData[0][i][j] = blockStateFromChunk.m_41958956().m_97857476(blockStateFromChunk).f_09233878;
                  continue column;
               }
            }

            orCreateChunkData[1][i][j] = -1;
            orCreateChunkData[0][i][j] = -8477711;
         }
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.clearMapCache();
   }

   private void updateMinimapTexture(int n) {
      if (this.textureId == -1) {
         this.textureId = this.createMapTexture(n, n);
      }

      if (this.pixelColors == null || this.textureBuffer == null || this.pixelColors.length != n) {
         this.allocateTextureBuffers(n);
         C_37925375.m_81407415(this.textureId);
         this.textureId = this.createMapTexture(n, n);
      }

      this.populatePixelGrid(n, this.pixelColors);
      int[][] pixelColors3 = this.pixelColors;
      int textureId2 = this.textureId;
      this.uploadPixelGridToTexture(this.textureBuffer, textureId2, pixelColors3, n, n);
   }

   public int[][][] getOrCreateChunkData(int n, int n2) {
      synchronized (this.chunkMapCache) {
         n >>= 4;
         n2 >>= 4;
         int[][][] intsArrs = (int[][][])this.chunkMapCache.get(n & 4294967295L | (n2 & 4294967295L) << 32);
         if (intsArrs == null) {
            intsArrs = new int[2][16][16];
            this.putChunkData(n, n2, intsArrs);
         }

         return intsArrs;
      }
   }

   public void putChunkData(int n, int n2, int[][][] intsArrs) {
      this.chunkMapCache.put(n & 4294967295L | (n2 & 4294967295L) << 32, intsArrs);
   }

   private C_13378080 getSolidMapColor(C_15815210 state) {
      C_81592558 block = state.m_41958956();
      return block.m_80029306() != C_89604096.f_74758574 && !(block instanceof C_95143553) ? block.m_97857476(state) : null;
   }

   private void drawMinimapTexture(int n) {
      C_37925375.m_33736929();
      C_37925375.m_20466433(this.textureId);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_42968381);
      worldRenderer.m_07150154(this.renderX, this.renderY + n, 0.0).m_37170459(0.0, 1.0).m_27858740();
      worldRenderer.m_07150154(this.renderX + n, this.renderY + n, 0.0).m_37170459(1.0, 1.0).m_27858740();
      worldRenderer.m_07150154(this.renderX + n, this.renderY, 0.0).m_37170459(1.0, 0.0).m_27858740();
      worldRenderer.m_07150154(this.renderX, this.renderY, 0.0).m_37170459(0.0, 0.0).m_27858740();
      instance.m_70070273();
   }

   private void allocateTextureBuffers(int n) {
      this.pixelColors = new int[n][n];
      this.textureBuffer = ByteBuffer.allocateDirect(n * n * 4);
   }

   private void clearMapCache() {
      this.pixelColors = (int[][])null;
      this.textureBuffer = null;
      synchronized (this.chunkMapCache) {
         this.chunkMapCache.clear();
      }
   }

   private void populatePixelGrid(int n, int[][] intsArr) {
      int n2 = (int)mc.f_28396371.f_78826675 - n / 2;
      int n3 = (int)mc.f_28396371.f_97691941 - n / 2;
      int n4 = n / 16 + 2;
      int n6 = -(n2 & 15);
      int n8 = -(n3 & 15);

      for (int i = -1; i < n4; i++) {
         for (int j = -1; j < n4; j++) {
            int n9 = n2 + i * 16;
            int n10 = n3 + j * 16;
            int[][] intsArr2 = this.getOrCreateChunkData(n9, n10)[0];

            for (int k = 0; k < 16; k++) {
               for (int m = 0; m < 16; m++) {
                  int n11 = intsArr2[k][m];
                  int n12 = n9 + k - n2 + n6;
                  int n13 = n10 + m - n3 + n8;
                  if (n12 < n && n12 >= 0 && n13 < n && n13 >= 0) {
                     intsArr[n12][n13] = n11;
                  }
               }
            }
         }
      }
   }

   private int createMapTexture(int n, int n2) {
      int n3 = C_37925375.m_58462799();
      C_37925375.m_20466433(n3);
      GL11.glTexImage2D(3553, 0, 6408, n, n2, 0, 6408, 5121, (ByteBuffer)null);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      return n3;
   }

   private void uploadPixelGridToTexture(ByteBuffer buf, int n, int[][] intsArr, int n2, int n3) {
      for (int i = 0; i < n3; i++) {
         for (int j = 0; j < n2; j++) {
            int n4 = intsArr[j][i];
            int n5 = n4 >> 16 & 0xFF;
            int n6 = n4 >> 8 & 0xFF;
            int n7 = n4 & 0xFF;
            int n8 = n4 != 0 ? 255 : 0;
            buf.put((byte)n5);
            buf.put((byte)n6);
            buf.put((byte)n7);
            buf.put((byte)n8);
            intsArr[j][i] = 0;
         }
      }

      ((Buffer)buf).flip();
      C_37925375.m_20466433(n);
      GL11.glTexSubImage2D(3553, 0, 0, 0, n2, n3, 6408, 5121, buf);
      ((Buffer)buf).clear();
   }

   private void renderMinimapPass(C_43718703 sr, int n, ShaderRenderPass shaderRenderPass) {
      C_37925375.m_46595713();
      RenderUtil.setGlColorRgba(255, 255, 255, 255);
      C_37925375.m_55305366();
      C_37925375.m_77345436(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0F);
      int n2 = this.renderX - 1;
      int n3 = this.renderY - 1;
      int n4 = this.renderX + n + 1;
      int n5 = this.renderY + n + 1;
      RenderUtil.drawRect(n2, n3, n4, n5, this.blurShadowSettings.resolvePassColor(shaderRenderPass, -267119596));
      n4 = this.renderX + n;
      n5 = this.renderY + n;
      RenderUtil.drawRect(this.renderX, this.renderY, n4, n5, this.blurShadowSettings.resolvePassColor(shaderRenderPass, -15461356));
      RenderUtil.setGlColorRgba(255, 255, 255, 255);
      this.drawMinimapTexture(n);
      RenderUtil.drawRect(this.renderX + n / 2 - 1, this.renderY + n / 2 - 1, this.renderX + n / 2 + 1, this.renderY + n / 2 + 1, Color.RED.getRGB());
      C_37925375.m_23590488();
      C_37925375.m_46595713();
      RenderUtil.setGlColorRgba(255, 255, 255, 255);
   }
}
