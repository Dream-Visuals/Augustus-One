package net.augustus.modules.modes.targethud;

import com.mojang.authlib.GameProfile;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.render.TargetHud;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.animation.EasingType;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_88812351;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97147141;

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

   public void renderTargetHud(C_23527099 clientPlayer, C_23527099 clientPlayer2, C_43718703 sr) {
      if (clientPlayer != null && (this.toggleAnimation.getLinearProgress() != 1.0 || clientPlayer2 != null)) {
         C_97147141 playerInfo = this.getPlayerInfo(clientPlayer);
         if (playerInfo != null) {
            TargetHudScreenPos targetHudScreenPos = this.computeScreenPosition(
               sr, ((TargetHud)this.parentModule).projectedTargetPos, this.getHalfWidth(), this.getHalfHeight()
            );
            C_37925375.m_55305366();
            C_37925375.m_55521633(1.0 / sr.m_51467571(), 1.0 / sr.m_51467571(), 1.0);
            C_37925375.m_36201038(targetHudScreenPos.x, targetHudScreenPos.y, 0.0F);
            double scale2 = this.getScale();
            C_37925375.m_55521633(scale2, scale2, 1.0);
            double easedProgress = this.toggleAnimation.getEasedProgress();
            if (this.toggleAnimation.getLinearProgress() < 1.0) {
               C_37925375.m_55521633(easedProgress, easedProgress, 1.0);
            }

            this.drawHudContent(clientPlayer, playerInfo, sr);
            C_37925375.m_23590488();
         }
      }
   }

   public abstract void drawHudContent(C_23527099 value, C_97147141 value2, C_43718703 value3);

   public double getScale() {
      return this.scale != null ? this.scale.getValue() : 1.0;
   }

   public void onTargetChanged(C_23527099 clientPlayer) {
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

   public void updateHealthAnimation(C_23527099 clientPlayer, float f) {
      if (Integer.signum(this.lastTargetEntityId) == -1 || this.lastTargetEntityId != clientPlayer.m_27036738()) {
         this.currentHealth = f;
         this.previousHealth = f;
      }

      if (this.currentHealth != f) {
         this.previousHealth = this.currentHealth;
         this.currentHealth = f;
         this.healthAnimation.start(400, EasingType.easeOutCubic, 1, false);
      }
   }

   public void recordLastTarget(C_23527099 clientPlayer) {
      if (clientPlayer != null) {
         this.lastTargetEntityId = clientPlayer.m_27036738();
      }
   }

   public TargetHudScreenPos computeScreenPosition(C_43718703 sr, C_94584382 vec, int n, int n2) {
      int n3;
      int n4;
      if (((TargetHud)this.parentModule).trackEntity.getValue()) {
         vec.f_96140729 = vec.f_96140729 + ((TargetHud)this.parentModule).trackX.getValue();
         n3 = n + (int)((mc.m_17688331().f_18064323 - n * 2) * (vec.f_96140729 / sr.m_39119333()));
         n4 = n2 + (int)((mc.m_17688331().f_76989541 - n2 * 2) * (vec.f_95060918 / sr.m_16103615()));
      } else {
         n3 = n + (int)((mc.m_17688331().f_18064323 - n * 2) * (((TargetHud)this.parentModule).xCoord.getValue() / 100.0));
         n4 = n2 + (int)((mc.m_17688331().f_76989541 - n2 * 2) * (((TargetHud)this.parentModule).yCoord.getValue() / 100.0));
      }

      return new TargetHudScreenPos(n3, n4);
   }

   public void drawPlayerHead(C_22168528 location, C_23527099 clientPlayer, boolean flag, int n, int n2, int n3) {
      mc.m_65924382().m_69671809(location);
      int n4 = 8 + (flag ? 8 : 0);
      int n5 = 8 * (flag ? -1 : 1);
      C_29058632.m_83816474(n, n2, 8.0F, n4, 8, n5, n3, n3, 64.0F, 64.0F);
   }

   public C_97147141 getPlayerInfo(C_23527099 clientPlayer) {
      return clientPlayer == null ? null : mc.m_55181026().m_00890679(clientPlayer.m_90846921());
   }

   public boolean isUpsideDownPlayer(C_23527099 clientPlayer) {
      if (clientPlayer == null) {
         return false;
      } else {
         GameProfile gameProfile = clientPlayer.m_37763343();
         return clientPlayer.m_05104748(C_88812351.f_22798232) && (gameProfile.getName().equals("Dinnerbone") || gameProfile.getName().equals("Grumm"));
      }
   }

   public float getPlayerHealth(C_23527099 clientPlayer) {
      return PlayerUtil.getPlayerHealthByMode(((TargetHud)this.parentModule).healthMode, clientPlayer);
   }
}
