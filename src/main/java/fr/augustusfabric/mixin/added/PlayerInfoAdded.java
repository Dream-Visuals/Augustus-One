package fr.augustusfabric.mixin.added;

import com.mojang.authlib.GameProfile;
import fr.augustusfabric.added.cls.client.network.NetworkPlayerInfo$DefaultSkinAvailableCallback;
import net.augustus.ClientManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_70759607.C_05019996;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_97147141.class)
public abstract class PlayerInfoAdded extends C_97147141 {
   protected PlayerInfoAdded() {
      super((com.mojang.authlib.GameProfile)null);
   }

   @Shadow @Final private com.mojang.authlib.GameProfile f_11218464;

   public String playerName;

   public String getPlayerName() {
      return this.playerName;
   }

   public void setLocationCape(C_22168528 location) {
      this.f_32335262 = location;
   }

   public void augustus$patch$PlayerInfo$registerTextures() {
      synchronized (this) {
         if (!this.f_91241503) {
            this.f_91241503 = true;
            GameProfile gameProfile2 = this.f_11218464;
            if (ClientManagers.moduleManager.customSkin.isToggled() && this.playerName.equals(Minecraft.m_20213497().f_69329575.m_46001946())) {
               C_22168528 selectedSkinTexture = ClientManagers.moduleManager.customSkin.getSelectedSkinTexture();
               if (selectedSkinTexture != null) {
                  this.f_66871996 = selectedSkinTexture;
                  this.f_16441553 = ClientManagers.moduleManager.customSkin.getSkinModelType();
               }
            }

            Minecraft.m_20213497().m_00917909().m_73851268(gameProfile2, new NetworkPlayerInfo$DefaultSkinAvailableCallback(this), true);
         }
      }
   }

   @Inject(method = "m_43711914()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$registerTextures$0(CallbackInfo ci) {
      this.augustus$patch$PlayerInfo$registerTextures();
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_70759607$C_05019996;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_05019996 value, CallbackInfo ci) {
      this.playerName = "";
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_70759607$C_05019996;)V", at = @At("RETURN"), require = 0)
   private void augustus$initFields$1(C_05019996 value, CallbackInfo ci) {
      this.playerName = this.f_11218464.getName();
   }

   @Inject(method = "<init>(Lcom/mojang/authlib/GameProfile;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$2(GameProfile gameProfile, CallbackInfo ci) {
      this.playerName = "";
   }

   @Inject(method = "<init>(Lcom/mojang/authlib/GameProfile;)V", at = @At("RETURN"), require = 0)
   private void augustus$initFields$3(GameProfile gameProfile, CallbackInfo ci) {
      this.playerName = this.f_11218464.getName();
   }
}
