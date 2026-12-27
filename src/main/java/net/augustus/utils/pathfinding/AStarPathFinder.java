package net.augustus.utils.pathfinding;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import net.augustus.events.listeners.RenderListener;
import net.augustus.render.RenderUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.math.MathStatisticsUtil;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_28680650;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.lwjgl.opengl.GL11;

public class AStarPathFinder implements MC, RenderListener {
   public boolean allowDiagonals;
   public PathfinderResultRef groundCheckCached;
   public double fallDamagePenalty;
   public double maxFallDistance;
   public final boolean allowSwimming;
   public PathfinderResultRef groundCheckResult;
   private double borderMinX;
   public Long2ObjectOpenHashMap allNodes;
   public final PathBlockPos startPos;
   public double goalTolerance;
   private boolean chunkEmptyAbort;
   private PathfinderResultRef cachedChunk;
   public final boolean walkOnWater;
   public final PathBlockPos goalPos;
   private double borderMaxX;
   private double borderMinZ;
   public boolean avoidFallDamage;
   public boolean smoothPath;
   private double borderMaxZ;
   public final PriorityQueue openSet = new PriorityQueue();
   private ArrayList<Object[]> debugBoxes;
   public Long2ObjectOpenHashMap closedSet;
   private PathfinderResultRef parentChunkCache;
   private final boolean flyMode;
   public double closestHeuristic;
   private boolean useCachedChunk;

   private boolean hasSolidFloorAlongSegment(C_94584382 vec, C_94584382 vec2, int n) {
      if (n == 0) {
         return true;
      } else {
         for (int i = 0; i <= n; i++) {
            double d = (double)i / n;
            int n2 = C_45510667.m_80489169(MathStatisticsUtil.lerp(vec.f_96140729, vec2.f_96140729, d));
            int n3 = C_45510667.m_80489169(MathStatisticsUtil.lerp(vec.f_95060918, vec2.f_95060918, d)) - 1;
            int n4 = C_45510667.m_80489169(MathStatisticsUtil.lerp(vec.f_88390642, vec2.f_88390642, d));
            C_15815210 blockState2 = mc.f_26407825.getBlockState2(n2, n3, n4);
            boolean allowSwimming2 = this.allowSwimming;
            boolean walkOnWater2 = this.walkOnWater;
            if (!PathBlockValidator.isStandableBlock(mc.f_26407825, n2, n3, n4, walkOnWater2, allowSwimming2, blockState2)
               || blockState2.m_41958956() == C_53524147.f_37882916
               || blockState2.m_41958956() == C_53524147.f_53963839) {
               return false;
            }
         }

         return true;
      }
   }

   private void evaluateNeighbor(PathNode pathNode, int n, int n2, int n3, boolean flag) {
      if (n2 >= 0 && n2 <= 255 && !this.chunkEmptyAbort) {
         long l;
         PathNode pathNode2 = (PathNode)this.allNodes.get(l = packBlockKey(n, n2, n3));
         if (pathNode2 == null) {
            this.createAndQueueNode(pathNode, n, n2, n3, l, flag);
         } else {
            double d = pathNode.getGCost() + pathNode.getPos().distanceTo(n, n2, n3) / pathNode2.speedMultiplier;
            if (pathNode2.getParent() != null && pathNode2.getGCost() > d) {
               if (this.closedSet.containsKey(l)) {
                  return;
               }

               PathBlockPos pos = pathNode.getPos();
               PathBlockPos pathBlockPos;
               if (pathNode.getParent() != null) {
                  pathBlockPos = pathNode.getParent().getPos();
               } else {
                  pathBlockPos = null;
               }

               double d2;
               if ((d2 = this.evaluateMoveSpeed(n, n2, n3, pos, pathBlockPos, flag)) > 0.0
                  && pathNode2.getGCost() > pathNode.getGCost() + pathNode.getPos().distanceTo(n, n2, n3) / d2) {
                  pathNode2.setParent(pathNode);
                  pathNode2.setGCost(d);
                  pathNode2.speedMultiplier = d2;
                  if (this.openSet.remove(pathNode2)) {
                     this.openSet.add(pathNode2);
                  } else {
                     pathNode2.recalculated = true;
                     LinkedList<PathNode> list = new LinkedList();
                     collectSubtreeNodes(list, pathNode2);

                     for (PathNode pathNode3 : list) {
                        pathNode3.recalculateCost();
                     }

                     for (PathNode pathNode4 : list) {
                        if (this.openSet.remove(pathNode4)) {
                           this.openSet.add(pathNode4);
                        }

                        pathNode4.recalculated = false;
                     }

                     pathNode2.recalculated = false;
                  }
               }
            }
         }
      }
   }

   private static double lerp(double start, double end, double progress) {
      return start + (end - start) * progress;
   }

   private int findFurthestVisibleIndex(ArrayList list, C_94584382 vec, int n, boolean flag, boolean flag2) {
      C_94584382 vec2 = new C_94584382(vec.f_96140729 + 0.5, vec.f_95060918, vec.f_88390642 + 0.5);

      for (int n2 = n; n2 < list.size(); n2++) {
         C_94584382 vec3 = ((PathNode)list.get(n2)).getPos().toVec3();
         C_94584382 vec4 = vec3.m_88858529(0.5, 0.0, 0.5);
         if (vec4.f_95060918 != vec.f_95060918 || !this.hasSolidFloorAlongSegment(vec2, vec4, n2 - n) || this.isSegmentObstructed(vec, vec3)) {
            return n == n2 ? n : n2 - 1;
         }
      }

      return list.size() - 1;
   }

   public AStarPathFinder(PathBlockPos pathBlockPos, PathBlockPos pathBlockPos2, boolean flag, boolean flag2, boolean flag3) {
      this.allowDiagonals = true;
      this.closestHeuristic = Double.MAX_VALUE;
      this.goalTolerance = 1.0;
      this.debugBoxes = new ArrayList();
      this.smoothPath = false;
      this.avoidFallDamage = false;
      this.fallDamagePenalty = 0.1;
      this.maxFallDistance = Double.POSITIVE_INFINITY;
      this.cachedChunk = new PathfinderResultRef(null);
      this.parentChunkCache = new PathfinderResultRef(null);
      this.useCachedChunk = false;
      this.borderMinX = -3.0E7;
      this.borderMaxX = 3.0E7;
      this.borderMinZ = -3.0E7;
      this.borderMaxZ = 3.0E7;
      this.groundCheckResult = new PathfinderResultRef(false);
      this.groundCheckCached = new PathfinderResultRef(false);
      this.chunkEmptyAbort = false;
      C_81592558 block = mc.f_26407825.getBlockState2(pathBlockPos.x, pathBlockPos.y, pathBlockPos.z).m_41958956();
      if (block != C_53524147.f_29789050 && block.hasCollisionBox()) {
         pathBlockPos = new PathBlockPos(pathBlockPos.x, pathBlockPos.y + 1, pathBlockPos.z);
      }

      if (mc.f_26407825.getBlockState2(pathBlockPos2.x, pathBlockPos2.y, pathBlockPos2.z).m_41958956().hasCollisionBox()) {
         pathBlockPos2 = new PathBlockPos(pathBlockPos2.x, pathBlockPos2.y + 1, pathBlockPos2.z);
      }

      if (mc.f_26407825.m_03846112() != null) {
         C_28680650 worldBorder = mc.f_26407825.m_03846112();
         this.borderMinX = worldBorder.m_73344432();
         this.borderMinZ = worldBorder.m_74339605();
         this.borderMaxX = worldBorder.m_74577425();
         this.borderMaxZ = worldBorder.m_97514039();
      }

      this.allNodes = new Long2ObjectOpenHashMap();
      this.closedSet = new Long2ObjectOpenHashMap(Math.min(10, (int)pathBlockPos.distanceTo(pathBlockPos2)));
      this.startPos = pathBlockPos;
      this.goalPos = pathBlockPos2;
      this.walkOnWater = flag;
      this.allowSwimming = flag2;
      this.flyMode = flag3;
   }

   @Override
   public void onRender3D(float partialTicks) {
      GL11.glPushMatrix();
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      GL11.glEnable(2848);
      C_37925375.m_52015173();
      C_37925375.m_34926523();
      if (Config.isShaderPackLoaded()) {
         Shaders.disableTexture2D();
      }

      C_37925375.m_96682108();
      C_37925375.m_04437956();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 0.7F);
      GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());

      for (Object[] array : this.debugBoxes) {
         C_82690114 box = (C_82690114)array[0];
         if (!(
            (box.f_87518512 - mc.f_28396371.f_78826675) * (box.f_87518512 - mc.f_28396371.f_78826675)
                  + (box.f_85940458 - mc.f_28396371.f_97691941) * (box.f_85940458 - mc.f_28396371.f_97691941)
               > 625.0
         )) {
            PathBlockPos pathBlockPos = (PathBlockPos)array[1];
            if (pathBlockPos != null) {
               C_37925375.m_64365553(1.0F, 0.0F, 0.0F, 0.7F);
               GL11.glLineWidth(3.0F);
               GL11.glBegin(3);
               GL11.glVertex3d((box.f_87518512 + box.f_89130367) / 2.0, (box.f_80314167 + box.f_98553650) / 2.0, (box.f_85940458 + box.f_24562106) / 2.0);
               GL11.glVertex3d(pathBlockPos.x + 0.5, pathBlockPos.y + 0.5, pathBlockPos.z + 0.5);
               GL11.glEnd();
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 0.7F);
               GL11.glLineWidth(1.0F);
            }

            RenderUtil.drawOutlinedBoundingBox(box);
         }
      }

      RenderUtil.end3DRender();
      C_37925375.m_65692258();
      RenderUtil.setGlColor(-1);
      GL11.glPopMatrix();
   }

   private static void collectSubtreeNodes(List list, PathNode pathNode) {
      list.add(pathNode);

      for (PathNode pathNode2 : pathNode.getChildren()) {
         collectSubtreeNodes(list, pathNode2);
      }
   }

   public ArrayList simplifyPath(ArrayList list, boolean flag, boolean flag2) {
      if (list.isEmpty()) {
         return list;
      } else {
         ArrayList list2 = new ArrayList();
         PathBlockPos pos = ((PathNode)list.get(0)).getPos();
         C_94584382 vec = pos.toVec3();
         list2.add(list.get(0));
         int n = 1;

         while (list.size() > n + 1) {
            n = this.findFurthestVisibleIndex(list, vec, n + 1, flag, flag2);
            pos = ((PathNode)list.get(n)).getPos();
            vec = pos.toVec3();
            list2.add(list.get(n));
         }

         return list2;
      }
   }

   public boolean isSegmentObstructed(C_94584382 vec, C_94584382 vec2) {
      C_94584382[][] vecsArr = new C_94584382[6][];
      C_94584382 vec3 = vec2.m_70240096(vec).crossProduct(0.0, 1.0, 0.0).m_46481716().scale(0.6);
      vecsArr[0] = new C_94584382[]{vec, vec2};
      vecsArr[1] = new C_94584382[]{vec.m_88858529(0.0, 1.5, 0.0), vec2.m_88858529(0.0, 1.5, 0.0)};
      vecsArr[2] = new C_94584382[]{vecsArr[0][0].m_88217972(vec3), vecsArr[0][1].m_88217972(vec3)};
      vecsArr[3] = new C_94584382[]{vecsArr[1][0].m_88217972(vec3), vecsArr[1][1].m_88217972(vec3)};
      vecsArr[4] = new C_94584382[]{vecsArr[0][0].m_70240096(vec3), vecsArr[0][1].m_70240096(vec3)};
      vecsArr[5] = new C_94584382[]{vecsArr[1][0].m_70240096(vec3), vecsArr[1][1].m_70240096(vec3)};

      for (C_94584382[] vecs : vecsArr) {
         C_94584382 vec4 = vecs[0];
         C_94584382 vec5 = vecs[1];
         C_24654288 hit = mc.f_26407825
            .rayTraceBlocksCustom(
               vec4.f_96140729 + 0.5, vec4.f_95060918, vec4.f_88390642 + 0.5, vec5.f_96140729 + 0.5, vec5.f_95060918, vec5.f_88390642 + 0.5, false, true, false
            );
         if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
            return true;
         }

         hit = mc.f_26407825
            .rayTraceBlocksCustom(
               vec4.f_96140729 + 0.5,
               vec4.f_95060918,
               vec4.f_88390642 + 0.5,
               vec5.f_96140729 + 0.5,
               vec5.f_95060918,
               vec5.f_88390642 + 0.5,
               true,
               false,
               false,
               true
            );
         if (hit != null && hit.f_92820457 == C_25850426.f_13890456) {
            C_15815210 blockState = mc.f_26407825.m_77852500(hit.m_76126067());
            if (blockState.m_41958956() == C_53524147.f_45012908 || blockState.m_41958956() instanceof C_13709197) {
               return true;
            }
         }
      }

      return false;
   }

   public static long packBlockKey(int n, int n2, int n3) {
      return n + 30000000L & 67108863L | (n2 & 255L) << 26 | (n3 + 30000000L & 67108863L) << 34;
   }

   public void expandNode(PathNode pathNode) {
      this.closedSet.put(pathNode.packedKey, pathNode);
      if ((pathNode.getPos().x & 15) != 15 && (pathNode.getPos().x & 15) != 0 && (pathNode.getPos().z & 15) != 15 && (pathNode.getPos().z & 15) != 0) {
         this.cachedChunk.value = null;
         this.useCachedChunk = true;
      } else {
         this.useCachedChunk = false;
         this.cachedChunk.value = null;
      }

      this.chunkEmptyAbort = false;
      this.parentChunkCache.value = null;
      int n = pathNode.getPos().x;
      int n2 = pathNode.getPos().y;
      int n3 = pathNode.getPos().z;
      this.evaluateCardinalNeighbor(pathNode, n, n2, n3 + 1);
      this.evaluateCardinalNeighbor(pathNode, n, n2, n3 - 1);
      this.evaluateCardinalNeighbor(pathNode, n + 1, n2, n3);
      this.evaluateCardinalNeighbor(pathNode, n - 1, n2, n3);
      if (this.allowDiagonals) {
         int n8 = n + 1;
         int n9 = n3 + 1;
         this.evaluateNeighbor(pathNode, n8, n2, n9, true);
         n8 = n + 1;
         n9 = n3 - 1;
         this.evaluateNeighbor(pathNode, n8, n2, n9, true);
         n8 = n - 1;
         n9 = n3 + 1;
         this.evaluateNeighbor(pathNode, n8, n2, n9, true);
         n8 = n - 1;
         n9 = n3 - 1;
         this.evaluateNeighbor(pathNode, n8, n2, n9, true);
      }

      this.useCachedChunk = true;
      this.evaluateCardinalNeighbor(pathNode, n, n2 + 1, n3);
      this.evaluateCardinalNeighbor(pathNode, n, n2 - 1, n3);
   }

   private void evaluateCardinalNeighbor(PathNode pathNode, int n, int n2, int n3) {
      this.evaluateNeighbor(pathNode, n, n2, n3, false);
   }

   public ArrayList reconstructPath(PathNode pathNode) {
      ArrayList list = new ArrayList();
      list.add(pathNode);

      for (PathNode i = pathNode.getParent(); i != null; i = i.getParent()) {
         list.add(i);
      }

      return list;
   }

   private static C_82690114 createPlayerBoundingBox(C_94584382 vec) {
      float f = 0.3F;
      return new C_82690114(vec.f_96140729 - f, vec.f_95060918 - 0.1F, vec.f_88390642 - f, vec.f_96140729 + f, vec.f_95060918 + 1.8F, vec.f_88390642 + f);
   }

   public ArrayList computePath(boolean flag, long l) {
      if (!mc.f_26407825.m_12753876(this.goalPos.x >> 4, this.goalPos.z >> 4, false)) {
         return new ArrayList();
      } else {
         long currentTimeMs = System.currentTimeMillis();
         int n = this.startPos.x;
         int n2 = this.startPos.y;
         int n3 = this.startPos.z;
         long l3 = packBlockKey(this.startPos.x, this.startPos.y, this.startPos.z);
         this.createAndQueueNode((PathNode)null, n, n2, n3, l3, false);

         while (!flag || System.currentTimeMillis() - currentTimeMs <= l) {
            if (this.openSet.isEmpty()) {
               return new ArrayList();
            }

            PathNode pathNode = (PathNode)this.openSet.poll();
            if (this.closestHeuristic > pathNode.getHCost()) {
               this.closestHeuristic = pathNode.getHCost();
            }

            if (pathNode.getHCost() < this.goalTolerance) {
               ArrayList list = this.reconstructPath(pathNode);
               if (this.smoothPath) {
                  boolean walkOnWater2 = this.walkOnWater;
                  list = this.simplifyPath(list, this.allowSwimming, walkOnWater2);
               }

               return list;
            }

            this.expandNode(pathNode);
         }

         return null;
      }
   }

   private double getBlockTopY(C_15815210 state, int n, int n2, int n3) {
      state.m_41958956().setBlockBoundsBasedOnState(mc.f_26407825, n, n2, n3);
      return state.m_41958956().m_34246495();
   }

   private boolean isWithinWorldBorder(int n, int n2) {
      return mc.f_26407825.m_03846112() == null ? true : this.borderMinX <= n && this.borderMaxX >= n && this.borderMinZ <= n2 && this.borderMaxZ >= n2;
   }

   private double evaluateMoveSpeed(int n, int n2, int n3, PathBlockPos pathBlockPos, PathBlockPos pathBlockPos2, boolean flag) {
      if (!this.isWithinWorldBorder(n, n3)) {
         return -1.0;
      } else {
         int n4 = Integer.MAX_VALUE;
         int n5 = 0;
         int n6 = 0;
         double d = 1.0;
         if (pathBlockPos != null) {
            n4 = pathBlockPos.x;
            n5 = pathBlockPos.y;
            n6 = pathBlockPos.z;
         }

         C_14917579 chunk;
         if (this.useCachedChunk) {
            chunk = (C_14917579)this.cachedChunk.value;
            if (chunk == null) {
               this.cachedChunk.value = chunk = mc.f_26407825.getChunkFromBlockCoords(n, n3);
               if (chunk.m_44951106()) {
                  this.chunkEmptyAbort = true;
                  return -1.0;
               }
            }
         } else {
            chunk = mc.f_26407825.getChunkFromBlockCoords(n, n3);
            if (chunk.m_44951106()) {
               return -1.0;
            }
         }

         C_15815210 blockState = chunk.getBlockState(n, n2, n3);
         if (blockState.m_41958956() == C_53524147.f_29789050) {
            if (pathBlockPos == null || n == n4 && n3 == n6) {
               return pathBlockPos2 == null
                     || pathBlockPos2.y == n2
                     || chunk.getBlockState(n4, n5, n6).m_41958956() == C_53524147.f_29789050
                     || chunk.getBlockState(pathBlockPos2.x, pathBlockPos2.y, pathBlockPos2.z).m_41958956() != C_53524147.f_29789050
                        && chunk.getBlockState(pathBlockPos2.x, pathBlockPos2.y - 1, pathBlockPos2.z).m_41958956() != C_53524147.f_29789050
                  ? 0.36
                  : -1.0;
            }

            C_93816630 vec = new C_93816630(n4 - n, 0, n6 - n3);
            if (((C_28786548)blockState.m_55588988(C_22534799.f_29282944)).m_50026159().compareTo(vec) == 0) {
               return d;
            }
         }

         if (!this.flyMode) {
            boolean flag2 = false;
            if (PathBlockValidator.isWater(blockState.m_41958956())) {
               flag2 = true;
               d = 0.4;
            } else if (PathBlockValidator.isLava(blockState.m_41958956())) {
               d *= 0.001;
               flag2 = true;
            }

            if (pathBlockPos == null) {
               return d;
            } else {
               this.groundCheckCached.value = false;
               boolean allowSwimming2 = this.allowSwimming;
               boolean walkOnWater2 = this.walkOnWater;
               PathfinderResultRef groundCheckCached2 = this.groundCheckCached;
               PathfinderResultRef groundCheckResult2 = this.groundCheckResult;
               if (!PathBlockValidator.canStandAt(
                  mc.f_26407825, n, n2, n3, blockState, chunk, groundCheckResult2, groundCheckCached2, n4, n5, n6, walkOnWater2, allowSwimming2, flag
               )) {
                  return -1.0;
               } else {
                  boolean flag3 = false;
                  if (blockState.m_41958956() == C_53524147.f_45012908 || chunk.getBlockState(n, n2 + 1, n3).m_41958956() == C_53524147.f_45012908) {
                     d *= 0.11;
                     flag3 = true;
                  }

                  if (n2 < n5) {
                     if (!flag2) {
                        boolean allowSwimming3 = this.allowSwimming;
                        boolean walkOnWater3 = this.walkOnWater;
                        if (PathBlockValidator.isStandableBlock(mc.f_26407825, n, n2, n3, walkOnWater3, allowSwimming3, blockState)) {
                           return -1.0;
                        }
                     }

                     return d;
                  } else {
                     C_15815210 blockState2 = chunk.getBlockState(n, n2 - 1, n3);
                     if (!flag && blockState2.m_41958956() == C_53524147.f_29789050) {
                        return d;
                     } else {
                        if (blockState2.m_41958956() == C_53524147.f_53963839) {
                           d *= 0.27;
                        }

                        if (blockState2.m_41958956() == C_53524147.f_37882916) {
                           d *= 0.5;
                        }

                        if (blockState2.m_41958956() == C_53524147.f_48033448) {
                           d *= 0.9;
                        }

                        boolean flag4 = n2 > n5;
                        boolean flag5 = pathBlockPos2 != null && n5 > pathBlockPos2.y;
                        if (flag4 && chunk.getBlockState(n, n2 + 1, n3).m_41958956().hasCollisionBox()) {
                           return -1.0;
                        } else if (flag4 && flag3) {
                           return -1.0;
                        } else if (!flag4
                           || !flag5
                           || chunk.getBlockState(n, n2 - 2, n3).m_41958956() == C_53524147.f_29789050
                           || flag2 && PathBlockValidator.isWater(blockState2.m_41958956())) {
                           if (flag4) {
                              d = 0.8;
                           }

                           C_14917579 value2 = (C_14917579)this.parentChunkCache.value;
                           if (value2 == null) {
                              value2 = (C_14917579)(this.parentChunkCache.value = mc.f_26407825.getChunkFromBlockCoords(n4, n6));
                           }

                           C_15815210 state2 = null;
                           C_15815210 state = value2.getBlockState(n4, n5 - 1, n6);
                           boolean flag6 = false;
                           int n7 = n5 - 1;
                           boolean allowSwimming4 = this.allowSwimming;
                           boolean walkOnWater4 = this.walkOnWater;
                           if (!PathBlockValidator.isStandableBlock(mc.f_26407825, n4, n7, n6, walkOnWater4, allowSwimming4, state)) {
                              n7 = n2 - 1;
                              if (!PathBlockValidator.isStandableBlock(mc.f_26407825, n, n7, n3, this.walkOnWater, this.allowSwimming, blockState2)) {
                                 return -1.0;
                              }

                              boolean skipStepDownCheck = false;
                              boolean prevBlockStandable = pathBlockPos2 == null
                                 || PathBlockValidator.isStandableBlock(
                                    mc.f_26407825,
                                    pathBlockPos2.x,
                                    pathBlockPos2.y - 1,
                                    pathBlockPos2.z,
                                    this.walkOnWater,
                                    this.allowSwimming,
                                    state2 = mc.f_26407825.getBlockState2(pathBlockPos2.x, pathBlockPos2.y - 1, pathBlockPos2.z)
                                 );
                              if (prevBlockStandable && flag5) {
                                 double d2 = n2 + this.getBlockTopY(blockState2, n, n2 - 1, n3);
                                 double d3 = pathBlockPos2.y + this.getBlockTopY(state2, pathBlockPos2.x, pathBlockPos2.y - 1, pathBlockPos2.z);
                                 if (d2 - d3 <= 1.0) {
                                    skipStepDownCheck = true;
                                 }
                              }

                              if (!skipStepDownCheck) {
                                 boolean flag9 = false;
                                 if (!flag && !flag4) {
                                    C_15815210 state4 = value2.getBlockState(n4, n5 - 2, n6);
                                    if (PathBlockValidator.isStandableBlock(mc.f_26407825, n4, n5 - 2, n6, this.walkOnWater, this.allowSwimming, state4)
                                       && this.getBlockTopY(state4, n4, n5 - 2, n6) >= 1.0
                                       && state.m_41958956() != C_53524147.f_45012908
                                       && state.m_41958956().m_80029306() != C_89604096.f_70482856) {
                                       flag9 = true;
                                    }
                                 }

                                 flag6 = flag9;
                                 if (!flag9) {
                                    return -1.0;
                                 }
                              }
                           }

                           if (n5 == n2 && (this.avoidFallDamage || this.maxFallDistance < 255.0)) {
                              int n22 = (int)Math.max((double)(n2 + 1), Math.min(255.0, this.maxFallDistance));
                              int n23 = 0;

                              for (int i = 0; i < n22; i++) {
                                 C_15815210 blockState3 = chunk.getBlockState(n, n2 - i, n3);
                                 C_81592558 block = blockState3.m_41958956();
                                 if (PathBlockValidator.isWater(block) || block == C_53524147.f_45012908 || block == C_53524147.f_53963839) {
                                    break;
                                 }

                                 n7 = n2 - i;
                                 boolean allowSwimming8 = this.allowSwimming;
                                 boolean walkOnWater8 = this.walkOnWater;
                                 if (PathBlockValidator.isStandableBlock(mc.f_26407825, n, n7, n3, walkOnWater8, allowSwimming8, blockState3)) {
                                    n23 = i;
                                    break;
                                 }
                              }

                              if (n23 > this.maxFallDistance) {
                                 return -1.0;
                              }

                              C_30281404 activePotionEffect = mc.f_28396371.m_71815087(C_26934808.f_92758341);
                              int n25 = 0;
                              if (activePotionEffect != null) {
                                 n25 = activePotionEffect.m_93377630() + 1;
                              }

                              if (n23 - 4.07 - n25 > 0.0) {
                                 d = this.fallDamagePenalty / C_45510667.m_78771816(n23 - 4.07 - n25);
                              }
                           }

                           if (flag6) {
                              d *= 0.25;
                           }

                           if (flag) {
                              boolean allowSwimming9 = this.allowSwimming;
                              boolean walkOnWater9 = this.walkOnWater;
                              PathfinderResultRef groundCheckCached3 = this.groundCheckCached;
                              boolean isStandingGroundCached = isStandingGroundCached(
                                 this.groundCheckResult, groundCheckCached3, n4, n5, n6, walkOnWater9, allowSwimming9, state
                              );
                              C_34399650 theWorld3 = mc.f_26407825;
                              int n26 = C_45510667.m_44742066(pathBlockPos.x + (n - pathBlockPos.x));
                              n7 = C_45510667.m_44742066(pathBlockPos.y);
                              int n27 = C_45510667.m_44742066(pathBlockPos.z);
                              boolean flag12 = !flag2;
                              boolean flag13 = true;
                              boolean walkOnWater10 = this.walkOnWater;
                              if (PathBlockValidator.canPassThroughCorner(
                                 theWorld3, n26, n7, n27, n4, n5, n6, isStandingGroundCached, walkOnWater10, flag13, flag12
                              )) {
                                 theWorld3 = mc.f_26407825;
                                 int n31 = C_45510667.m_44742066(pathBlockPos.x);
                                 n7 = C_45510667.m_44742066(pathBlockPos.y);
                                 n27 = C_45510667.m_44742066(pathBlockPos.z + (n3 - pathBlockPos.z));
                                 flag12 = !flag2;
                                 flag13 = true;
                                 walkOnWater10 = this.walkOnWater;
                                 if (PathBlockValidator.canPassThroughCorner(
                                    theWorld3, n31, n7, n27, n4, n5, n6, isStandingGroundCached, walkOnWater10, flag13, flag12
                                 )) {
                                    return d;
                                 }
                              }

                              return -1.0;
                           } else {
                              return d;
                           }
                        } else {
                           return -1.0;
                        }
                     }
                  }
               }
            }
         } else {
            return !blockState.m_41958956().hasCollisionBox() && !chunk.getBlockState(n, n2 + 1, n3).m_41958956().hasCollisionBox() ? 1.0 : -1.0;
         }
      }
   }

   public static boolean isStandingGroundCached(
      PathfinderResultRef pathfinderResultRef, PathfinderResultRef pathfinderResultRef2, int n, int n2, int n3, boolean flag, boolean flag2, C_15815210 state
   ) {
      if ((Boolean)pathfinderResultRef2.value) {
         return (Boolean)pathfinderResultRef.value;
      } else {
         int n5 = n2 - 1;
         pathfinderResultRef.value = PathBlockValidator.isStandableBlock(mc.f_26407825, n, n5, n3, flag, flag2, state);
         pathfinderResultRef2.value = true;
         return (Boolean)pathfinderResultRef.value;
      }
   }

   public PathNode createAndQueueNode(PathNode pathNode, int n, int n2, int n3, long l, boolean flag) {
      if (this.closedSet.containsKey(l)) {
         return null;
      } else {
         PathBlockPos pathBlockPos = null;
         if (pathNode != null) {
            pathBlockPos = pathNode.getPos();
         }

         double d = this.evaluateMoveSpeed(
            n, n2, n3, pathBlockPos, pathNode != null && pathNode.getParent() != null ? pathNode.getParent().getPos() : null, flag
         );
         if (d == -1.0) {
            return null;
         } else {
            double d2 = 0.0;
            if (pathNode != null) {
               d2 = pathNode.getGCost() + pathNode.getPos().distanceTo(n, n2, n3) / d;
            }

            PathNode pathNode2 = new PathNode(pathNode, new PathBlockPos(n, n2, n3), d2, this.goalPos.distanceTo(n, n2, n3), l);
            pathNode2.speedMultiplier = d;
            if (pathNode != null) {
               pathNode.getChildren().add(pathNode2);
            }

            this.allNodes.put(l, pathNode2);
            this.openSet.add(pathNode2);
            return pathNode2;
         }
      }
   }
}
