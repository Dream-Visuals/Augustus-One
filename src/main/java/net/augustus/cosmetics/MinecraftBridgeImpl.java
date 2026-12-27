package net.augustus.cosmetics;

import java.util.List;
import java.util.UUID;
import net.augustus.Augustus;
import net.augustus.cosmetics.model.CosmeticModelLoader;
import net.augustus.cosmetics.model.MinecraftCosmeticModelLoader;
import net.augustus.cosmetics.render.AbstractCosmeticRenderer;
import net.augustus.cosmetics.render.GlMatrixTransformBridge;
import net.augustus.cosmetics.render.MatrixTransformBridge;
import net.augustus.cosmetics.render.PlayerCosmeticRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87604186;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class MinecraftBridgeImpl implements MinecraftBridge {
   @Override
   public AbstractCosmeticRenderer createCosmeticRenderer() {
      return new PlayerCosmeticRenderer();
   }

   public UUID[] getLoadedPlayerUuids() {
      if (Minecraft.m_20213497().f_26407825 == null) {
         return new UUID[0];
      } else {
         List playerEntities = Minecraft.m_20213497().f_26407825.f_51003174;
         UUID[] uuids = new UUID[playerEntities.size()];

         for (int i = 0; i < uuids.length; i++) {
            uuids[i] = ((C_40996800)playerEntities.get(i)).m_90846921();
         }

         return uuids;
      }
   }

   @Override
   public boolean joinServer(String str) {
      Minecraft minecraft = Minecraft.m_20213497();
      C_87604186 session = minecraft.m_69521290();
      if (session == null) {
         return false;
      } else {
         try {
            minecraft.m_00670264().joinServer(session.m_57854410(), session.m_50076801(), str);
            return true;
         } catch (Exception e) {
            return false;
         }
      }
   }

   @Override
   public String getUsername() {
      C_87604186 session = Minecraft.m_20213497().m_69521290();
      return session != null ? session.m_46001946() : "";
   }

   @Override
   public void bindTexture(int n) {
      C_37925375.m_20466433(n);
   }

   public boolean isInWorld() {
      return Minecraft.m_20213497().f_26407825 != null;
   }

   public boolean isScreenOpen(String str) {
      C_85740840 currentScreen = Minecraft.m_20213497().f_70816363;
      return currentScreen != null && currentScreen.getClass().getSimpleName().equals(str);
   }

   @Override
   public void onTick(int n) {
   }

   public boolean isNoScreenOpen() {
      return Minecraft.m_20213497().f_70816363 == null;
   }

   public boolean isMouseButtonDown(int n) {
      return Mouse.isButtonDown(n);
   }

   public MatrixTransformBridge getMatrixBridge() {
      return GlMatrixTransformBridge.getInstance();
   }

   @Override
   public UUID getPlayerUuid(boolean flag) {
      UUID uuid = null;
      Minecraft minecraft = Minecraft.m_20213497();
      if (flag && minecraft.m_67314413() != null) {
         uuid = minecraft.m_67314413().m_90846921();
      } else if (minecraft.m_69521290() != null && minecraft.m_69521290().m_57854410() != null) {
         uuid = minecraft.m_69521290().m_57854410().getId();
      }

      return uuid != null ? uuid : UUID.fromString("00000000-0000-0000-0000-000000000000");
   }

   @Override
   public boolean isKeyDown(int n) {
      return Keyboard.isKeyDown(n);
   }

   @Override
   public CosmeticModelLoader createModelLoader() {
      return new MinecraftCosmeticModelLoader();
   }

   @Override
   public int getScrollDelta() {
      return Augustus.getInstance().getMouseWheelTracker().accumulatedDelta;
   }
}
