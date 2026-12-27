package net.augustus.render;

import java.util.UUID;
import net.augustus.modules.render.EmojiRegistry;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import org.lwjgl.opengl.GL11;

public class EmojifyRenderer implements MC {
   private int comboHitCount;
   private long targetTimeoutMs;
   private long displayUntilMs;
   public final EmojiRegistry emojiRegistry = new EmojiRegistry();
   private UUID targetPlayerUuid;

   public void onAttackEntity(Entity entity) {
      if (entity instanceof PlayerEntity) {
         UUID uniqueID = entity.getUuid();
         if (!uniqueID.equals(this.targetPlayerUuid)) {
            this.comboHitCount = 0;
         }

         this.targetPlayerUuid = uniqueID;
         this.targetTimeoutMs = System.currentTimeMillis() + 2000L;
      }
   }

   public void renderEmoji(PlayerEntity player, double x, double y, double z) {
      LocalClientPlayerEntity thePlayer = mc.player;
      if (this.emojiRegistry.getSelectedSprite() != null
         && mc.options.perspective == 0
         && !player.equals(thePlayer)
         && !player.isInvisibleTo(thePlayer)
         && (this.emojiRegistry.getComboHits() == 0 || player.getUuid().equals(this.targetPlayerUuid) && System.currentTimeMillis() <= this.displayUntilMs)) {
         EmojiSprite selectedSprite = this.emojiRegistry.getSelectedSprite();
         double horizontalDistance = Math.sqrt(x * x + z * z);
         if (horizontalDistance <= 1.0) {
            return;
         }

         GlStateManager.pushMatrix();
         double yawRad = Math.atan2(z, x);
         double pitchRad = Math.atan2(y, horizontalDistance);
         double offsetDistance = 0.8;
         double offsetX = -Math.cos(yawRad) * Math.cos(pitchRad);
         double offsetZ = -Math.sin(yawRad) * Math.cos(pitchRad);
         double offsetY = -Math.sin(pitchRad);
         GL11.glTranslated(x, y + player.getEyeHeight() - 0.2, z);
         GL11.glTranslated(offsetX * offsetDistance, offsetY * offsetDistance, offsetZ * offsetDistance);
         GL11.glRotated(-mc.getEntityRenderDispatcher().cameraYaw, 0.0, 1.0, 0.0);
         GL11.glRotated(mc.getEntityRenderDispatcher().cameraPitch, 1.0, 0.0, 0.0);
         GL11.glRotated(180.0, 0.0, 0.0, 1.0);
         GL11.glScaled(-0.02666667, -0.02666667, 0.02666667);
         GL11.glTranslated(0.0, 9.374999, 0.0);
         GL11.glTranslated(-selectedSprite.offsetX, -selectedSprite.offsetY, 0.0);
         if (player.isSneaking()) {
            GL11.glTranslated(0.0, -8.0, 0.0);
         }

         GlStateManager.disableLighting();
         GlStateManager.depthMask(true);
         GlStateManager.enableBlend();
         GlStateManager.enableTexture();
         GlStateManager.blendFuncSeparate(770, 771, 1, 0);
         Identifier resourceLocation = selectedSprite.getResourceLocation();
         mc.getTextureManager().bind(resourceLocation);
         Tesselator tessellator = Tesselator.getInstance();
         BufferBuilder worldRenderer = tessellator.getBuffer();
         worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
         int halfSize = selectedSprite.halfSize;
         worldRenderer.vertex(-halfSize, -halfSize, 0.0).texture(1.0, 1.0).color(255, 255, 255, 255).nextVertex();
         worldRenderer.vertex(-halfSize, halfSize, 0.0).texture(1.0, 0.0).color(255, 255, 255, 255).nextVertex();
         worldRenderer.vertex(halfSize, halfSize, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
         worldRenderer.vertex(halfSize, -halfSize, 0.0).texture(0.0, 1.0).color(255, 255, 255, 255).nextVertex();
         tessellator.end();
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
      }
   }

   public void onEntityHurt(Entity entity) {
      if (entity != null) {
         if (!entity.equals(mc.player)) {
            UUID uniqueID = entity.getUuid();
            long now = System.currentTimeMillis();
            if (uniqueID.equals(this.targetPlayerUuid) && now < this.targetTimeoutMs) {
               this.comboHitCount++;
               if (this.comboHitCount >= this.emojiRegistry.getComboHits()) {
                  this.displayUntilMs = now + this.emojiRegistry.getComboTime() * 1000L;
               }
            }
         } else {
            this.comboHitCount = 0;
         }
      }
   }
}
