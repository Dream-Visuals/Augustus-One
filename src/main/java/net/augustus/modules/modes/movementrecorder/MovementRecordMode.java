package net.augustus.modules.modes.movementrecorder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.MovementRecorder;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.property.codec.JsonCodecRegistryHolder;
import net.augustus.utils.file.ClientFileUtil;
import net.minecraft.client.entity.living.player.Input;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Vec3d;

public class MovementRecordMode extends AbstractMovementRecorderMode implements TickListener, PacketListener, UpdateListener {
   private final BooleanValue recordDebug = (BooleanValue)((BooleanValue)((BooleanValue)new BooleanValue(
               this.parentModule, "RecordDebug", true, this.modeSetting
            )
            .withDisplayName("Debug"))
         .withVisibility(() -> this.isSelected()))
      .markVisualOnly();
   private final DoubleValue minTeleportDistanceToResetRecording = (DoubleValue)new DoubleValue(
         this.parentModule, "Min teleport distance to reset recording", 0.0, 0.0, 1.0, 2
      )
      .visibleWhen(() -> this.isSelected())
      .markVisualOnly();
   private final ArrayList recordedInputs = new ArrayList();
   private RecordedMovementInput recordedMovementInput = null;
   private boolean recordingStarted = false;
   private JsonObject recordingJson = null;

   public MovementRecordMode(MovementRecorder movementRecorder, SettingGroup doubleValue) {
      super(movementRecorder, doubleValue, "Record");
      ClientFileUtil.ensureDirectory(MovementRecorder.RECORDINGS_DIR);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
      this.resetRecording();
      mc.getTimer().tpsScale = 1.0F;
   }

   @Override
   public void onDisable() {
      this.saveRecording();
      this.resetRecording();
   }

   private void saveRecording() {
      if (this.recordingJson == null) {
         ((MovementRecorder)this.parentModule).sendChatMessage("Failed to save");
      } else {
         JsonArray array = new JsonArray();

         for (RecordedMovementInput recordedMovementInput2 : (Iterable<RecordedMovementInput>)(Iterable)this.recordedInputs) {
            array.add(recordedMovementInput2.toJson());
         }

         this.recordingJson.add("InputObjects", array);
         ClientFileUtil.writeJsonObject(MovementRecorder.RECORDINGS_DIR, System.currentTimeMillis() + ".json", this.recordingJson);
         this.resetRecording();
      }
   }

   @Override
   public void onPostUpdate() {
      if (this.recordedMovementInput != null) {
         Input movementInput = mc.player.input;
         float moveForward = movementInput.movementForward;
         this.recordedMovementInput.setForward(moveForward);
         float moveStrafe = movementInput.movementSideways;
         this.recordedMovementInput.setStrafe(moveStrafe);
         boolean sneak = movementInput.sneaking;
         this.recordedMovementInput.setSneaking(sneak);
         boolean jump = movementInput.jumping;
         this.recordedMovementInput.setJumping(jump);
         this.recordedMovementInput.setSprinting(mc.player.isSprinting());
         if (this.recordingStarted
            || movementInput.movementForward != 0.0F
            || movementInput.movementSideways != 0.0F
            || movementInput.jumping
            || movementInput.sneaking) {
            if (this.recordingJson == null) {
               this.recordingJson = this.createRecordingHeader();
            }

            this.recordingStarted = true;
            this.recordedInputs.add(this.recordedMovementInput.copy());
            if (this.recordDebug.getValue()) {
               ((MovementRecorder)this.parentModule).sendChatMessage(this.recordedMovementInput.toString());
            }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerRespawnS2CPacket) {
         this.resetRecording();
      } else if (packet instanceof PlayerMoveS2CPacket) {
         PlayerMoveS2CPacket packet2 = (PlayerMoveS2CPacket)packet;
         if (new Vec3d(mc.player.x, mc.player.y, mc.player.z).distanceTo(new Vec3d(packet2.getX(), packet2.getY(), packet2.getZ()))
            >= this.minTeleportDistanceToResetRecording.getValue()) {
            this.resetRecording();
         }
      }
   }

   @Override
   public void onTick() {
      if (this.recordedMovementInput == null) {
         this.recordedMovementInput = new RecordedMovementInput();
      }

      float rotationYaw = mc.player.yaw;
      this.recordedMovementInput.setYaw(rotationYaw);
      float rotationPitch = mc.player.pitch;
      this.recordedMovementInput.setPitch(rotationPitch);
   }

   private void resetRecording() {
      this.recordingJson = null;
      this.recordingStarted = false;
      this.recordedInputs.clear();
      this.recordedMovementInput = null;
   }

   private JsonObject createRecordingHeader() {
      List list = this.captureSurroundingBlocks();
      JsonObject json = new JsonObject();
      JsonCodecRegistryHolder.GSON_SERIALIZER_PROVIDER.getBooleanListCodec().writeList("Blocks", list, json);
      return json;
   }
}
