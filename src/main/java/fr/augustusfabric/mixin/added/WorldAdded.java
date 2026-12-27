package fr.augustusfabric.mixin.added;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.DisconnectListener;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28680650;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_92766678;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_64041439.class)
public abstract class WorldAdded extends C_64041439 {
   protected WorldAdded() {
      super((net.minecraft.unmapped.C_08489468)null, (net.minecraft.unmapped.C_64676926)null, (net.minecraft.unmapped.C_90532916)null, (net.minecraft.unmapped.C_27154081)null, false);
   }

   public float getBlockDensity(double d, double d2, double d3, C_82690114 box) {
      double d4 = 1.0 / ((box.f_89130367 - box.f_87518512) * 2.0 + 1.0);
      double d5 = 1.0 / ((box.f_98553650 - box.f_80314167) * 2.0 + 1.0);
      double d6 = 1.0 / ((box.f_24562106 - box.f_85940458) * 2.0 + 1.0);
      double d7 = (1.0 - Math.floor(1.0 / d4) * d4) / 2.0;
      double d8 = (1.0 - Math.floor(1.0 / d6) * d6) / 2.0;
      if (d4 >= 0.0 && d5 >= 0.0 && d6 >= 0.0) {
         int n = 0;
         int n2 = 0;

         for (float i = 0.0F; i <= 1.0F; i = (float)(i + d4)) {
            for (float j = 0.0F; j <= 1.0F; j = (float)(j + d5)) {
               for (float k = 0.0F; k <= 1.0F; k = (float)(k + d6)) {
                  double d9 = box.f_87518512 + (box.f_89130367 - box.f_87518512) * i;
                  double d10 = box.f_80314167 + (box.f_98553650 - box.f_80314167) * j;
                  double d11 = box.f_85940458 + (box.f_24562106 - box.f_85940458) * k;
                  if (this.rayTraceBlocks(d9 + d7, d10, d11 + d8, d, d2, d3) == null) {
                     n++;
                  }

                  n2++;
               }
            }
         }

         return (float)n / n2;
      } else {
         return 0.0F;
      }
   }

   public C_15815210 getBlockState(double d, double d2, double d3) {
      int n = C_45510667.m_80489169(d);
      int n2 = C_45510667.m_80489169(d2);
      int n3 = C_45510667.m_80489169(d3);
      return this.getChunkFromBlockCoords(n, n3).getBlockState(n, n2, n3);
   }

   public C_15815210 getBlockState2(int n, int n2, int n3) {
      return this.getChunkFromBlockCoords(n, n3).getBlockState(n, n2, n3);
   }

   public C_15815210 getBlockStateFromChunk(C_14917579 chunk, int n, int n2, int n3) {
      return chunk.getBlockState(n, n2, n3);
   }

   public C_14917579 getChunkFromBlockCoords(int n, int n2) {
      return this.m_27928573(n >> 4, n2 >> 4);
   }

   public List<C_82690114> getCollidingBoundingBoxesCapped(C_42232651 entity, C_82690114 box) {
      ArrayList list = Lists.newArrayList();
      int n = C_45510667.m_80489169(box.f_87518512);
      int n2 = C_45510667.m_80489169(box.f_89130367 + 1.0);
      int n3 = C_45510667.m_80489169(box.f_80314167);
      int n4 = C_45510667.m_80489169(box.f_98553650 + 1.0);
      int n5 = C_45510667.m_80489169(box.f_85940458);
      int n6 = C_45510667.m_80489169(box.f_24562106 + 1.0);
      C_28680650 worldBorder2 = this.m_03846112();
      boolean isOutsideBorder = entity.m_96714220();
      boolean isInsideBorder = this.m_36949161(worldBorder2, entity);
      C_15815210 defaultState = C_53524147.f_55862445.m_52891069();
      C_55814880 pos = new C_55814880();
      int n7 = 8000;

      for (int i = n; i < n2; i++) {
         for (int j = n5; j < n6; j++) {
            if (this.m_09893682(pos.m_53471696(i, 64, j))) {
               for (int k = n3 - 1; k < n4; k++) {
                  pos.m_53471696(i, k, j);
                  if (isOutsideBorder && isInsideBorder) {
                     entity.m_29585748(false);
                  } else if (!isOutsideBorder && !isInsideBorder) {
                     entity.m_29585748(true);
                  }

                  C_15815210 state = defaultState;
                  if (worldBorder2.m_17500029(pos) || !isInsideBorder) {
                     state = this.m_77852500(pos);
                  }

                  state.m_41958956().m_64404227(this, pos, state, box, list, entity);
                  if (--n7 == 0) {
                     return list;
                  }
               }
            }
         }
      }

      double d = 0.25;
      List list2 = this.m_31939869(entity, box.m_76425512(d, d, d));

      for (int m = 0; m < list2.size(); m++) {
         if (entity.f_31600557 != list2 && entity.f_03824457 != list2) {
            C_82690114 collisionBoundingBox = ((C_42232651)list2.get(m)).m_23077971();
            if (collisionBoundingBox != null && collisionBoundingBox.m_39770760(box)) {
               list.add(collisionBoundingBox);
            }

            collisionBoundingBox = entity.m_43890209((C_42232651)list2.get(m));
            if (collisionBoundingBox != null && collisionBoundingBox.m_39770760(box)) {
               list.add(collisionBoundingBox);
            }
         }
      }

      return list;
   }

   public int getPrecipitationHeightY(int n, int n2) {
      return this.getChunkFromBlockCoords(n, n2).getPrecipitationHeightY(n, n2);
   }

   public boolean isAirBlock(int n, int n2, int n3) {
      return this.getBlockState2(n, n2, n3).m_41958956().m_80029306() == C_89604096.f_74758574;
   }

   public C_24654288 rayTraceBlocks(double d, double d2, double d3, double d4, double d5, double d6) {
      return this.rayTraceBlocks(d, d2, d3, d4, d5, d6, false, false, false);
   }

   public C_24654288 rayTraceBlocks(double d, double d2, double d3, double d4, double d5, double d6, boolean flag) {
      return this.rayTraceBlocks(d, d2, d3, d4, d5, d6, flag, false, false);
   }

   public C_24654288 rayTraceBlocks(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, boolean flag3) {
      if (Double.isNaN(d) || Double.isNaN(d2) || Double.isNaN(d3)) {
         return null;
      } else if (!Double.isNaN(d4) && !Double.isNaN(d5) && !Double.isNaN(d6)) {
         int n = C_45510667.m_80489169(d4);
         int n2 = C_45510667.m_80489169(d5);
         int n3 = C_45510667.m_80489169(d6);
         int n4 = C_45510667.m_80489169(d);
         int n5 = C_45510667.m_80489169(d2);
         int n6 = C_45510667.m_80489169(d3);
         C_15815210 blockState2 = this.getBlockState2(n4, n5, n6);
         C_81592558 block = blockState2.m_41958956();
         if ((!flag2 || block.getCollisionBoundingBox(this, blockState2, n4, n5, n6) != null) && block.m_73649196(blockState2, flag)) {
            C_24654288 hit = block.collisionRayTrace(this, n4, n5, n6, d, d2, d5, d6, d3, d4);
            if (hit != null) {
               return hit;
            }
         }

         C_24654288 hit2 = null;
         int n7 = 200;

         while (n7-- >= 0) {
            if (Double.isNaN(d) || Double.isNaN(d2) || Double.isNaN(d3)) {
               return null;
            }

            if (n4 == n && n5 == n2 && n6 == n3) {
               return flag3 ? hit2 : null;
            }

            boolean flag4 = true;
            boolean flag5 = true;
            boolean flag6 = true;
            double d7 = 999.0;
            double d8 = 999.0;
            double d9 = 999.0;
            if (n > n4) {
               d7 = n4 + 1.0;
            } else if (n < n4) {
               d7 = n4 + 0.0;
            } else {
               flag4 = false;
            }

            if (n2 > n5) {
               d8 = n5 + 1.0;
            } else if (n2 < n5) {
               d8 = n5 + 0.0;
            } else {
               flag5 = false;
            }

            if (n3 > n6) {
               d9 = n6 + 1.0;
            } else if (n3 < n6) {
               d9 = n6 + 0.0;
            } else {
               flag6 = false;
            }

            double d10 = 999.0;
            double d11 = 999.0;
            double d12 = 999.0;
            double d13 = d4 - d;
            double d14 = d5 - d2;
            double d15 = d6 - d3;
            if (flag4) {
               d10 = (d7 - d) / d13;
            }

            if (flag5) {
               d11 = (d8 - d2) / d14;
            }

            if (flag6) {
               d12 = (d9 - d3) / d15;
            }

            if (d10 == -0.0) {
               d10 = -1.0E-4;
            }

            if (d11 == -0.0) {
               d11 = -1.0E-4;
            }

            if (d12 == -0.0) {
               d12 = -1.0E-4;
            }

            C_28786548 facing;
            if (d10 < d11 && d10 < d12) {
               facing = n > n4 ? C_28786548.f_22873477 : C_28786548.f_13837784;
               d = d7;
               d2 += d14 * d10;
               d3 += d15 * d10;
            } else if (d11 < d12) {
               facing = n2 > n5 ? C_28786548.f_49145803 : C_28786548.f_59813843;
               d += d13 * d11;
               d2 = d8;
               d3 += d15 * d11;
            } else {
               facing = n3 > n6 ? C_28786548.f_85894169 : C_28786548.f_69435489;
               d += d13 * d12;
               d2 += d14 * d12;
               d3 = d9;
            }

            n4 = C_45510667.m_80489169(d) - (facing == C_28786548.f_13837784 ? 1 : 0);
            n5 = C_45510667.m_80489169(d2) - (facing == C_28786548.f_59813843 ? 1 : 0);
            n6 = C_45510667.m_80489169(d3) - (facing == C_28786548.f_69435489 ? 1 : 0);
            C_15815210 blockState22 = this.getBlockState2(n4, n5, n6);
            C_81592558 block2 = blockState22.m_41958956();
            if (!flag2 || block2.getCollisionBoundingBox(this, blockState22, n4, n5, n6) != null) {
               if (block2.m_73649196(blockState22, flag)) {
                  C_24654288 hit3 = block2.collisionRayTrace(this, n4, n5, n6, d, d2, d5, d6, d3, d4);
                  if (hit3 != null) {
                     return hit3;
                  }
               } else {
                  hit2 = new C_24654288(C_25850426.f_05942551, new C_94584382(d, d2, d3), facing, new C_32594356(n4, n5, n6));
               }
            }
         }

         return flag3 ? hit2 : null;
      } else {
         return null;
      }
   }

   public C_24654288 rayTraceBlocksCustom(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, boolean flag3) {
      return this.rayTraceBlocksCustom(d, d2, d3, d4, d5, d6, flag, flag2, flag3, false);
   }

   public C_24654288 rayTraceBlocksCustom(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      if (Double.isNaN(d) || Double.isNaN(d2) || Double.isNaN(d3)) {
         return null;
      } else if (!Double.isNaN(d4) && !Double.isNaN(d5) && !Double.isNaN(d6)) {
         int n = C_45510667.m_80489169(d4);
         int n2 = C_45510667.m_80489169(d5);
         int n3 = C_45510667.m_80489169(d6);
         int n4 = C_45510667.m_80489169(d);
         int n5 = C_45510667.m_80489169(d2);
         int n6 = C_45510667.m_80489169(d3);
         C_32594356 pos = new C_32594356(n4, n5, n6);
         C_15815210 blockState = this.m_77852500(pos);
         C_81592558 block = blockState.m_41958956();
         if ((!flag2 || block.getCollisionBoundingBox(this, blockState, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) != null)
            && block.canCollideCheck(blockState, flag, flag4)) {
            C_24654288 hit = block.collisionRayTraceExpanded(this, pos, d, d2, d3, d4, d5, d6);
            if (hit != null) {
               return hit;
            }
         }

         C_24654288 hit2 = null;
         int n7 = 200;

         while (n7-- >= 0) {
            if (Double.isNaN(d) || Double.isNaN(d2) || Double.isNaN(d3)) {
               return null;
            }

            if (n4 == n && n5 == n2 && n6 == n3) {
               return flag3 ? hit2 : null;
            }

            boolean flag5 = true;
            boolean flag6 = true;
            boolean flag7 = true;
            double d7 = 999.0;
            double d8 = 999.0;
            double d9 = 999.0;
            if (n > n4) {
               d7 = n4 + 1.0;
            } else if (n < n4) {
               d7 = n4 + 0.0;
            } else {
               flag5 = false;
            }

            if (n2 > n5) {
               d8 = n5 + 1.0;
            } else if (n2 < n5) {
               d8 = n5 + 0.0;
            } else {
               flag6 = false;
            }

            if (n3 > n6) {
               d9 = n6 + 1.0;
            } else if (n3 < n6) {
               d9 = n6 + 0.0;
            } else {
               flag7 = false;
            }

            double d10 = 999.0;
            double d11 = 999.0;
            double d12 = 999.0;
            double d13 = d4 - d;
            double d14 = d5 - d2;
            double d15 = d6 - d3;
            if (flag5) {
               d10 = (d7 - d) / d13;
            }

            if (flag6) {
               d11 = (d8 - d2) / d14;
            }

            if (flag7) {
               d12 = (d9 - d3) / d15;
            }

            if (d10 == -0.0) {
               d10 = -1.0E-4;
            }

            if (d11 == -0.0) {
               d11 = -1.0E-4;
            }

            if (d12 == -0.0) {
               d12 = -1.0E-4;
            }

            C_28786548 facing;
            if (d10 < d11 && d10 < d12) {
               facing = n > n4 ? C_28786548.f_22873477 : C_28786548.f_13837784;
               d = d7;
               d2 += d14 * d10;
               d3 += d15 * d10;
            } else if (d11 < d12) {
               facing = n2 > n5 ? C_28786548.f_49145803 : C_28786548.f_59813843;
               d += d13 * d11;
               d2 = d8;
               d3 += d15 * d11;
            } else {
               facing = n3 > n6 ? C_28786548.f_85894169 : C_28786548.f_69435489;
               d += d13 * d12;
               d2 += d14 * d12;
               d3 = d9;
            }

            n4 = C_45510667.m_80489169(d) - (facing == C_28786548.f_13837784 ? 1 : 0);
            n5 = C_45510667.m_80489169(d2) - (facing == C_28786548.f_59813843 ? 1 : 0);
            n6 = C_45510667.m_80489169(d3) - (facing == C_28786548.f_69435489 ? 1 : 0);
            pos = new C_32594356(n4, n5, n6);
            C_15815210 blockState2 = this.m_77852500(pos);
            C_81592558 block2 = blockState2.m_41958956();
            if (!flag2 || block2.getCollisionBoundingBox(this, blockState2, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) != null) {
               if (block2.canCollideCheck(blockState2, flag, flag4)) {
                  C_24654288 hit3 = block2.collisionRayTraceExpanded(this, pos, d, d2, d3, d4, d5, d6);
                  if (hit3 != null) {
                     return hit3;
                  }
               } else {
                  hit2 = new C_24654288(C_25850426.f_05942551, new C_94584382(d, d2, d3), facing, pos);
               }
            }
         }

         return flag3 ? hit2 : null;
      } else {
         return null;
      }
   }

   public C_24654288 rayTraceBlocksFast(double d, double d2, double d3, double d4, double d5, double d6) {
      return this.rayTraceBlocksFast(d, d2, d3, d4, d5, d6, false, false, false);
   }

   public C_24654288 rayTraceBlocksFast(double d, double d2, double d3, double d4, double d5, double d6, boolean flag, boolean flag2, boolean flag3) {
      if (Double.isNaN(d) || Double.isNaN(d2) || Double.isNaN(d3)) {
         return null;
      } else if (!Double.isNaN(d4) && !Double.isNaN(d5) && !Double.isNaN(d6)) {
         int n = C_45510667.m_80489169(d4);
         int n2 = C_45510667.m_80489169(d5);
         int n3 = C_45510667.m_80489169(d6);
         int n4 = C_45510667.m_80489169(d);
         int n5 = C_45510667.m_80489169(d2);
         int n6 = C_45510667.m_80489169(d3);
         C_15815210 blockState2 = this.getBlockState2(n4, n5, n6);
         C_81592558 block = blockState2.m_41958956();
         if ((!flag2 || block.getCollisionBoundingBox(this, blockState2, n4, n5, n6) != null) && block.m_73649196(blockState2, flag)) {
            C_24654288 hit = block.collisionRayTrace(this, n4, n5, n6, d, d2, d5, d6, d3, d4);
            if (hit != null) {
               return hit;
            }
         }

         C_24654288 hit2 = null;
         int n7 = 200;

         while (n7-- >= 0) {
            if (Double.isNaN(d) || Double.isNaN(d2) || Double.isNaN(d3)) {
               return null;
            }

            if (n4 == n && n5 == n2 && n6 == n3) {
               return flag3 ? hit2 : null;
            }

            boolean flag4 = true;
            boolean flag5 = true;
            boolean flag6 = true;
            double d7 = 999.0;
            double d8 = 999.0;
            double d9 = 999.0;
            if (n > n4) {
               d7 = n4 + 1.0;
            } else if (n < n4) {
               d7 = n4 + 0.0;
            } else {
               flag4 = false;
            }

            if (n2 > n5) {
               d8 = n5 + 1.0;
            } else if (n2 < n5) {
               d8 = n5 + 0.0;
            } else {
               flag5 = false;
            }

            if (n3 > n6) {
               d9 = n6 + 1.0;
            } else if (n3 < n6) {
               d9 = n6 + 0.0;
            } else {
               flag6 = false;
            }

            double d10 = 999.0;
            double d11 = 999.0;
            double d12 = 999.0;
            double d13 = d4 - d;
            double d14 = d5 - d2;
            double d15 = d6 - d3;
            if (flag4) {
               d10 = (d7 - d) / d13;
            }

            if (flag5) {
               d11 = (d8 - d2) / d14;
            }

            if (flag6) {
               d12 = (d9 - d3) / d15;
            }

            if (d10 == -0.0) {
               d10 = -1.0E-4;
            }

            if (d11 == -0.0) {
               d11 = -1.0E-4;
            }

            if (d12 == -0.0) {
               d12 = -1.0E-4;
            }

            C_28786548 facing;
            if (d10 < d11 && d10 < d12) {
               facing = n > n4 ? C_28786548.f_22873477 : C_28786548.f_13837784;
               d = d7;
               d2 += d14 * d10;
               d3 += d15 * d10;
            } else if (d11 < d12) {
               facing = n2 > n5 ? C_28786548.f_49145803 : C_28786548.f_59813843;
               d += d13 * d11;
               d2 = d8;
               d3 += d15 * d11;
            } else {
               facing = n3 > n6 ? C_28786548.f_85894169 : C_28786548.f_69435489;
               d += d13 * d12;
               d2 += d14 * d12;
               d3 = d9;
            }

            n4 = C_45510667.m_80489169(d) - (facing == C_28786548.f_13837784 ? 1 : 0);
            n5 = C_45510667.m_80489169(d2) - (facing == C_28786548.f_59813843 ? 1 : 0);
            n6 = C_45510667.m_80489169(d3) - (facing == C_28786548.f_69435489 ? 1 : 0);
            C_15815210 blockState22 = this.getBlockState2(n4, n5, n6);
            C_81592558 block2 = blockState22.m_41958956();
            if (!flag2 || block2.getCollisionBoundingBox(this, blockState22, n4, n5, n6) != null) {
               if (block2.m_73649196(blockState22, flag)) {
                  C_24654288 hit3 = block2.collisionRayTrace(this, n4, n5, n6, d, d2, d5, d6, d3, d4);
                  if (hit3 != null) {
                     return hit3;
                  }
               } else {
                  hit2 = new C_24654288(C_25850426.f_05942551, new C_94584382(d, d2, d3), facing, new C_32594356(n4, n5, n6));
               }
            }
         }

         return flag3 ? hit2 : null;
      } else {
         return null;
      }
   }

   public int getCombinedLight(int n, int n2, int n3, int n4) {
      int lightFromNeighborsFor = this.getLightFromNeighborsFor(C_92766678.f_02629467, n, n2, n3);
      int lightFromNeighborsFor2 = this.getLightFromNeighborsFor(C_92766678.f_19924308, n, n2, n3);
      if (lightFromNeighborsFor2 < n4) {
         lightFromNeighborsFor2 = n4;
      }

      return lightFromNeighborsFor << 20 | lightFromNeighborsFor2 << 4;
   }

   @Deprecated
   public int getCombinedLight(C_32594356 pos, int n) {
      return this.getCombinedLight(pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), n);
   }

   public int getLightFor(C_92766678 enumSkyBlock, int n, int n2, int n3) {
      if (n2 < 0) {
         n2 = 0;
      }

      if (!this.isValid(n, n2, n3)) {
         return enumSkyBlock.f_69975077;
      } else {
         return !this.isBlockLoaded(n, n2, n3) ? enumSkyBlock.f_69975077 : this.getChunkFromBlockCoords(n, n3).getLightFor(enumSkyBlock, n, n2, n3);
      }
   }

   public int getLightFromNeighborsFor(C_92766678 enumSkyBlock, int n, int n2, int n3) {
      if (this.f_00524883.m_24546655() && enumSkyBlock == C_92766678.f_02629467) {
         return 0;
      } else {
         if (n2 < 0) {
            n2 = 0;
         }

         if (!this.isValid(n, n2, n3)) {
            return enumSkyBlock.f_69975077;
         } else if (!this.isBlockLoaded(n, n2, n3)) {
            return enumSkyBlock.f_69975077;
         } else if (this.getBlockState2(n, n2, n3).m_41958956().m_48533760()) {
            int lightFor = this.getLightFor(enumSkyBlock, n, n2 + 1, n3);
            int lightFor2 = this.getLightFor(enumSkyBlock, n + 1, n2, n3);
            int lightFor3 = this.getLightFor(enumSkyBlock, n - 1, n2, n3);
            int lightFor4 = this.getLightFor(enumSkyBlock, n, n2, n3 + 1);
            int lightFor5 = this.getLightFor(enumSkyBlock, n, n2, n3 - 1);
            if (lightFor2 > lightFor) {
               lightFor = lightFor2;
            }

            if (lightFor3 > lightFor) {
               lightFor = lightFor3;
            }

            if (lightFor4 > lightFor) {
               lightFor = lightFor4;
            }

            if (lightFor5 > lightFor) {
               lightFor = lightFor5;
            }

            return lightFor;
         } else {
            return this.getChunkFromBlockCoords(n, n3).getLightFor(enumSkyBlock, n, n2, n3);
         }
      }
   }

   public boolean isBlockLoaded(int n, int n2, int n3) {
      return this.isBlockLoaded(n, n2, n3, true);
   }

   public boolean isBlockLoaded(int n, int n2, int n3, boolean flag) {
      return !this.isValid(n, n2, n3) ? false : this.m_12753876(n >> 4, n3 >> 4, flag);
   }

   public boolean isValid(int n, int n2, int n3) {
      return n >= -30000000 && n3 >= -30000000 && n < 30000000 && n3 < 30000000 && n2 >= 0 && n2 < 256;
   }

   public List augustus$patch$World$getEntities(C_42232651 entity, C_82690114 box, Predicate predicate) {
      ArrayList list = Lists.newArrayList();
      int n = C_45510667.m_80489169((box.f_87518512 - 2.0) / 16.0);
      int n2 = C_45510667.m_80489169((box.f_89130367 + 2.0) / 16.0);
      int n3 = C_45510667.m_80489169((box.f_85940458 - 2.0) / 16.0);
      int n4 = C_45510667.m_80489169((box.f_24562106 + 2.0) / 16.0);
      if (ClientManagers.moduleManager.exploitFixer.isToggled()) {
         int n5 = 0;

         for (int i = n; i <= n2; i++) {
            for (int j = n3; j <= n4; j++) {
               if (this.m_12753876(i, j, true)) {
                  this.m_27928573(i, j).m_98719212(entity, box, list, predicate);
               }

               if (++n5 > 100) {
                  return list;
               }
            }
         }
      } else {
         for (int k = n; k <= n2; k++) {
            for (int m = n3; m <= n4; m++) {
               if (this.m_12753876(k, m, true)) {
                  this.m_27928573(k, m).m_98719212(entity, box, list, predicate);
               }
            }
         }
      }

      return list;
   }

   @Inject(
      method = "m_37011560(Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_82690114;Lcom/google/common/base/Predicate;)Ljava/util/List;",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$getEntities$0(C_42232651 value, C_82690114 value2, Predicate predicate, CallbackInfoReturnable cir) {
      List list = this.augustus$patch$World$getEntities(value, value2, predicate);
      cir.setReturnValue(list);
   }

   public void augustus$patch$World$disconnect() {
      DisconnectListener.postDisconnect();
   }

   @Inject(method = "m_99760164()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$disconnect$1(CallbackInfo ci) {
      this.augustus$patch$World$disconnect();
      ci.cancel();
   }

   public float augustus$patch$World$getThunder(float f) {
      return Augustus.getInstance().getModuleManager().ambiance.isToggled()
         ? (float)Augustus.getInstance().getModuleManager().ambiance.thunder.getValue()
         : (this.f_82467076 + (this.f_83001476 - this.f_82467076) * f) * this.m_77661568(f);
   }

   @Inject(method = "m_10970845(F)F", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getThunder$2(float f, CallbackInfoReturnable cir) {
      Float result = this.augustus$patch$World$getThunder(f);
      cir.setReturnValue(result);
   }
}
