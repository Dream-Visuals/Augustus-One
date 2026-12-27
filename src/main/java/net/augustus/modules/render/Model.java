package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.util.math.MathHelper;

public class Model extends Module implements RenderListener, TickListener {
   public final DoubleValue xCoord = new DoubleValue(this, "X-Coord", 1.0, 0.0, 100.0, 2);
   public final DoubleValue yCoord = new DoubleValue(this, "Y-Coord", 8.0, 0.0, 100.0, 2);
   public final DoubleValue scale = new DoubleValue(this, "Scale", 30.0, 10.0, 100.0, 0);
   public final BooleanValue yawRot = new BooleanValue(this, "YawRot", true);
   private float currentYaw = 0.0F;
   private float previousYaw = 0.0F;

   public Model() {
      super("Model", "Model", new Color(252, 186, 3), Categorys.RENDER);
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
      this.previousYaw = this.currentYaw;
      this.currentYaw = mc.player.yaw;
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      int n = (int)(1.0 * this.scale.getValue() / 2.0 + (sr.getWidth() - 1.0 * this.scale.getValue()) / 100.0 * this.xCoord.getValue());
      int n2 = (int)(2.0 * this.scale.getValue() + (sr.getHeight() - 2.0 * this.scale.getValue()) / 100.0 * this.yCoord.getValue());
      int value = (int)this.scale.getValue();
      LocalClientPlayerEntity thePlayer = mc.player;
      float f2 = 0.0F;
      this.renderPlayerModel(n, n2, value, 0.0F, f2, thePlayer);
      RenderUtil.resetGlColorState();
   }

   private void renderPlayerModel(int n, int n2, int n3, float f, float f2, LocalClientPlayerEntity player) {
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.pushMatrix();
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translatef(n, n2, 50.0F);
      GlStateManager.scalef(-n3, n3, n3);
      GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
      float renderYawOffset = player.bodyYaw;
      float rotationYaw = player.yaw;
      float rotationPitch = player.pitch;
      float prevRotationYawHead = player.lastHeadYaw;
      float rotationYawHead = player.headYaw;
      float rotationPitchHead = player.rotationPitchHead;
      GlStateManager.rotatef(135.0F, 0.0F, 1.0F, 0.0F);
      Lighting.turnOn();
      GlStateManager.rotatef(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef(-((float)Math.atan(f2 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
      player.bodyYaw = (float)Math.atan(f / 40.0F) * 20.0F;
      player.yaw = 0.0F + (this.yawRot.getValue() ? MathHelper.clamp(this.previousYaw - this.currentYaw, -8.0F, 8.0F) : 0.0F);
      player.pitch = 0.0F;
      player.rotationPitchHead = 0.0F;
      player.headYaw = player.yaw;
      player.lastHeadYaw = player.yaw;
      GlStateManager.translatef(0.0F, 0.0F, 0.0F);
      EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
      float playerViewY = renderManager.cameraYaw;
      renderManager.setCameraYaw(180.0F);
      renderManager.setRenderShadow(false);
      player.setRenderNameTag(false);
      renderManager.render(player, 0.0, 0.0, 0.0, 0.0F, 1.0F);
      player.setRenderNameTag(true);
      renderManager.setRenderShadow(true);
      renderManager.setCameraYaw(playerViewY);
      player.bodyYaw = renderYawOffset;
      player.rotationPitchHead = rotationPitchHead;
      player.yaw = rotationYaw;
      player.pitch = rotationPitch;
      player.lastHeadYaw = prevRotationYawHead;
      player.headYaw = rotationYawHead;
      GlStateManager.popMatrix();
      Lighting.turnOff();
      GlStateManager.disableRescaleNormal();
      GlStateManager.activeTexture(GLX.GL_TEXTURE1);
      GlStateManager.disableTexture();
      GlStateManager.activeTexture(GLX.GL_TEXTURE0);
      GlStateManager.popMatrix();
   }
}
