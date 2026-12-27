package net.augustus.modules.modes.targethud;

import com.mojang.authlib.GameProfile;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.render.TargetHud;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.animation.EasingType;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Vec3d;

public abstract class AbstractTargetHudMode extends AbstractSubMode {
   public final AnimationUtil toggleAnimation;
   public final AnimationUtil healthAnimation;
   public float currentHealth;
   public float previousHealth;
   public int lastTargetEntityId = -1;
   public final DoubleValue scale;

   public AbstractTargetHudMode(TargetHud targetHud, SettingGroup doubleValue, String str) {
      this(targetHud, doubleValue, str, true);
   }

   public AbstractTargetHudMode(TargetHud targetHud, SettingGroup doubleValue, String str, boolean flag) {
      super(targetHud, doubleValue, str);
      this.toggleAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
      this.healthAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
      if (flag) {
         this.scale = new DoubleValue(targetHud, this.getName() + "Scale", 1.0, 0.1, 2.0, 2, doubleValue).named("Scale").visibleWhen(() -> this.isSelected());
      } else {
         this.scale = null;
      }
   }

   @Override
   public void onEnable() {
      this.toggleAnimation
         .start(
            (int)((TargetHud)this.parentModule).animationTime.getValue(),
            AnimationUtil.parseEasingType(((TargetHud)this.parentModule).toggleAnimationMode.getSelectedValue()),
            1,
            true
         );
   }

   @Override
   public void onDisable() {
      this.lastTargetEntityId = -1;
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public abstract int getHalfWidth();

   public abstract int getHalfHeight();

   public void renderTargetHud(ClientPlayerEntity clientPlayer, ClientPlayerEntity clientPlayer2, Window sr) {
      if (clientPlayer != null && (this.toggleAnimation.getLinearProgress() != 1.0 || clientPlayer2 != null)) {
         PlayerInfo playerInfo = this.getPlayerInfo(clientPlayer);
         if (playerInfo != null) {
            TargetHudScreenPos targetHudScreenPos = this.computeScreenPosition(
               sr, ((TargetHud)this.parentModule).projectedTargetPos, this.getHalfWidth(), this.getHalfHeight()
            );
            GlStateManager.pushMatrix();
            GlStateManager.scaled(1.0 / sr.getScale(), 1.0 / sr.getScale(), 1.0);
            GlStateManager.translatef(targetHudScreenPos.x, targetHudScreenPos.y, 0.0F);
            double scale2 = this.getScale();
            GlStateManager.scaled(scale2, scale2, 1.0);
            double easedProgress = this.toggleAnimation.getEasedProgress();
            if (this.toggleAnimation.getLinearProgress() < 1.0) {
               GlStateManager.scaled(easedProgress, easedProgress, 1.0);
            }

            this.drawHudContent(clientPlayer, playerInfo, sr);
            GlStateManager.popMatrix();
         }
      }
   }

   public abstract void drawHudContent(ClientPlayerEntity var1, PlayerInfo var2, Window var3);

   public double getScale() {
      return this.scale != null ? this.scale.getValue() : 1.0;
   }

   public void onTargetChanged(ClientPlayerEntity clientPlayer) {
      if (clientPlayer != null) {
         this.toggleAnimation
            .start(
               (int)((TargetHud)this.parentModule).animationTime.getValue(),
               AnimationUtil.parseEasingType(((TargetHud)this.parentModule).toggleAnimationMode.getSelectedValue()),
               1,
               true
            );
      } else {
         this.toggleAnimation
            .start(
               (int)((TargetHud)this.parentModule).animationTime.getValue(),
               AnimationUtil.parseEasingType(((TargetHud)this.parentModule).toggleAnimationMode.getSelectedValue()),
               0,
               true
            );
      }
   }

   public void updateHealthAnimation(ClientPlayerEntity clientPlayer, float f) {
      if (Integer.signum(this.lastTargetEntityId) == -1 || this.lastTargetEntityId != clientPlayer.getNetworkId()) {
         this.currentHealth = f;
         this.previousHealth = f;
      }

      if (this.currentHealth != f) {
         this.previousHealth = this.currentHealth;
         this.currentHealth = f;
         this.healthAnimation.start(400, EasingType.easeOutCubic, 1, false);
      }
   }

   public void recordLastTarget(ClientPlayerEntity clientPlayer) {
      if (clientPlayer != null) {
         this.lastTargetEntityId = clientPlayer.getNetworkId();
      }
   }

   public TargetHudScreenPos computeScreenPosition(Window sr, Vec3d vec, int n, int n2) {
      int n3;
      int n4;
      if (((TargetHud)this.parentModule).trackEntity.getValue()) {
         vec.x = vec.x + ((TargetHud)this.parentModule).trackX.getValue();
         n3 = n + (int)((mc.getRenderTarget().viewWidth - n * 2) * (vec.x / sr.getWidth()));
         n4 = n2 + (int)((mc.getRenderTarget().viewHeight - n2 * 2) * (vec.y / sr.getHeight()));
      } else {
         n3 = n + (int)((mc.getRenderTarget().viewWidth - n * 2) * (((TargetHud)this.parentModule).xCoord.getValue() / 100.0));
         n4 = n2 + (int)((mc.getRenderTarget().viewHeight - n2 * 2) * (((TargetHud)this.parentModule).yCoord.getValue() / 100.0));
      }

      return new TargetHudScreenPos(n3, n4);
   }

   public void drawPlayerHead(Identifier location, ClientPlayerEntity clientPlayer, boolean flag, int n, int n2, int n3) {
      mc.getTextureManager().bind(location);
      int n4 = 8 + (flag ? 8 : 0);
      int n5 = 8 * (flag ? -1 : 1);
      GuiElement.drawTexture(n, n2, 8.0F, n4, 8, n5, n3, n3, 64.0F, 64.0F);
   }

   public PlayerInfo getPlayerInfo(ClientPlayerEntity clientPlayer) {
      return clientPlayer == null ? null : mc.getNetworkHandler().getOnlinePlayer(clientPlayer.getUuid());
   }

   public boolean isUpsideDownPlayer(ClientPlayerEntity clientPlayer) {
      if (clientPlayer == null) {
         return false;
      }

      GameProfile gameProfile = clientPlayer.getGameProfile();
      return clientPlayer.isModelPartVisible(PlayerModelPart.CAPE) && (gameProfile.getName().equals("Dinnerbone") || gameProfile.getName().equals("Grumm"));
   }

   public float getPlayerHealth(ClientPlayerEntity clientPlayer) {
      return PlayerUtil.getPlayerHealthByMode(((TargetHud)this.parentModule).healthMode, clientPlayer);
   }
}
