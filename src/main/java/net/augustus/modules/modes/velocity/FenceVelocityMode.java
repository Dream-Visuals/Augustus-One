package net.augustus.modules.modes.velocity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;

public class FenceVelocityMode extends VelocityMode implements BlockBoundingBoxListener, PacketListener, RenderListener {
   private List<C_32594356> virtualFencePositions = new ArrayList();
   private Map<Object, C_82690114> virtualFenceBoxes = new HashMap();
   private final DoubleValue fenceExtraStrength = new DoubleValue(this.parentModule, "FenceExtraStrength", 0.075, 0.0, 0.075, 3, this.modeSetting)
      .named("Extra Strength")
      .visibleWhen(() -> this.isSelected());
   private final BooleanValue fenceOnlyWhileMoving = (BooleanValue)((BooleanValue)new BooleanValue(
            this.parentModule, "FenceOnlyWhileMoving", false, this.modeSetting
         )
         .withDisplayName("Only While Moving"))
      .withVisibility(() -> this.isSelected());
   private final BooleanValue fenceVertical = (BooleanValue)((BooleanValue)new BooleanValue(this.parentModule, "FenceVertical", false, this.modeSetting)
         .withDisplayName("Vertical"))
      .withVisibility(() -> this.isSelected());

   public FenceVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Fence");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new FenceVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity() && !event.isCancelled() && mc.f_28396371 != null && mc.f_26407825 != null) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_27971442) {
            C_27971442 packet2 = (C_27971442)packet;
            if (packet2.m_74342766() == mc.f_28396371.m_27036738() && (!this.fenceOnlyWhileMoving.getValue() || MoveUtil.isMoving())) {
               C_94584382 vec = new C_94584382(packet2.m_07745354(), packet2.m_20197962(), packet2.m_21923455());
               double value = this.fenceExtraStrength.getValue(true);
               C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.lastGroundY, mc.f_28396371.f_97691941);
               double d = mc.f_28396371.f_78826675 % 1.0;
               double d2 = mc.f_28396371.f_97691941 % 1.0;
               if (vec.f_96140729 > 0.0) {
                  if (d < 0.0 && Math.abs(d) > 1.0 - value) {
                     pos = pos.m_27527718();
                  } else if (d > 0.0 && Math.abs(d) < value) {
                     pos = pos.m_27527718();
                  }
               } else if (d < 0.0 && Math.abs(d) < value) {
                  pos = pos.m_15177183();
               } else if (d > 0.0 && Math.abs(d) > 1.0 - value) {
                  pos = pos.m_15177183();
               }

               if (vec.f_88390642 > 0.0) {
                  if (d2 < 0.0 && Math.abs(d2) > 1.0 - value) {
                     pos = pos.m_10876766();
                  } else if (d2 > 0.0 && Math.abs(d2) < value) {
                     pos = pos.m_10876766();
                  }
               } else if (d2 < 0.0 && Math.abs(d2) < value) {
                  pos = pos.m_76976825();
               } else if (d2 > 0.0 && Math.abs(d2) > 1.0 - value) {
                  pos = pos.m_76976825();
               }

               this.virtualFencePositions = this.computeFencePositions(pos, vec);
               this.virtualFenceBoxes.clear();

               for (C_32594356 pos2 : this.virtualFencePositions) {
                  this.buildFenceBoundingBox(pos2);
               }
            }
         }
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (mc.f_28396371 != null) {
         if (mc.f_28396371.f_51635995 != 0) {
            C_82690114 box;
            if ((box = (C_82690114)this.virtualFenceBoxes.get(event.getBlockPos())) != null) {
               event.setBoundingBox(box);
            }
         } else {
            this.virtualFenceBoxes.clear();
         }
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      C_37925375.m_89474766(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());

      for (C_82690114 box : this.virtualFenceBoxes.values()) {
         RenderUtil.setGlColorRgba(255, 0, 0, 200);
         RenderUtil.drawFilledBox(box);
      }

      C_37925375.m_89474766(mc.m_64046137().getRenderPosX(), mc.m_64046137().getRenderPosY(), mc.m_64046137().getRenderPosZ());
      RenderUtil.end3DRender();
   }

   public void buildFenceBoundingBox(C_32594356 pos) {
      int x = pos.m_32364273();
      int n = pos.m_23514936() - 1;
      boolean hasFenceAt = this.hasFenceAt(x, pos.m_62825721(), n);
      x = pos.m_32364273();
      int n3 = pos.m_23514936() + 1;
      boolean flag2 = this.hasFenceAt(x, pos.m_62825721(), n3);
      int n5 = pos.m_32364273() - 1;
      int z = pos.m_23514936();
      boolean flag3 = this.hasFenceAt(n5, pos.m_62825721(), z);
      n5 = pos.m_32364273() + 1;
      int z2 = pos.m_23514936();
      boolean flag4 = this.hasFenceAt(n5, pos.m_62825721(), z2);
      float f = 0.375F;
      float f2 = 0.625F;
      float f3 = 0.375F;
      float f4 = 0.625F;
      if (hasFenceAt) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }

      if (hasFenceAt || flag2) {
         double d = f;
         double d2 = f3;
         double d3 = f2;
         double d4 = f4;
         double d5 = 1.5;
         this.putFenceBoundingBox(pos, d, 0.0, d2, d3, d5, d4);
      }

      f3 = 0.375F;
      f4 = 0.625F;
      if (flag3) {
         f = 0.0F;
      }

      if (flag4) {
         f2 = 1.0F;
      }

      if (flag3 || flag4 || !hasFenceAt && !flag2) {
         double d10 = f;
         double d11 = f3;
         double d12 = f2;
         double d13 = f4;
         double d14 = 1.5;
         this.putFenceBoundingBox(pos, d10, 0.0, d11, d12, d14, d13);
      }

      if (hasFenceAt) {
         f3 = 0.0F;
      }

      if (flag2) {
         f4 = 1.0F;
      }
   }

   public boolean hasFenceAt(int n, int n2, int n3) {
      return this.virtualFencePositions.contains(new C_32594356(n, n2, n3));
   }

   private C_82690114 putFenceBoundingBox(C_32594356 pos, double d, double d2, double d3, double d4, double d5, double d6) {
      return this.virtualFenceBoxes
         .put(
            pos,
            new C_82690114(
               pos.m_32364273() + d, pos.m_62825721() + d2, pos.m_23514936() + d3, pos.m_32364273() + d4, pos.m_62825721() + d5, pos.m_23514936() + d6
            )
         );
   }

   private boolean isAirBlock(C_32594356 pos) {
      return mc.f_26407825.m_77852500(pos).m_41958956().m_80029306() == C_89604096.f_74758574;
   }

   public List computeFencePositions(C_32594356 pos, C_94584382 vec) {
      ArrayList list = new ArrayList();
      C_94584382 vec2 = vec.m_46481716();
      double d = 0.0;
      byte b = 0;
      byte b2 = 0;
      if (vec2.f_96140729 > d) {
         b = 1;
      } else if (vec2.f_96140729 < -d) {
         b = -1;
      }

      if (vec2.f_88390642 > d) {
         b2 = 1;
      } else if (vec2.f_88390642 < -d) {
         b2 = -1;
      }

      if (b == 0 && b2 == 0) {
         return list;
      } else {
         boolean flag = b != 0;
         boolean flag2 = b2 != 0;
         if (flag && flag2) {
            this.addAirColumn(b, b2, pos, list);
         }

         if (flag) {
            this.addAirColumn(b, 0, pos, list);
         }

         if (flag2) {
            this.addAirColumn(0, b2, pos, list);
         }

         if (this.fenceVertical.getValue()) {
            C_32594356 pos2 = new C_32594356(pos.m_32364273(), mc.f_28396371.f_31030949 + 2.0, pos.m_23514936());
            if (this.isAirBlock(pos2)) {
               list.add(pos2);
            }
         }

         return list;
      }
   }

   private void addAirColumn(int n, int n2, C_32594356 pos, List list) {
      for (int i = 0; i < 3; i++) {
         C_32594356 pos2 = pos.m_78204897(n, i, n2);
         if (this.isAirBlock(pos2)) {
            list.add(pos2);
         }
      }
   }
}
