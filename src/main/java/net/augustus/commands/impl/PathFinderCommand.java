package net.augustus.commands.impl;

import fr.augustusfabric.added.BoxStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import java.util.ArrayList;
import java.util.Collections;
import net.augustus.Augustus;
import net.augustus.commands.Command;
import net.augustus.events.EventManager;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.render.RenderUtil;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.pathfinding.AStarPathFinder;
import net.augustus.utils.pathfinding.PathBlockPos;
import net.augustus.utils.pathfinding.PathNode;
import net.minecraft.unmapped.C_13231860;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;

public class PathFinderCommand extends Command implements RenderListener, UpdateListener, PacketListener {
   private boolean teleportingAlongPath;
   private float colorGreen;
   private float colorBlue;
   public AStarPathFinder pathFinder;
   private ArrayList<PathNode> pathNodes;
   private int currentNodeIndex;
   private boolean renderingEnabled;
   private float colorRed;

   private void unregisterListeners() {
      EventManager.getEventBus().unsubscribe(43, this);
      EventManager.getEventBus().unsubscribe(32, this);
      EventManager.getEventBus().unsubscribe(26, this);
   }

   private void registerListeners() {
      EventManager.getEventBus().subscribe(43, this);
      EventManager.getEventBus().subscribe(32, this);
      EventManager.getEventBus().subscribe(26, this);
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.pathNodes != null && !this.pathNodes.isEmpty()) {
         GL11.glPushMatrix();
         C_37925375.m_94088189();
         C_37925375.m_12614319(770, 771);
         GL11.glEnable(2848);
         C_37925375.m_21251773();
         C_37925375.m_52015173();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }

         C_37925375.m_96682108();
         C_37925375.m_94091499(false);
         GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
         C_37925375.m_64365553(this.colorRed, this.colorGreen, this.colorBlue, 1.0F);
         if (this.pathNodes != null) {
            GL11.glBegin(3);

            for (PathNode pathNode : this.pathNodes) {
               GL11.glVertex3d(pathNode.getPos().x + 0.5, pathNode.getPos().y + 0.01, pathNode.getPos().z + 0.5);
            }

            GL11.glEnd();

            for (PathNode pathNode2 : this.pathNodes) {
               RenderUtil.drawFilledBox(BoxStatics.fromCenter(pathNode2.getPos().toVec3().m_88858529(0.5, 0.01, 0.5), 0.1));
            }
         }

         GL11.glPopMatrix();
         C_37925375.m_94091499(true);
         C_37925375.m_15324905();
         C_37925375.m_33736929();
         if (Config.isShaderPackLoaded()) {
            Shaders.enableTexture2D();
         }

         C_37925375.m_62426402();
         C_37925375.m_72824863();
         C_37925375.m_12614319(770, 771);
         GL11.glDisable(2848);
      }
   }

   public PathFinderCommand() {
      super("pathfinder");
   }

   @Override
   public void commandAction(String[] args, String rawMessage) {
      if (args.length > 1) {
         if (args[1].equalsIgnoreCase("toggle")) {
            this.renderingEnabled = !this.renderingEnabled;
            if (this.renderingEnabled) {
               this.sendChat("Enabled pathrendering");
               this.registerListeners();
            } else {
               this.sendChat("Disabled pathrendering");
               this.unregisterListeners();
            }
         } else {
            if (args[1].equalsIgnoreCase("teleportalong")) {
               if (!this.teleportingAlongPath && this.pathNodes != null && this.pathNodes.size() > 0) {
                  this.teleportingAlongPath = true;
                  this.currentNodeIndex = 0;
                  if (!this.renderingEnabled) {
                     this.sendChat("Enabled pathrendering");
                     this.registerListeners();
                     this.renderingEnabled = true;
                  }

                  this.sendChat("Teleporting along path");
               } else {
                  this.teleportingAlongPath = false;
               }
            }

            if (args[1].equalsIgnoreCase("color")) {
               if (args.length > 4) {
                  int n = Integer.parseInt(args[2]);
                  int n2 = Integer.parseInt(args[3]);
                  int n3 = Integer.parseInt(args[4]);
                  n = C_45510667.m_42950628(n, 0, 255);
                  n2 = C_45510667.m_42950628(n2, 0, 255);
                  n3 = C_45510667.m_42950628(n3, 0, 255);
                  this.colorRed = n / 255.0F;
                  this.colorGreen = n2 / 255.0F;
                  this.colorBlue = n3 / 255.0F;
                  this.sendChat("Set color! (r=" + n + " g=" + n2 + " b=" + n3 + ")");
               }
            } else if (args.length > 3) {
               int n4 = 0;
               int n5 = 0;
               int n6 = 0;

               try {
                  if (args[1].equals("~")) {
                     n4 = (int)Math.floor(mc.f_28396371.f_78826675);
                  } else {
                     n4 = Integer.parseInt(args[1]);
                  }

                  if (args[2].equals("~")) {
                     n5 = (int)Math.floor(mc.f_28396371.f_31030949);
                  } else {
                     n5 = Integer.parseInt(args[2]);
                  }

                  if (args[3].equals("~")) {
                     n6 = (int)Math.floor(mc.f_28396371.f_97691941);
                  } else {
                     n6 = Integer.parseInt(args[3]);
                  }
               } catch (Throwable e) {
                  this.sendChat("Parsing failed");
                  return;
               }

               this.sendChat("Calculating a path to (x=" + n4 + " y=" + n5 + " z=" + n6 + ")");
               C_94584382 interpolatedPos = mc.m_67314413().getInterpolatedPos(1.0F);
               PathBlockPos pathBlockPos = new PathBlockPos(
                  (int)Math.floor(interpolatedPos.f_96140729), (int)Math.floor(interpolatedPos.f_95060918), (int)Math.floor(interpolatedPos.f_88390642)
               );
               PathBlockPos pathBlockPos2 = new PathBlockPos(n4, n5, n6);
               long currentTimeMs = System.currentTimeMillis();
               boolean isToggled = Augustus.getInstance().getModuleManager().jesus.isToggled();
               boolean flag = isToggled && Augustus.getInstance().getModuleManager().jesus.mode.getSelectedValue().equalsIgnoreCase("dolphin");
               AStarPathFinder aStarPathFinder = new AStarPathFinder(pathBlockPos, pathBlockPos2, isToggled && !flag, flag, false);
               aStarPathFinder.smoothPath = true;
               ArrayList<PathNode> list = aStarPathFinder.computePath(true, 10000L);
               long l3 = System.currentTimeMillis() - currentTimeMs;
               if (list == null) {
                  this.sendChat("Exceeded timelimit");
                  return;
               }

               if (list.isEmpty()) {
                  this.sendChat("No path was found");
                  return;
               }

               Collections.reverse(list);
               this.pathNodes = list;
               double d = 0.0;
               PathBlockPos pathBlockPos3 = null;

               for (PathNode pathNode : list) {
                  if (pathBlockPos3 != null) {
                     double distance = pathBlockPos3.distanceTo(pathNode.getPos());
                     d += distance;
                  }

                  pathBlockPos3 = pathNode.getPos();
               }

               String str11 = "Found a "
                  + MathStatisticsUtil.formatRounded(d, 2)
                  + " blocks long path! (cost="
                  + ((PathNode)list.get(list.size() - 1)).getGCost()
                  + ") (took "
                  + MathStatisticsUtil.formatRounded(l3 / 1000.0, 2)
                  + "s ("
                  + l3
                  + "ms))";
               this.sendChat(str11);
               if (!this.renderingEnabled) {
                  this.sendChat("Enabled pathrendering");
                  this.registerListeners();
                  this.renderingEnabled = true;
               }
            }
         }
      } else {
         this.sendChat(this.getCommand() + " [§2x§7] [§2y§7] [§2z§7]");
         this.sendChat(this.getCommand() + " [§ccolor§7] [§2r§7] [§2g§7] [§2b§7]");
         this.sendChat(this.getCommand() + " [§ctoggle§7]");
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof C_24866764) {
         C_24866764 packet = (C_24866764)event.getPacket();
         if (this.pathNodes != null && this.pathNodes.size() > 0 && this.currentNodeIndex < this.pathNodes.size() && this.teleportingAlongPath) {
            C_94584382 vec = new C_94584382(packet.m_08637855(), packet.m_74552989(), packet.m_29318203());
            double d = Double.MAX_VALUE;
            int n = 0;

            for (int i = 0; i < this.pathNodes.size(); i++) {
               double distance = ((PathNode)this.pathNodes.get(i)).getPos().toVec3().m_74339345(vec);
               if (d > distance) {
                  d = distance;
                  n = i;
               }
            }

            if (d > 10.0) {
               this.teleportingAlongPath = false;
               return;
            }

            this.currentNodeIndex = n;
         }
      }
   }

   @Override
   public void onPostUpdate() {
      if (this.pathNodes != null && !this.pathNodes.isEmpty() && this.currentNodeIndex < this.pathNodes.size() && this.teleportingAlongPath) {
         boolean flag = false;
         boolean flag2 = false;
         boolean flag3 = false;
         C_94584382 interpolatedPos = mc.f_28396371.getInterpolatedPos(1.0F);
         C_94584382 vec = new C_94584382(Math.floor(interpolatedPos.f_96140729), Math.floor(interpolatedPos.f_95060918), Math.floor(interpolatedPos.f_88390642))
            .m_88858529(0.5, 0.0, 0.5);
         C_94584382 vec2 = null;
         int n = 0;

         for (int i = this.currentNodeIndex; i < this.pathNodes.size(); i++) {
            PathNode pathNode = (PathNode)this.pathNodes.get(i);
            C_94584382 vec3 = pathNode.getPos().toVec3().m_88858529(0.5, 0.0, 0.5);
            if (mc.f_26407825.m_77852500(pathNode.getPos().toBlockPos()).m_41958956() instanceof C_13231860) {
               vec3 = vec3.m_88858529(0.0, 1.0, 0.0);
            }

            if (vec2 == null) {
               vec2 = vec3;
            }

            if (vec != null) {
               if (!flag) {
                  flag = vec.f_96140729 != vec3.f_96140729;
                  if (flag) {
                     n++;
                  }
               }

               if (!flag2) {
                  flag2 = vec.f_95060918 != vec3.f_95060918;
                  if (flag2) {
                     n++;
                  }
               }

               if (!flag3) {
                  flag3 = vec.f_88390642 != vec3.f_88390642;
                  if (flag3) {
                     n++;
                  }
               }

               if (n >= 2 || !(vec2.m_74339345(mc.f_28396371.getInterpolatedPos(1.0F)) <= 9.0)) {
                  break;
               }

               vec2 = vec3;
            }

            vec = vec3;
            this.currentNodeIndex = i + 1;
         }

         mc.f_28396371.m_70517412(vec2.f_96140729, vec2.f_95060918, vec2.f_88390642);
      } else {
         this.teleportingAlongPath = false;
      }
   }

   @Override
   public void helpMessage() {
      this.sendChat("§c" + this.getCommand() + " §7(calculates a path to a specified location)");
   }
}
