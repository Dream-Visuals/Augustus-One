package fr.augustusfabric.added.cls.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import fr.augustusfabric.added.PlayerInfoStatics;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_30227151.C_70826231;

public class NetworkPlayerInfo$DefaultSkinAvailableCallback implements C_70826231 {
   public final C_97147141 networkPlayerInfo;

   public void m_56425081(Type type, C_22168528 location, MinecraftProfileTexture minecraftProfileTexture) {
      switch (type) {
         case SKIN:
            PlayerInfoStatics.setLocationSkinInternal(this.networkPlayerInfo, location);
            if (ClientManagers.moduleManager.protector.isToggled()) {
               PlayerInfoStatics.setLocationSkinInternal(this.networkPlayerInfo, Augustus.getInstance().getProtectorManager().getNextProtectorSkin());
            }

            if (ClientManagers.moduleManager.customSkin.isToggled()
               && PlayerInfoStatics.getPlayerName(this.networkPlayerInfo).equals(Minecraft.m_20213497().f_69329575.m_46001946())) {
               C_22168528 selectedSkinTexture = ClientManagers.moduleManager.customSkin.getSelectedSkinTexture();
               if (selectedSkinTexture != null) {
                  PlayerInfoStatics.setLocationSkinInternal(this.networkPlayerInfo, selectedSkinTexture);
                  PlayerInfoStatics.assignSkinType(this.networkPlayerInfo, ClientManagers.moduleManager.customSkin.getSkinModelType());
               }
            } else {
               PlayerInfoStatics.assignSkinType(this.networkPlayerInfo, minecraftProfileTexture.getMetadata("model"));
               if (PlayerInfoStatics.getSkinTypeInternal(this.networkPlayerInfo) == null) {
                  PlayerInfoStatics.assignSkinType(this.networkPlayerInfo, "default");
               }
            }
            break;
         case CAPE:
            if (!ClientManagers.moduleManager.protector.isToggled()) {
               PlayerInfoStatics.setLocationCapeInternal(this.networkPlayerInfo, location);
            }
      }
   }

   public NetworkPlayerInfo$DefaultSkinAvailableCallback(C_97147141 networkPlayerInfo2) {
      this.networkPlayerInfo = networkPlayerInfo2;
   }
}
