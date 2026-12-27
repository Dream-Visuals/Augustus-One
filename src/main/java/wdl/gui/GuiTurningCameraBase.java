package wdl.gui;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity.ChatVisibility;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import wdl.WDL;

public abstract class GuiTurningCameraBase extends Screen {
   private float yaw;
   private float yawNextTick;
   private int oldCameraMode;
   private boolean oldHideHud;
   private boolean oldShowDebug;
   private ChatVisibility oldChatVisibility;
   private LocalClientPlayerEntity cam;
   private Entity oldRenderViewEntity;
   private boolean initializedCamera = false;
   private static final float ROTATION_SPEED = 1.0F;
   private static final float ROTATION_VARIANCE = 0.7F;

   @Override
   public void init() {
      if (!this.initializedCamera) {
         this.cam = new LocalClientPlayerEntity(WDL.mc, WDL.worldClient, WDL.thePlayer.networkHandler, WDL.thePlayer.getStats());
         this.cam.setPositionAndAngles(WDL.thePlayer.x, WDL.thePlayer.y - WDL.thePlayer.getRideHeight(), WDL.thePlayer.z, WDL.thePlayer.yaw, 0.0F);
         this.yaw = this.yawNextTick = WDL.thePlayer.yaw;
         this.oldShowDebug = WDL.mc.options.debugProfilerEnabled;
         this.oldChatVisibility = WDL.mc.options.chatVisibility;
         WDL.mc.options.debugProfilerEnabled = false;
         WDL.mc.options.chatVisibility = ChatVisibility.HIDDEN;
         this.oldRenderViewEntity = WDL.mc.getCamera();
         this.initializedCamera = true;
      }

      LocalClientPlayerEntity cam2 = this.cam;
      WDL.mc.setCamera(cam2);
   }

   private double truncateDistanceIfBlockInWay(double d, double d2, double d3) {
      Vec3d vec = WDL.thePlayer.getCommandSourcePos().add(0.0, WDL.thePlayer.getEyeHeight(), 0.0);
      Vec3d vec2 = new Vec3d(WDL.thePlayer.x - d3 * d, WDL.thePlayer.y + WDL.thePlayer.getEyeHeight(), WDL.thePlayer.z + d2);

      for (int i = 0; i < 9; i++) {
         float f = (i & 1) != 0 ? -0.1F : 0.1F;
         float f2 = (i & 2) != 0 ? -0.1F : 0.1F;
         float f3 = (i & 4) != 0 ? -0.1F : 0.1F;
         if (i == 8) {
            f = 0.0F;
            f2 = 0.0F;
            f3 = 0.0F;
         }

         Vec3d vec3 = vec.add(f, f2, f3);
         Vec3d vec4 = vec2.add(f, f2, f3);
         HitResult hit = this.minecraft.world.rayTraceBlocks(vec3.x, vec3.y, vec3.z, vec4.x, vec4.y, vec4.z);
         if (hit != null) {
            double d4 = hit.facePos.distanceTo(vec);
            if (d4 < d3 && d4 > 0.0) {
               d3 = d4;
            }
         }
      }

      return d3 - 0.25;
   }

   @Override
   public void removed() {
      super.removed();
      WDL.mc.options.debugProfilerEnabled = this.oldShowDebug;
      WDL.mc.options.chatVisibility = this.oldChatVisibility;
      Entity oldRenderViewEntity2 = this.oldRenderViewEntity;
      WDL.mc.setCamera(oldRenderViewEntity2);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.cam != null) {
         float f = this.yaw + (this.yawNextTick - this.yaw) * partialTicks;
         this.cam.lastPitch = this.cam.pitch = 0.0F;
         this.cam.lastYaw = this.cam.yaw = f;
         double d = Math.cos(f / 180.0 * Math.PI);
         double d2 = Math.sin((f - 90.0F) / 180.0 * Math.PI);

         double d3;
         try {
            d3 = this.truncateDistanceIfBlockInWay(d, d2, 0.5);
         } catch (NullPointerException e) {
            return;
         }

         this.cam.prevY = this.cam.lastY = this.cam.y = WDL.thePlayer.y;
         this.cam.prevX = this.cam.lastX = this.cam.x = WDL.thePlayer.x - d3 * d;
         this.cam.prevZ = this.cam.lastZ = this.cam.z = WDL.thePlayer.z + d3 * d2;
      }

      super.render(mouseX, mouseY, partialTicks);
   }

   @Override
   public void tick() {
      this.yaw = this.yawNextTick;
      this.yawNextTick = this.yaw + 1.0F * (float)(1.0 + 0.7F * Math.cos((this.yaw + 45.0F) / 45.0 * Math.PI));
   }
}
