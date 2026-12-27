package net.augustus.utils.rotation;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import net.augustus.Augustus;
import net.augustus.config.ClipboardConfigCodec;
import net.augustus.events.EventAIMoveSpeed;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.AIMoveSpeedListener;
import net.augustus.modules.misc.DummyAura;
import net.augustus.modules.misc.RotationRecorder;
import net.augustus.modules.misc.helper.RecordedTickFrame;
import net.augustus.modules.modes.killaura.unoise3.UNoise3CircleAimMode;
import net.augustus.modules.modes.killaura.unoise3.UNoise3RotationEngine;
import net.augustus.modules.modes.killaura.unoise3.UNoise3SettingContext;
import net.augustus.settings.Setting;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.DoubleSampleWindow;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.simulation.CachedPlayerPredictionProvider;
import net.augustus.utils.simulation.CachedTargetPredictionProvider;
import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.augustus.utils.simulation.SimulatedPlayerEntity;
import net.augustus.utils.simulation.SimulatedTargetEntity;
import net.augustus.utils.simulation.TrajectoryPredictionUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_94584382;

public class RotationParamBruteforcer implements AIMoveSpeedListener {
   private HashMap playerPredictionCache;
   private ArrayList<RecordedTickFrame> recordedFrames = new ArrayList();
   private HashMap targetPredictionCache = new HashMap();
   private float currentAiMoveSpeed;

   private JsonArray loadRecordedTicks(String str) throws IOException {
      byte[] bytes = RotationRecorder.decompressData(Files.readAllBytes(new File(str).toPath()));
      return new JsonParser().parse(new String(bytes, StandardCharsets.UTF_8)).getAsJsonArray();
   }

   @Override
   public void onAIMoveSpeed(EventAIMoveSpeed event) {
      event.setMoveSpeed(this.currentAiMoveSpeed);
   }

   public static HashMap getTargetPredictionCache(RotationParamBruteforcer rotationParamBruteforcer) {
      return rotationParamBruteforcer.targetPredictionCache;
   }

   public static HashMap getPlayerPredictionCache(RotationParamBruteforcer rotationParamBruteforcer) {
      return rotationParamBruteforcer.playerPredictionCache;
   }

   public RotationParamBruteforcer() throws IOException {
      this.playerPredictionCache = new HashMap();
      EventManager.getEventBus().subscribe(0, this);
      JsonArray array = this.loadRecordedTicks(
         "C:\\Users\\tobia\\AppData\\Roaming\\ElectricLauncher\\data\\data\\augustus\\augustus\\rotation\\standingtargetlegit"
      );
      Gson gson = new Gson();

      for (int i = 0; i < array.size(); i++) {
         JsonObject asJsonObject = array.get(i).getAsJsonObject();
         this.recordedFrames.add(gson.fromJson(asJsonObject, RecordedTickFrame.class));
      }

      ChatUtil.sendChat("Read " + array.size() + " ticks");
      double d = 10000.0;
      DoubleSampleWindow doubleSampleWindow = null;
      DummyAura dummyAura = null;

      for (int j = 0; j < 100; j++) {
         Object[] array2 = this.evaluateRandomConfig();
         DoubleSampleWindow doubleSampleWindow2 = (DoubleSampleWindow)array2[0];
         DummyAura dummyAura2 = (DummyAura)array2[1];
         double d2 = doubleSampleWindow2.mean();
         System.out.println("#" + j + " " + d2 + " " + doubleSampleWindow2.min() + " " + doubleSampleWindow2.max());
         if (d > d2) {
            d = d2;
            doubleSampleWindow = doubleSampleWindow2;
            dummyAura = dummyAura2;
         }
      }

      ClipboardConfigCodec.exportModule(dummyAura);
      ChatUtil.sendChat(
         "avg="
            + MathStatisticsUtil.roundToDecimalPlaces(doubleSampleWindow.mean(), 4)
            + " min="
            + MathStatisticsUtil.roundToDecimalPlaces(doubleSampleWindow.min(), 4)
            + " max="
            + MathStatisticsUtil.roundToDecimalPlaces(doubleSampleWindow.max(), 4)
      );
   }

   private Object[] evaluateRandomConfig() {
      Minecraft minecraft = Minecraft.m_20213497();
      SimulatedPlayerEntity simulatedPlayerEntity = new SimulatedPlayerEntity(
         minecraft, minecraft.f_26407825, minecraft.m_55181026(), minecraft.f_28396371.m_82713258()
      );
      SimulatedTargetEntity simulatedTargetEntity = new SimulatedTargetEntity(minecraft.f_26407825);
      DummyAura dummyAura = new DummyAura();
      SettingGroup randomizeGroup = new SettingGroup(dummyAura, "Randomize");
      UNoise3SettingContext uNoise3SettingContext = new UNoise3SettingContext(dummyAura, randomizeGroup);
      UNoise3RotationEngine uNoise3RotationEngine = new UNoise3RotationEngine(uNoise3SettingContext, () -> true);

      for (Setting setting : Augustus.getInstance().getSettingManager().getSettings()) {
         if (setting.getParentModule() == dummyAura) {
            setting.randomize();
         }
      }

      TrajectoryPredictionUtil.playerPredictionProvider = new CachedPlayerPredictionProvider(this, simulatedPlayerEntity);
      TrajectoryPredictionUtil.targetPredictionProvider = new CachedTargetPredictionProvider(this, simulatedPlayerEntity, simulatedTargetEntity);
      uNoise3RotationEngine.suppressTrailLogging = true;
      RecordedTickFrame recordedTickFrame = (RecordedTickFrame)this.recordedFrames.get(0);
      float f = C_45510667.m_83449261(recordedTickFrame.yaw);
      float pitch = recordedTickFrame.pitch;
      simulatedPlayerEntity.prevReportedYaw = simulatedPlayerEntity.f_65100635 = f;
      simulatedPlayerEntity.prevReportedPitch = simulatedPlayerEntity.f_61765645 = pitch;
      DoubleSampleWindow doubleSampleWindow = new DoubleSampleWindow(this.recordedFrames.size());
      RecordedTickFrame recordedTickFrame2 = (RecordedTickFrame)this.recordedFrames.get(0);

      for (RecordedTickFrame recordedTickFrame3 : this.recordedFrames) {
         simulatedPlayerEntity.f_41909716 = recordedTickFrame3.ticksExisted;
         simulatedPlayerEntity.f_47825615 = recordedTickFrame3.playerState.onGround;
         simulatedPlayerEntity.f_24826402 = recordedTickFrame3.motionX;
         simulatedPlayerEntity.f_35148123 = recordedTickFrame3.motionY;
         simulatedPlayerEntity.f_21201587 = recordedTickFrame3.motionZ;
         simulatedPlayerEntity.f_12506421 = recordedTickFrame3.jumpMovementFactor;
         simulatedPlayerEntity.m_48388745(recordedTickFrame3.isSprinting);
         simulatedPlayerEntity.m_70517412(recordedTickFrame3.playerX, recordedTickFrame3.playerY, recordedTickFrame3.playerZ);
         this.currentAiMoveSpeed = recordedTickFrame3.AI_MOVESPEED;
         simulatedTargetEntity.f_78826675 = recordedTickFrame3.targetX;
         simulatedTargetEntity.f_31030949 = recordedTickFrame3.targetY;
         simulatedTargetEntity.f_97691941 = recordedTickFrame3.targetZ;
         PlayerTickSnapshot playerState = recordedTickFrame3.playerState;
         simulatedPlayerEntity.extraSnapshotHistory.add(playerState);
         simulatedPlayerEntity.f_92990329 = recordedTickFrame3.movementInput;
         C_94584382 targetState = recordedTickFrame3.targetState;
         simulatedTargetEntity.positionHistory.add(targetState);
         EntityMotionSnapshot entityState = recordedTickFrame3.entityState;
         simulatedTargetEntity.motionSnapshotHistory.add(entityState);
         if (recordedTickFrame3.applyVelocity) {
            double d = simulatedPlayerEntity.f_41909716 + 1;
            uNoise3RotationEngine.uNoise3PredictionScheduler.uNoise3MovementFilter.inaccuracyWindow.add(d);
         }

         double d2 = 0.0;
         Rotation rotation = uNoise3RotationEngine.computeRotation(
            simulatedTargetEntity, simulatedPlayerEntity, f, pitch, 0.0, d2, (C_94584382)null, (C_94584382)null
         );
         float f2 = f;
         float f3 = pitch;
         f = rotation.yaw;
         pitch = rotation.pitch;
         double shortestSignedAngleDelta = EntityBoundsUtil.getShortestSignedAngleDelta(f2, f);
         double d5 = pitch - f3;
         double d6 = EntityBoundsUtil.getShortestSignedAngleDelta(C_45510667.m_26112402(recordedTickFrame2.yaw), C_45510667.m_26112402(recordedTickFrame3.yaw));
         double d7 = recordedTickFrame3.pitch - recordedTickFrame2.pitch;
         double d8 = shortestSignedAngleDelta - d6;
         double d9 = d5 - d7;
         doubleSampleWindow.add(Math.sqrt(d8 * d8 + d9 * d9));
      }

      ArrayList<Setting> list = new ArrayList();

      for (Setting setting2 : Augustus.getInstance().getSettingManager().getSettings()) {
         if (setting2.getParentModule() == dummyAura) {
            list.add(setting2);
         }
      }

      for (Setting setting3 : list) {
         Augustus.getInstance().getSettingManager().getSettings().remove(setting3);
      }

      UNoise3CircleAimMode.clearInstances();
      return new Object[]{doubleSampleWindow, dummyAura};
   }
}
