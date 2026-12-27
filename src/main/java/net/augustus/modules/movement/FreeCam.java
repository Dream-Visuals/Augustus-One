package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventRenderEntities;
import net.augustus.events.EventShouldRenderEntity;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.RenderEntitiesListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.ShouldRenderEntityListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import fr.augustusfabric.compat.optifine.Shaders;
import org.lwjgl.opengl.GL11;

public class FreeCam
   extends Module
   implements ClickListener,
   MoveInputListener,
   RenderListener,
   RenderEntitiesListener,
   ShouldRenderEntityListener,
   TickListener {
   private final DoubleValue speed = (DoubleValue)new DoubleValue(this, "Speed", 1.0, 0.0, 4.0, 2).markVisualOnly();
   public final BooleanValue spectatorRender = (BooleanValue)new BooleanValue(this, "Spectator Render", false).markVisualOnly();
   public final BooleanValue updateRaytrace = (BooleanValue)new BooleanValue(this, "Update Raytrace", false).markVisualOnly();
   public final BooleanValue showRealPlayerModel = (BooleanValue)new BooleanValue(this, "Show real Player Model", true).markVisualOnly();
   public final DoubleValue minimumDistanceToShowPlayerModel;
   private final BooleanValue displayCoordinates;
   private final ColorSetting highlightColor;
   private final ColorSetting textColor;
   private boolean pendingDisable;
   public Vec3d cameraPos;
   public Vec3d prevCameraPos;
   public double realPosX;
   public double realPosY;
   public double realPosZ;
   public double realLastTickPosX;
   public double realLastTickPosY;
   public double realLastTickPosZ;
   public float savedYaw;
   public float savedPitch;
   public float cameraYaw;
   public float cameraPitch;

   public FreeCam() {
      super("FreeCam", "FreieKamera", new Color(235, 116, 52), Categorys.MOVEMENT);
      DoubleValue doubleSetting = new DoubleValue(this, "Minimum distance to show player model", 1.0, 0.0, 10.0, 1);
      BooleanValue showRealPlayerModel2 = this.showRealPlayerModel;
      BooleanValue booleanValue = showRealPlayerModel2;
      this.minimumDistanceToShowPlayerModel = (DoubleValue)doubleSetting.visibleWhen(() -> booleanValue.getValue()).markVisualOnly();
      this.displayCoordinates = (BooleanValue)new BooleanValue(this, "Display Coordinates", false).markVisualOnly();
      ColorSetting colorSetting = new ColorSetting(this, "Highlight Color", new Color(5, 245, 69, 50));
      showRealPlayerModel2 = this.displayCoordinates;
      BooleanValue booleanValue2 = showRealPlayerModel2;
      this.highlightColor = (ColorSetting)((ColorSetting)colorSetting.withVisibility(() -> booleanValue2.getValue())).markVisualOnly();
      ColorSetting colorSetting2 = new ColorSetting(this, "Text Color", new Color(255, 255, 255, 255));
      showRealPlayerModel2 = this.displayCoordinates;
      BooleanValue booleanValue3 = showRealPlayerModel2;
      this.textColor = (ColorSetting)((ColorSetting)colorSetting2.withVisibility(() -> booleanValue3.getValue())).markVisualOnly();
      this.pendingDisable = false;
      this.cameraPos = new Vec3d(0.0, 0.0, 0.0);
      this.prevCameraPos = new Vec3d(0.0, 0.0, 0.0);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.savedYaw = mc.player.yaw;
         this.savedPitch = mc.player.pitch;
         this.cameraYaw = mc.player.yaw;
         this.cameraPitch = mc.player.pitch;
         this.cameraPos = mc.player.getInterpolatedPos(1.0F);
         this.prevCameraPos = mc.player.getInterpolatedPos(0.0F);
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         float rotationYaw = mc.player.yaw;
         float rotationPitch = mc.player.pitch;
         ClientManagers.rotationController.requestRotation(new Rotation(rotationYaw, rotationPitch), 3, this);
         YawPitchHelper yawPitchHelper = Augustus.getInstance().getYawPitchHelper();
         yawPitchHelper.realYaw = rotationYaw;
         yawPitchHelper.realPitch = rotationPitch;
         yawPitchHelper.realLastYaw = rotationYaw;
         yawPitchHelper.realLastPitch = rotationPitch;
         mc.player.yaw = rotationYaw;
         mc.player.pitch = rotationPitch;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(21, 100);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(57);
      this.toggleEventSubscription(58);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onPreTick() {
      if (mc.player == null) {
         this.pendingDisable = true;
      } else {
         ClientManagers.rotationController.requestRotation(new Rotation(mc.player.sentYaw, mc.player.sentPitch), -50, this);
         mc.player.yaw = mc.player.sentYaw;
         mc.player.pitch = mc.player.sentPitch;
      }
   }

   @Override
   public void onPostTick() {
      if (mc.player == null) {
         this.pendingDisable = true;
      } else {
         mc.player.yaw = this.cameraYaw;
         mc.player.pitch = this.cameraPitch;
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.pendingDisable) {
         this.pendingDisable = false;
         this.toggle();
      } else {
         double[] doubles = MoveUtil.calculateMotion(0.5, event.getMoveStrafe(), event.getMoveForward(), this.cameraYaw);
         Vec3d vec = new Vec3d(doubles[0], event.isOriginalJump() ? 0.4 : (event.isOriginalSneak() ? -0.4 : 0.0), doubles[1]);
         vec = vec.scale(this.speed.getValue());
         event.setJump(false);
         event.setSneak(false);
         event.setMoveForward(0.0F);
         event.setMoveStrafe(0.0F);
         this.prevCameraPos = new Vec3d(this.cameraPos);
         this.cameraPos = this.cameraPos.add(vec);
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (!this.updateRaytrace.getValue()) {
         event.cancel();
         event.setBlockAllClicks(true);
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      this.cameraYaw = mc.player.yaw;
      this.cameraPitch = mc.player.pitch;
      if (this.displayCoordinates.getValue()) {
         Vec3d vec = RotationUtil.getLookVector(mc.player.pitch, mc.player.yaw).scale(200.0);
         Vec3d vec2 = this.prevCameraPos.lerp(this.cameraPos, partialTicks);
         HitResult hit = mc.world
            .rayTraceBlocksFast(vec2.x, vec2.y + mc.player.getEyeHeight(), vec2.z, vec.x + vec2.x, vec.y + vec2.y + mc.player.getEyeHeight(), vec.z + vec2.z);
         if (hit != null && hit.facePos != null) {
            RenderUtil.begin3DRender();
            GL11.glPushMatrix();
            GL11.glLineWidth(3.0F);
            GL11.glTranslated(
               -mc.getEntityRenderDispatcher().getRenderPosX(),
               -mc.getEntityRenderDispatcher().getRenderPosY(),
               -mc.getEntityRenderDispatcher().getRenderPosZ()
            );
            GlStateManager.disableAlphaTest();
            RenderUtil.setGlColor(this.highlightColor.getColorInt(0));
            BlockPos blockPos = hit.getPos();
            RenderUtil.drawFilledBox(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1);
            GL11.glPopMatrix();
            RenderUtil.end3DRender();
            GlStateManager.enableAlphaTest();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (this.displayCoordinates.getValue()) {
         Vec3d vec = RotationUtil.getLookVector(mc.player.pitch, mc.player.yaw).scale(200.0);
         Vec3d vec2 = this.prevCameraPos.lerp(this.cameraPos, partialTicks);
         HitResult hit = mc.world
            .rayTraceBlocksFast(vec2.x, vec2.y + mc.player.getEyeHeight(), vec2.z, vec.x + vec2.x, vec.y + vec2.y + mc.player.getEyeHeight(), vec.z + vec2.z);
         if (hit != null && hit.facePos != null) {
            BlockPos blockPos = hit.getPos();
            String str = "x=" + blockPos.getX() + " y=" + blockPos.getY() + " z=" + blockPos.getZ();
            mc.textRenderer
               .draw(
                  str, (sr.getWidth() - mc.textRenderer.getWidth(str)) / 2, sr.getHeight() / 2 + mc.textRenderer.fontHeight * 3, this.textColor.getColorInt(0)
               );
         }

         RenderUtil.resetGlColorState();
      }
   }

   @Override
   public void onRenderEntities(EventRenderEntities event) {
      if (this.showRealPlayerModel.getValue()
         && (
            this.cameraPos == null
               || !(this.cameraPos.distanceTo(this.realPosX, this.realPosY, this.realPosZ) < this.minimumDistanceToShowPlayerModel.getValue())
         )) {
         LocalClientPlayerEntity thePlayer = mc.player;
         double posX = thePlayer.x;
         double posY = thePlayer.y;
         double posZ = thePlayer.z;
         double lastTickPosX = thePlayer.prevX;
         double lastTickPosY = thePlayer.prevY;
         double lastTickPosZ = thePlayer.prevZ;
         thePlayer.x = this.realPosX;
         thePlayer.y = this.realPosY;
         thePlayer.z = this.realPosZ;
         thePlayer.prevX = this.realLastTickPosX;
         thePlayer.prevY = this.realLastTickPosY;
         thePlayer.prevZ = this.realLastTickPosZ;
         mc.worldRenderer.renderedEntityCount++;
         if (event.isShadersEnabled()) {
            Shaders.nextEntity(thePlayer);
         }

         mc.worldRenderer.entityRenderDispatcher.render(thePlayer, event.getPartialTicks());
         thePlayer.x = posX;
         thePlayer.y = posY;
         thePlayer.z = posZ;
         thePlayer.prevX = lastTickPosX;
         thePlayer.prevY = lastTickPosY;
         thePlayer.prevZ = lastTickPosZ;
      }
   }

   @Override
   public void onShouldRenderEntity(EventShouldRenderEntity event) {
      if (event.getEntity() == mc.player) {
         event.setShouldRender(true);
      }
   }
}
