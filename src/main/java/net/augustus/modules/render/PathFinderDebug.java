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
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;

public class PathFinderDebug extends Module implements RenderListener, TickListener {
   private String lastStartPosKey = "";
   private java.util.ArrayList<PathNode> computedPath = new java.util.ArrayList();
   public java.util.ArrayList<C_32594356> highlightedBlocks = new java.util.ArrayList();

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
         C_94584382 interpolatedPos = mc.f_28396371.getInterpolatedPos(1.0F);
         PathBlockPos pathBlockPos = new PathBlockPos(
            (int)Math.floor(interpolatedPos.f_96140729), (int)Math.floor(interpolatedPos.f_95060918), (int)Math.floor(interpolatedPos.f_88390642)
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
      C_37925375.m_55305366();
      C_37925375.m_89474766(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glBegin(3);
      if (this.computedPath != null) {
         for (PathNode pathNode : this.computedPath) {
            GL11.glVertex3d(pathNode.getPos().x + 0.5, pathNode.getPos().y + 0.01, pathNode.getPos().z + 0.5);
         }
      }

      GL11.glEnd();
      C_37925375.m_23590488();

      for (C_32594356 pos : this.highlightedBlocks) {
         int n = ColorUtil.packRgba(0, 0, 1, 25);
         float f2 = 0.3F;
         RenderUtil.drawBlockEspBox(pos, n, 0.3F, f2);
      }

      RenderUtil.end3DRender();
   }
}
