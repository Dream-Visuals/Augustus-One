package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventBlockOverlay;
import net.augustus.events.listeners.BlockOverlayListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult.Type;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import org.lwjgl.opengl.GL11;

public class BlockOverlay extends Module implements BlockOverlayListener {
   public final ColorSetting color2 = new ColorSetting(this, "Color", new Color(21, 121, 230, 65));
   public final BooleanValue blackLine = new BooleanValue(this, "BlackLine", false);
   public final BooleanValue blockFill = new BooleanValue(this, "BlockFill", true);
   public final DoubleValue lineWidth = new DoubleValue(this, "LineWidth", 5.0, 0.0, 10.0, 2);
   public final BooleanValue inAdventureMode = new BooleanValue(this, "InAdventureMode", true);
   public final BooleanValue onlyBlockFace = new BooleanValue(this, "OnlyBlockFace", false);
   public final DoubleValue blockExpand = new DoubleValue(this, "BlockExpand", 2.0, 0.8, 20.0, 2);
   public final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this).disableBothByDefault();

   public BlockOverlay() {
      super("BlockOverlay", "Blocküberlag", new Color(26, 124, 173), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(4);
   }

   @Override
   public void onBlockOverlay(EventBlockOverlay event) {
      if (mc.crosshairTarget.type == Type.BLOCK) {
         GlStateManager.enableBlend();
         GlStateManager.blendFuncSeparate(770, 771, 1, 0);
         GlStateManager.color4f(0.0F, 0.0F, 0.0F, 0.4F);
         GL11.glLineWidth(2.0F);
         GlStateManager.disableTexture();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }

         GlStateManager.depthMask(false);
         float f = 0.002F;
         BlockPos blockPos = mc.crosshairTarget.getPos();
         Block block = mc.world.getBlockState(blockPos).getBlock();
         if (block.getMaterial() != Material.AIR && mc.world.getWorldBorder().contains(blockPos)) {
            block.setBlockBoundsBasedOnState(mc.world, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            int colorInt = this.color2.getColorInt(0);
            block.setBlockBoundsBasedOnState(mc.world, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            double d = mc.player.prevX + (mc.player.x - mc.player.prevX) * mc.getTimer().partialTick;
            double d2 = mc.player.prevY + (mc.player.y - mc.player.prevY) * mc.getTimer().partialTick;
            double d3 = mc.player.prevZ + (mc.player.z - mc.player.prevZ) * mc.getTimer().partialTick;
            double d4 = this.blockExpand.getValue() / 1000.0;
            Box box = block.getOutlineShape(mc.world, blockPos).grown(d4, d4, d4).moved(-d, -d2, -d3);
            if (this.onlyBlockFace.getValue()) {
               box = getFaceBoundingBox(box, mc.crosshairTarget.face);
            }

            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            Box box2 = box;
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderOverlayPass(box2, colorInt, shaderRenderPass));
            event.cancel();
         }

         GlStateManager.depthMask(true);
         GlStateManager.enableTexture();
         if (Config.isShaderPackLoaded()) {
            Shaders.enableTexture2D();
         }

         GlStateManager.disableBlend();
      }
   }

   public static Box getFaceBoundingBox(Box box, Direction facing) {
      switch (facing) {
         case SOUTH:
            return new Box(box.minX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ);
         case NORTH:
            return new Box(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ);
         case EAST:
            return new Box(box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
         case WEST:
            return new Box(box.minX, box.minY, box.minZ, box.minX, box.maxY, box.maxZ);
         case UP:
            return new Box(box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ);
         case DOWN:
            return new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ);
         default:
            return null;
      }
   }

   public void renderBoundingBoxOverlay(Box box, int n) {
      if (this.blockFill.getValue()) {
         RenderUtil.setGlColor(n);
         RenderUtil.drawFilledBox(box);
      }

      if (this.lineWidth.getValue() > 0.0) {
         if (this.blackLine.getValue()) {
            GlStateManager.color4f(0.0F, 0.0F, 0.0F, 1.0F);
         } else {
            RenderUtil.setGlColorWithAlpha(n, 1.0F);
         }

         GL11.glLineWidth((float)this.lineWidth.getValue() / 2.0F);
         GL11.glEnable(2848);
         WorldRenderer.renderOutlineShape(box);
         GL11.glDisable(2848);
         GL11.glLineWidth(1.0F);
      }

      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderOverlayPass(Box box, int n, ShaderRenderPass shaderRenderPass) {
      this.renderBoundingBoxOverlay(box, this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n)));
   }
}
