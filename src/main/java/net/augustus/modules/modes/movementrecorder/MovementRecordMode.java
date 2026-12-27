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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_54206210;
import net.minecraft.unmapped.C_94584382;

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
   private final ArrayList<RecordedMovementInput> recordedInputs = new ArrayList();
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
      mc.getTimer().f_18308006 = 1.0F;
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

         for (RecordedMovementInput recordedMovementInput2 : this.recordedInputs) {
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
         C_54206210 movementInput = mc.f_28396371.f_92990329;
         float moveForward = movementInput.f_81168741;
         this.recordedMovementInput.setForward(moveForward);
         float moveStrafe = movementInput.f_54482307;
         this.recordedMovementInput.setStrafe(moveStrafe);
         boolean sneak = movementInput.f_28813338;
         this.recordedMovementInput.setSneaking(sneak);
         boolean jump = movementInput.f_92317429;
         this.recordedMovementInput.setJumping(jump);
         this.recordedMovementInput.setSprinting(mc.f_28396371.m_27780286());
         if (this.recordingStarted
            || movementInput.f_81168741 != 0.0F
            || movementInput.f_54482307 != 0.0F
            || movementInput.f_92317429
            || movementInput.f_28813338) {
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
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721) {
         this.resetRecording();
      } else if (packet instanceof C_24866764) {
         C_24866764 packet2 = (C_24866764)packet;
         if (new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941)
               .m_74339345(new C_94584382(packet2.m_08637855(), packet2.m_74552989(), packet2.m_29318203()))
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

      float rotationYaw = mc.f_28396371.f_80130373;
      this.recordedMovementInput.setYaw(rotationYaw);
      float rotationPitch = mc.f_28396371.f_03549461;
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
