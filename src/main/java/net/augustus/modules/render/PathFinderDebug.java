package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.utils.pathfinding.AStarPathFinder;
import net.augustus.utils.pathfinding.PathBlockPos;
import net.augustus.utils.pathfinding.PathNode;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class PathFinderDebug extends Module implements RenderListener, TickListener {
   private String lastStartPosKey = "";
   private java.util.ArrayList computedPath = new java.util.ArrayList();
   public java.util.ArrayList highlightedBlocks = new java.util.ArrayList();

   public PathFinderDebug() {
      super("PathFinderDebug", "WegSucherEntwicklungsHelfer", Color.WHITE, Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      if (!Augustus.getInstance().getModuleManager().freeCam.isToggled()) {
         Vec3d interpolatedPos = mc.player.getInterpolatedPos(1.0F);
         PathBlockPos pathBlockPos = new PathBlockPos(
            (int)Math.floor(interpolatedPos.x), (int)Math.floor(interpolatedPos.y), (int)Math.floor(interpolatedPos.z)
         );
         PathBlockPos pathBlockPos2 = new PathBlockPos(-170, 67, -91);
         String str = pathBlockPos.toKeyString();
         if (!this.lastStartPosKey.equals(str) && pathBlockPos.distanceTo(pathBlockPos2) < 500.0) {
            this.lastStartPosKey = str;
            boolean isToggled = Augustus.getInstance().getModuleManager().jesus.isToggled();
            boolean flag = isToggled && Augustus.getInstance().getModuleManager().jesus.mode.getSelectedValue().equalsIgnoreCase("dolphin");
            this.computedPath = new AStarPathFinder(pathBlockPos, pathBlockPos2, isToggled && !flag, flag, false).computePath(true, 50L);
         }
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      GlStateManager.pushMatrix();
      GlStateManager.translated(
         -mc.getEntityRenderDispatcher().getRenderPosX(), -mc.getEntityRenderDispatcher().getRenderPosY(), -mc.getEntityRenderDispatcher().getRenderPosZ()
      );
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glBegin(3);
      if (this.computedPath != null) {
         for (PathNode pathNode : (Iterable<PathNode>)(Iterable)this.computedPath) {
            GL11.glVertex3d(pathNode.getPos().x + 0.5, pathNode.getPos().y + 0.01, pathNode.getPos().z + 0.5);
         }
      }

      GL11.glEnd();
      GlStateManager.popMatrix();

      for (BlockPos pos : (Iterable<BlockPos>)(Iterable)this.highlightedBlocks) {
         int n = ColorUtil.packRgba(0, 0, 1, 25);
         float f2 = 0.3F;
         RenderUtil.drawBlockEspBox(pos, n, 0.3F, f2);
      }

      RenderUtil.end3DRender();
   }
}
