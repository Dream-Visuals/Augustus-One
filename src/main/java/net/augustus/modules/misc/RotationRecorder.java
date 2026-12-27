package net.augustus.modules.misc;

import com.google.gson.ExclusionStrategy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.HashSet;
import java.util.stream.Stream;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMouseMove;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.misc.helper.RotationRecorderExclusionStrategy;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.options.RotationRecorderTargetOption;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.file.ClientPaths;
import net.augustus.utils.rotation.BezierRotationEngine;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class RotationRecorder extends Module implements TickListener, ClickListener, MouseMoveListener, PacketListener {
   private final BooleanValue createNewDatasetIfTargetIsNull = new BooleanValue(this, "Create new dataset if target is null", true);
   private final BooleanValue frameRecording = new BooleanValue(this, "FrameRecording", true);
   private final BooleanValue recordPredictions = (BooleanValue)new BooleanValue(this, "Record Predictions", false)
      .withVisibility(() -> this.isRecordPredictionsVisible());
   private final BooleanValue recordAura = (BooleanValue)new BooleanValue(this, "Record Aura", false).withVisibility(() -> this.isRecordAuraVisible());
   private final BooleanValue killAuraTarget = new BooleanValue(this, "KillAuraTarget", true);
   private final DoubleValue searchReach = new DoubleValue(this, "SearchReach", 7.0, 3.0, 10.0, 1).visibleWhen(() -> this.isSearchReachVisible());
   private final BooleanValue onlyOnClick;
   private final DoubleValue yawFov;
   private final DoubleValue pitchFov;
   private final MultiOptionSetting targets;
   private final TimeHelper timeHelper;
   private DataOutputStream outputStream;
   private int savedFramerateLimit;
   private BezierRotationEngine bezierRotationEngine;
   private Rotation lastRotation;
   private HashSet recordedEntityIds;
   private JsonArray recordedFrames;
   private Gson gson;
   private boolean velocityReceived;

   public RotationRecorder() {
      super("RotationRecorder", "DrehungsAufzeichner", new Color(252, 186, 3), Categorys.MISC);
      BooleanValue booleanValue3 = new BooleanValue(this, "OnlyOnClick", true);
      SettingVisibilityCondition condition4 = () -> !this.killAuraTarget.getValue();
      this.onlyOnClick = (BooleanValue)booleanValue3.withVisibility(condition4);
      this.yawFov = new DoubleValue(this, "YawFov", 90.0, 0.0, 180.0, 0).visibleWhen(() -> this.isYawFovVisible());
      this.pitchFov = new DoubleValue(this, "PitchFov", 90.0, 0.0, 180.0, 0).visibleWhen(() -> this.isPitchFovVisible());
      MultiOptionSetting multiOptionSetting = new MultiOptionSetting(this, "Targets", RotationRecorderTargetOption.values());
      SettingVisibilityCondition condition7 = () -> !this.killAuraTarget.getValue();
      this.targets = multiOptionSetting.visibleWhen(condition7);
      this.timeHelper = new TimeHelper();
      this.outputStream = null;
      this.savedFramerateLimit = 0;
      this.bezierRotationEngine = new BezierRotationEngine();
      this.recordedEntityIds = new HashSet();
      this.recordedFrames = null;
      RotationRecorderExclusionStrategy strategy = new RotationRecorderExclusionStrategy(this);
      this.gson = new GsonBuilder().setExclusionStrategies(new ExclusionStrategy[]{strategy}).create();
   }

   @Override
   public void onClientInit() {
      Augustus.getInstance().getModuleRegistry().getModules().remove(this);
      Augustus.getInstance().getModuleRegistry().getSortedModules().remove(this);
   }

   @Override
   public void onEnable() {
      this.finishAndCloseRecording();
      this.savedFramerateLimit = mc.f_58088711.f_35709851;
      mc.f_58088711.f_35709851 = 60;
   }

   @Override
   public void onDisable() {
      this.finishAndCloseRecording();
      mc.f_58088711.f_35709851 = this.savedFramerateLimit;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(19);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onTick() {
      if (!this.frameRecording.getValue()) {
         this.recordTickOrFrame(this.frameRecording.getValue());
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.f_58088711.f_16700522.m_70603120() || mc.f_58088711.f_16700522.getPressTime() > 0) {
         this.timeHelper.reset();
      }
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
   }

   @Override
   public void onPostMouseMove() {
      if (this.frameRecording.getValue()) {
         this.recordTickOrFrame(this.frameRecording.getValue());
      }
   }

   private void recordTickOrFrame(boolean flag) {
      C_74425583 entity = this.killAuraTarget.getValue() ? ClientManagers.moduleManager.killAura.target : this.findTargetEntity();
      if (entity == null) {
         if (this.createNewDatasetIfTargetIsNull.getValue() && this.outputStream != null) {
            this.finishAndCloseRecording();
         }
      } else {
         if (this.outputStream == null) {
            this.openNewRecordingFile();
         }

         if (flag) {
            this.recordRenderFrame(entity);
         } else {
            this.recordTickSnapshot(entity);
         }
      }
   }

   private void writeCompressedFrames() {
      try {
         this.outputStream.write(compressData(this.recordedFrames.toString().getBytes(StandardCharsets.UTF_8)));
         this.outputStream.flush();
         this.recordedFrames = null;
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   private static byte[] compressData(byte[] bytes) {
      Deflater deflater = new Deflater(9, true);
      deflater.setInput(bytes);
      deflater.finish();
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      byte[] bytes2 = new byte[1024];

      while (!deflater.finished()) {
         byteArrayOutputStream.write(bytes2, 0, deflater.deflate(bytes2));
      }

      return byteArrayOutputStream.toByteArray();
   }

   private void closeOutputStream() {
      try {
         this.outputStream.close();
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   private void recordRenderFrame(C_74425583 entity) {
      JsonObject json = new JsonObject();
      json.addProperty("ticksExisted", mc.f_28396371.f_41909716);
      json.addProperty("yaw", mc.f_28396371.f_80130373);
      json.addProperty("pitch", mc.f_28396371.f_03549461);
      C_94584382 interpolatedPos = mc.f_28396371.getInterpolatedPos(mc.getTimer().f_09102819);
      json.addProperty("playerX", interpolatedPos.f_96140729);
      json.addProperty("playerY", interpolatedPos.f_95060918);
      json.addProperty("playerZ", interpolatedPos.f_88390642);
      interpolatedPos = entity.getInterpolatedPos(mc.getTimer().f_09102819);
      json.addProperty("targetX", interpolatedPos.f_96140729);
      json.addProperty("targetY", interpolatedPos.f_95060918);
      json.addProperty("targetZ", interpolatedPos.f_88390642);
      this.recordedFrames.add(json);
   }

   private void recordTickSnapshot(C_74425583 entity) {
      if (entity.motionSnapshotHistory.size() != 0) {
         JsonObject json = new JsonObject();
         json.addProperty("ticksExisted", mc.f_28396371.f_41909716);
         json.addProperty("yaw", mc.f_28396371.f_80130373);
         json.addProperty("pitch", mc.f_28396371.f_03549461);
         json.addProperty("playerX", mc.f_28396371.f_78826675);
         json.addProperty("playerY", mc.f_28396371.f_31030949);
         json.addProperty("playerZ", mc.f_28396371.f_97691941);
         json.addProperty("targetX", entity.f_78826675);
         json.addProperty("targetY", entity.f_31030949);
         json.addProperty("targetZ", entity.f_97691941);
         json.addProperty("applyVelocity", this.velocityReceived);
         json.addProperty("AI_MOVESPEED", mc.f_28396371.m_77759738());
         json.addProperty("jumpMovementFactor", mc.f_28396371.f_12506421);
         json.addProperty("motionX", mc.f_28396371.f_24826402);
         json.addProperty("motionY", mc.f_28396371.f_35148123);
         json.addProperty("motionZ", mc.f_28396371.f_21201587);
         json.addProperty("isSprinting", mc.f_28396371.m_27780286());
         json.add("entityState", this.gson.toJsonTree(entity.motionSnapshotHistory.getFromEnd(0)));
         json.add("movementInput", this.gson.toJsonTree(mc.f_28396371.f_92990329));
         json.add("playerState", this.gson.toJsonTree(mc.f_28396371.extraSnapshotHistory.getFromEnd(0)));
         json.add("targetState", this.gson.toJsonTree(entity.positionHistory.getFromEnd(0)));
         this.recordedFrames.add(json);
         this.velocityReceived = false;
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof C_27971442) {
         if (((C_27971442)event.getPacket()).m_74342766() == mc.f_28396371.m_27036738()) {
            this.velocityReceived = true;
         }
      } else if (event.getPacket() instanceof C_04411667) {
         C_04411667 packet2 = (C_04411667)event.getPacket();
         if (Math.abs(packet2.getMotionX()) > 0.0F && Math.abs(packet2.getMotionY()) > 0.0F) {
            this.velocityReceived = true;
         }
      }
   }

   private void openNewRecordingFile() {
      this.recordedFrames = new JsonArray();
      this.velocityReceived = false;
      String str = ClientPaths.CLIENT_DIR + File.separator + "rotation";
      ClientFileUtil.ensureDirectory(str);

      try {
         File file = new File(str + File.separator + "data" + System.currentTimeMillis());
         file.createNewFile();
         this.outputStream = new DataOutputStream(Files.newOutputStream(file.toPath()));
      } catch (IOException e) {
         throw new RuntimeException(e);
      }
   }

   private void finishAndCloseRecording() {
      if (this.outputStream != null) {
         this.writeCompressedFrames();
         this.closeOutputStream();
         this.outputStream = null;
         this.recordedEntityIds.clear();
      }
   }

   private C_74425583 findTargetEntity() {
      if (mc.isNotInGui() && (!this.timeHelper.reached(1000L) || !this.onlyOnClick.getValue())) {
         Stream stream = mc.f_26407825.f_97717459.stream();
         stream = stream.filter(
            obj -> {
               if (obj instanceof C_74425583) {
                  boolean isSelected = RotationRecorderTargetOption.PLAYER.isSelected();
                  boolean isSelected2 = RotationRecorderTargetOption.MOB.isSelected();
                  boolean isSelected3 = RotationRecorderTargetOption.ANIMAL.isSelected();
                  boolean isSelected4 = RotationRecorderTargetOption.VILLAGER.isSelected();
                  boolean isSelected5 = RotationRecorderTargetOption.ARMOR_STAND.isSelected();
                  boolean isSelected6 = RotationRecorderTargetOption.INVISIBLE.isSelected();
                  boolean isSelected7 = RotationRecorderTargetOption.DEAD.isSelected();
                  if (CombatTargetUtil.isValidTarget(
                     (C_42232651)obj, isSelected, isSelected2, isSelected3, isSelected4, isSelected5, isSelected6, true, true, true, isSelected7, true
                  )) {
                     float realYaw = Augustus.getInstance().getYawPitchHelper().realYaw;
                     float realPitch = Augustus.getInstance().getYawPitchHelper().realPitch;
                     float[] floats = RotationUtil.getAngleDiffToEntityNearestPoint((C_42232651)obj, realYaw, realPitch);
                     return !(obj instanceof C_57778754)
                        && mc.f_28396371.getDistanceToEntityBox((C_42232651)obj) < this.searchReach.getValue()
                        && Math.abs(floats[0]) <= this.yawFov.getValue()
                        && Math.abs(floats[1]) <= this.pitchFov.getValue();
                  }
               }

               return false;
            }
         );
         Object[] array = stream.sorted(
               Comparator.comparingDouble(
                  obj2 -> {
                     if (obj2 instanceof C_74425583) {
                        float[] angleDiffToPos = RotationUtil.getAngleDiffToPos(
                           ((C_42232651)obj2).f_78826675,
                           ((C_42232651)obj2).f_31030949 + ((C_42232651)obj2).m_75246573(),
                           ((C_42232651)obj2).f_97691941,
                           Augustus.getInstance().getYawPitchHelper().realYaw,
                           Augustus.getInstance().getYawPitchHelper().realPitch
                        );
                        return Math.sqrt(angleDiffToPos[0] * angleDiffToPos[0] + angleDiffToPos[1] * angleDiffToPos[1]);
                     } else {
                        return 1000.0;
                     }
                  }
               )
            )
            .toArray();
         return array.length == 0 ? null : (C_74425583)array[0];
      } else {
         return null;
      }
   }

   public static byte[] decompressData(byte[] bytes) {
      try {
         Inflater inflater = new Inflater(true);
         inflater.setInput(bytes);
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         byte[] bytes2 = new byte[1024];

         while (!inflater.finished()) {
            byteArrayOutputStream.write(bytes2, 0, inflater.inflate(bytes2));
         }

         inflater.end();
         return byteArrayOutputStream.toByteArray();
      } catch (DataFormatException e) {
         return null;
      }
   }

   private boolean isPitchFovVisible() {
      return !this.killAuraTarget.getValue();
   }

   private boolean isYawFovVisible() {
      return !this.killAuraTarget.getValue();
   }

   private boolean isSearchReachVisible() {
      return !this.killAuraTarget.getValue();
   }

   private boolean isRecordAuraVisible() {
      return !this.frameRecording.getValue();
   }

   private boolean isRecordPredictionsVisible() {
      return !this.frameRecording.getValue();
   }
}
