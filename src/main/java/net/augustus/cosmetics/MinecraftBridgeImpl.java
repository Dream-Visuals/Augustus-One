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
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class MinecraftBridgeImpl implements MinecraftBridge {
   @Override
   public AbstractCosmeticRenderer createCosmeticRenderer() {
      return new PlayerCosmeticRenderer();
   }

   public UUID[] getLoadedPlayerUuids() {
      if (Minecraft.getInstance().world == null) {
         return new UUID[0];
      }

      List playerEntities = Minecraft.getInstance().world.players;
      UUID[] uuids = new UUID[playerEntities.size()];

      for (int i = 0; i < uuids.length; i++) {
         uuids[i] = ((PlayerEntity)playerEntities.get(i)).getUuid();
      }

      return uuids;
   }

   @Override
   public boolean joinServer(String str) {
      Minecraft minecraft = Minecraft.getInstance();
      Session session = minecraft.getSession();
      if (session == null) {
         return false;
      }

      try {
         minecraft.getSessionService().joinServer(session.getProfile(), session.getAccessToken(), str);
         return true;
      } catch (Exception e) {
         return false;
      }
   }

   @Override
   public String getUsername() {
      Session session = Minecraft.getInstance().getSession();
      return session != null ? session.getUsername() : "";
   }

   @Override
   public void bindTexture(int n) {
      GlStateManager.bindTexture(n);
   }

   public boolean isInWorld() {
      return Minecraft.getInstance().world != null;
   }

   public boolean isScreenOpen(String str) {
      Screen currentScreen = Minecraft.getInstance().screen;
      return currentScreen != null && currentScreen.getClass().getSimpleName().equals(str);
   }

   @Override
   public void onTick(int n) {
   }

   public boolean isNoScreenOpen() {
      return Minecraft.getInstance().screen == null;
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
      Minecraft minecraft = Minecraft.getInstance();
      if (flag && minecraft.getCamera() != null) {
         uuid = minecraft.getCamera().getUuid();
      } else if (minecraft.getSession() != null && minecraft.getSession().getProfile() != null) {
         uuid = minecraft.getSession().getProfile().getId();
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
