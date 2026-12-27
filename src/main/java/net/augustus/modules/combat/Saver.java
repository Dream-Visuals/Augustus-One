package net.augustus.modules.combat;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.File;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.file.ClientPaths;

public class Saver extends Module implements TickListener {
   private JsonArray recordedRotations = new JsonArray();

   public Saver() {
      super("Saver", "Saver", Color.YELLOW, Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
      this.recordedRotations = new JsonArray();
   }

   @Override
   public void onDisable() {
      ClientFileUtil.writeJsonArray(ClientPaths.CLIENT_DIR + File.separator + "datatest", System.currentTimeMillis() + ".json", this.recordedRotations);
      this.recordedRotations = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onLateTick() {
      if (mc.player != null) {
         this.recordedRotations.add(this.captureRotationJson());
      }
   }

   private JsonObject captureRotationJson() {
      JsonObject json = new JsonObject();
      json.addProperty("Yaw", mc.player.yaw);
      json.addProperty("Pitch", mc.player.pitch);
      return json;
   }
}
