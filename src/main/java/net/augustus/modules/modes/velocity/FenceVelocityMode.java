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
import net.minecraft.block.material.Material;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class FenceVelocityMode extends VelocityMode implements BlockBoundingBoxListener, PacketListener, RenderListener {
   private List virtualFencePositions = new ArrayList();
   private Map virtualFenceBoxes = new HashMap();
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
      if (this.canApplyVelocity() && !event.isCancelled() && mc.player != null && mc.world != null) {
         Packet packet = event.getPacket();
         if (packet instanceof EntityVelocityS2CPacket) {
            EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)packet;
            if (packet2.getId() == mc.player.getNetworkId() && (!this.fenceOnlyWhileMoving.getValue() || MoveUtil.isMoving())) {
               Vec3d vec = new Vec3d(packet2.getVelocityX(), packet2.getVelocityY(), packet2.getVelocityZ());
               double value = this.fenceExtraStrength.getValue(true);
               BlockPos pos = new BlockPos(mc.player.x, mc.player.lastGroundY, mc.player.z);
               double d = mc.player.x % 1.0;
               double d2 = mc.player.z % 1.0;
               if (vec.x > 0.0) {
                  if (d < 0.0 && Math.abs(d) > 1.0 - value) {
                     pos = pos.west();
                  } else if (d > 0.0 && Math.abs(d) < value) {
                     pos = pos.west();
                  }
               } else if (d < 0.0 && Math.abs(d) < value) {
                  pos = pos.east();
               } else if (d > 0.0 && Math.abs(d) > 1.0 - value) {
                  pos = pos.east();
               }

               if (vec.z > 0.0) {
                  if (d2 < 0.0 && Math.abs(d2) > 1.0 - value) {
                     pos = pos.north();
                  } else if (d2 > 0.0 && Math.abs(d2) < value) {
                     pos = pos.north();
                  }
               } else if (d2 < 0.0 && Math.abs(d2) < value) {
                  pos = pos.south();
               } else if (d2 > 0.0 && Math.abs(d2) > 1.0 - value) {
                  pos = pos.south();
               }

               this.virtualFencePositions = this.computeFencePositions(pos, vec);
               this.virtualFenceBoxes.clear();

               for (BlockPos pos2 : (Iterable<BlockPos>)(Iterable)this.virtualFencePositions) {
                  this.buildFenceBoundingBox(pos2);
               }
            }
         }
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (mc.player != null) {
         if (mc.player.damagedTimer != 0) {
            Box box;
            if ((box = (Box)this.virtualFenceBoxes.get(event.getBlockPos())) != null) {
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
      GlStateManager.translated(
         -mc.getEntityRenderDispatcher().getRenderPosX(), -mc.getEntityRenderDispatcher().getRenderPosY(), -mc.getEntityRenderDispatcher().getRenderPosZ()
      );

      for (Box box : (Iterable<Box>)(Iterable)this.virtualFenceBoxes.values()) {
         RenderUtil.setGlColorRgba(255, 0, 0, 200);
         RenderUtil.drawFilledBox(box);
      }

      GlStateManager.translated(
         mc.getEntityRenderDispatcher().getRenderPosX(), mc.getEntityRenderDispatcher().getRenderPosY(), mc.getEntityRenderDispatcher().getRenderPosZ()
      );
      RenderUtil.end3DRender();
   }

   public void buildFenceBoundingBox(BlockPos pos) {
      int x = pos.getX();
      int n = pos.getZ() - 1;
      boolean hasFenceAt = this.hasFenceAt(x, pos.getY(), n);
      x = pos.getX();
      int n3 = pos.getZ() + 1;
      boolean flag2 = this.hasFenceAt(x, pos.getY(), n3);
      int n5 = pos.getX() - 1;
      int z = pos.getZ();
      boolean flag3 = this.hasFenceAt(n5, pos.getY(), z);
      n5 = pos.getX() + 1;
      int z2 = pos.getZ();
      boolean flag4 = this.hasFenceAt(n5, pos.getY(), z2);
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
      return this.virtualFencePositions.contains(new BlockPos(n, n2, n3));
   }

   private Box putFenceBoundingBox(BlockPos pos, double d, double d2, double d3, double d4, double d5, double d6) {
      return (Box)this.virtualFenceBoxes.put(pos, new Box(pos.getX() + d, pos.getY() + d2, pos.getZ() + d3, pos.getX() + d4, pos.getY() + d5, pos.getZ() + d6));
   }

   private boolean isAirBlock(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock().getMaterial() == Material.AIR;
   }

   public List computeFencePositions(BlockPos pos, Vec3d vec) {
      ArrayList list = new ArrayList();
      Vec3d vec2 = vec.normalize();
      double d = 0.0;
      byte b = 0;
      byte b2 = 0;
      if (vec2.x > d) {
         b = 1;
      } else if (vec2.x < -d) {
         b = -1;
      }

      if (vec2.z > d) {
         b2 = 1;
      } else if (vec2.z < -d) {
         b2 = -1;
      }

      if (b == 0 && b2 == 0) {
         return list;
      }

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
         BlockPos pos2 = new BlockPos(pos.getX(), mc.player.y + 2.0, pos.getZ());
         if (this.isAirBlock(pos2)) {
            list.add(pos2);
         }
      }

      return list;
   }

   private void addAirColumn(int n, int n2, BlockPos pos, List list) {
      for (int i = 0; i < 3; i++) {
         BlockPos pos2 = pos.add(n, i, n2);
         if (this.isAirBlock(pos2)) {
            list.add(pos2);
         }
      }
   }
}
