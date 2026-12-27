package net.augustus.modules.misc;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import fr.augustusfabric.added.BoxStatics;
import java.awt.Color;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import net.augustus.Augustus;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.misc.helper.RecordedTickFrame;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.BoundedHistoryList;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.math.DoubleSampleWindow;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.HitboxAngleUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.opengl.GL11;

public class RotationRenderer extends Module implements RenderListener, TickListener {
   private final BooleanValue recordedPredictions = new BooleanValue(this, "Recorded Predictions", false);
   private final BooleanValue recordedAura = new BooleanValue(this, "Recorded Aura", false);
   private ArrayList playerPositions = new ArrayList();
   private ArrayList targetPositions = new ArrayList();
   public ArrayList recordedRotations = new ArrayList();
   public double playbackIndex = 0.0;
   private C_94584382 originOffset;
   private long lastRenderTimeMs;
   private int lastFlooredTickIndex = 0;

   public RotationRenderer() {
      super("RotationRenderer", "RotationsAnzeiger", Color.BLACK, Categorys.MISC);
   }

   @Override
   public void onClientInit() {
      Augustus.getInstance().getModuleRegistry().getModules().remove(this);
      Augustus.getInstance().getModuleRegistry().getSortedModules().remove(this);
   }

   @Override
   public void onEnable() {
      if (mc.f_26407825 == null) {
         this.toggle();
      } else {
         FileDialog fileDialog = new FileDialog((Frame)null);
         fileDialog.setVisible(true);
         File file = new File(fileDialog.getDirectory() + fileDialog.getFile());

         try {
            this.recordedRotations.clear();
            this.playerPositions.clear();
            this.targetPositions.clear();
            JsonArray array = this.loadRecordingJson(file);
            Gson gson = new Gson();
            ArrayList<RecordedTickFrame> list = new ArrayList();

            for (int i = 0; i < array.size(); i++) {
               list.add(gson.fromJson(array.get(i).getAsJsonObject(), RecordedTickFrame.class));
            }

            for (RecordedTickFrame recordedTickFrame : list) {
               this.recordedRotations.add(new double[]{recordedTickFrame.yaw, recordedTickFrame.pitch});
               this.playerPositions.add(new C_94584382(recordedTickFrame.playerX, recordedTickFrame.playerY, recordedTickFrame.playerZ));
               this.targetPositions.add(new C_94584382(recordedTickFrame.targetX, recordedTickFrame.targetY, recordedTickFrame.targetZ));
            }

            this.originOffset = ((C_94584382)this.targetPositions.get(0)).m_88858529(0.0, -100.0, 0.0);
            this.playbackIndex = 0.0;
            this.sendChatMessage("Loaded " + this.recordedRotations.size() + " ticks!");
         } catch (Throwable e) {
            e.printStackTrace();
            this.toggle();
         }
      }
   }

   private JsonArray loadRecordingJson(File file) throws IOException {
      byte[] bytes = RotationRecorder.decompressData(Files.readAllBytes(file.toPath()));
      return new JsonParser().parse(new String(bytes, StandardCharsets.UTF_8)).getAsJsonArray();
   }

   @Override
   public void onDisable() {
      this.playerPositions.clear();
      this.targetPositions.clear();
      this.recordedRotations.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEarlyTick() {
      if (mc.f_70816363 != null) {
         mc.f_28396371.f_35148123 = 0.0;
      } else {
         mc.f_58088711.f_15607202.setPressed(false);
         mc.f_58088711.f_46759128.setPressed(false);
         mc.f_58088711.f_20678369.setPressed(false);
         mc.f_58088711.f_25268871.setPressed(false);
         mc.f_58088711.f_89071996.setPressed(false);
         mc.f_58088711.f_94470987.setPressed(false);
         double d = mc.f_28396371.f_80130373 + 90.0F;
         boolean flag = false;
         boolean isKeyDown = KeyboardInputUtil.isKeyDown(mc.f_58088711.f_15607202.m_31350030());
         boolean isKeyDown2 = KeyboardInputUtil.isKeyDown(mc.f_58088711.f_46759128.m_31350030());
         if (isKeyDown) {
            flag = true;
         }

         if (isKeyDown2) {
            d -= 180.0;
            flag = true;
         }

         if (KeyboardInputUtil.isKeyDown(mc.f_58088711.f_20678369.m_31350030())) {
            if (!isKeyDown2) {
               d -= isKeyDown ? 45.0 : 90.0;
            } else {
               d += 45.0;
            }

            flag = true;
         }

         if (KeyboardInputUtil.isKeyDown(mc.f_58088711.f_25268871.m_31350030())) {
            if (!isKeyDown2) {
               d += isKeyDown ? 45.0 : 90.0;
            } else {
               d -= 45.0;
            }

            flag = true;
         }

         mc.f_28396371.f_35148123 = 0.0;
         if (KeyboardInputUtil.isKeyDown(mc.f_58088711.f_89071996.m_31350030())) {
            mc.f_28396371.f_35148123 -= 0.05;
         }

         if (KeyboardInputUtil.isKeyDown(mc.f_58088711.f_94470987.m_31350030())) {
            mc.f_28396371.f_35148123 += 0.05;
         }

         if (flag) {
            double d2 = Math.cos(Math.toRadians(d)) * 0.8944271909999159 / 10.0;
            double d3 = Math.sin(Math.toRadians(d)) * 0.8944271909999159 / 10.0;
            mc.f_28396371.f_24826402 = d2;
            mc.f_28396371.f_21201587 = d3;
         } else {
            mc.f_28396371.f_24826402 = 0.0;
            mc.f_28396371.f_21201587 = 0.0;
         }
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      long currentTimeMs = System.currentTimeMillis();
      if (KeyboardInputUtil.isKeyDown(203)) {
         this.playbackIndex = this.playbackIndex - (currentTimeMs - this.lastRenderTimeMs) / 200.0;
      }

      if (KeyboardInputUtil.isKeyDown(205)) {
         this.playbackIndex = this.playbackIndex + (currentTimeMs - this.lastRenderTimeMs) / 200.0;
      }

      this.playbackIndex = C_45510667.m_07556073(this.playbackIndex, 0.0, this.playerPositions.size() - 1);
      boolean flag = this.lastFlooredTickIndex != Math.floor(this.playbackIndex);
      this.lastFlooredTickIndex = (int)Math.floor(this.playbackIndex);
      this.lastRenderTimeMs = currentTimeMs;
      RenderUtil.begin3DRender();
      GL11.glPushMatrix();
      GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
      C_37925375.m_64365553(0.0F, 0.0F, 0.0F, 1.0F);
      GL11.glBegin(7);
      GL11.glVertex3d(-100.0, 90.0, -100.0);
      GL11.glVertex3d(-100.0, 90.0, 100.0);
      GL11.glVertex3d(100.0, 90.0, 100.0);
      GL11.glVertex3d(100.0, 90.0, -100.0);
      GL11.glEnd();
      int n = 0;

      for (int i = Math.max((int)this.playbackIndex - 10, 0); i < Math.min(Math.ceil(this.playbackIndex) - 1.0, (double)this.recordedRotations.size()); i++) {
         double[] doubles = (double[])this.recordedRotations.get(i);
         C_94584382 lookVector = RotationUtil.getLookVector((float)doubles[1], (float)doubles[0]);
         C_94584382 vec = ((C_94584382)this.playerPositions.get(i)).m_70240096(this.originOffset).m_88858529(0.0, 1.62, 0.0);
         C_94584382 vec2 = ((C_94584382)this.targetPositions.get(i)).m_70240096(this.originOffset);
         C_94584382 vec3 = vec.m_88217972(lookVector.scale(6.0));
         C_94584382 vec4 = vec.m_88217972(lookVector.scale(0.1));
         C_82690114 box = EntityBoundsUtil.createPlayerBoundingBox(vec2, true);
         float f2 = n / 20.0F;
         if (n >= 18) {
            f2 *= 0.1F;
         }

         if (n == 17) {
            f2 *= 0.05F;
         }

         if (n < 17) {
            f2 *= 0.01F;
         }

         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, f2);
         GL11.glBegin(3);
         GL11.glVertex3d(vec.f_96140729, vec.f_95060918, vec.f_88390642);
         GL11.glVertex3d(vec3.f_96140729, vec3.f_95060918, vec3.f_88390642);
         GL11.glEnd();
         C_37925375.m_64365553(1.0F, 0.0F, 0.0F, f2);
         GL11.glBegin(3);
         GL11.glVertex3d(vec.f_96140729, vec.f_95060918, vec.f_88390642);
         GL11.glVertex3d(vec4.f_96140729, vec4.f_95060918, vec4.f_88390642);
         GL11.glEnd();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, f2);
         RenderUtil.drawOutlinedBoundingBox(box);
         n++;
      }

      int n2 = C_45510667.m_42950628((int)(Math.ceil(this.playbackIndex) - 1.0), 0, this.recordedRotations.size());
      int n3 = (int)Math.min(Math.ceil(this.playbackIndex), (double)this.recordedRotations.size());
      double d = this.playbackIndex % 1.0;
      C_94584382 vec5 = ((C_94584382)this.targetPositions.get(n2)).lerp((C_94584382)this.targetPositions.get(n3), d).m_70240096(this.originOffset);
      C_82690114 box2 = EntityBoundsUtil.createPlayerBoundingBox(vec5, true);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.drawOutlinedBoundingBox(BoxStatics.fromCenter(vec5.m_88858529(0.0, 1.62, 0.0), 0.05));
      C_37925375.m_64365553(0.0F, 1.0F, 0.0F, 1.0F);
      RenderUtil.drawOutlinedBoundingBox(BoxStatics.fromCenter(vec5.m_88858529(0.0, 1.62, 0.0), 0.4));
      double[] doubles2 = (double[])this.recordedRotations.get(n2);
      double[] doubles3 = (double[])this.recordedRotations.get(n3);
      double[] doubles4 = null;
      double d2 = Double.NaN;
      double d3 = doubles2[0];

      for (int j = n2; j < this.recordedRotations.size(); j++) {
         double[] doubles5 = (double[])this.recordedRotations.get(j);
         if (doubles4 != null) {
            double shortestSignedAngleDelta = EntityBoundsUtil.getShortestSignedAngleDelta(
               C_45510667.m_26112402(doubles4[0]), C_45510667.m_26112402(doubles5[0])
            );
            if (Math.abs(shortestSignedAngleDelta) <= 0.15) {
               d3 = doubles5[0];
               break;
            }

            if (Double.isFinite(d2) && Math.signum(d2) != Math.signum(shortestSignedAngleDelta)) {
               d3 = C_45510667.m_26112402(doubles5[0] + d2 / (shortestSignedAngleDelta - d2) * shortestSignedAngleDelta);
               break;
            }

            d2 = shortestSignedAngleDelta;
         }

         doubles4 = doubles5;
      }

      BoundedHistoryList boundedHistoryList = new BoundedHistoryList(10);
      BoundedHistoryList boundedHistoryList2 = new BoundedHistoryList(10);

      for (int k = Math.max((int)this.playbackIndex - 10, 0); k < Math.min(Math.ceil(this.playbackIndex) - 1.0, (double)this.playerPositions.size()); k++) {
         boundedHistoryList.add(new PlayerTickSnapshot((C_94584382)this.playerPositions.get(k), k));
      }

      for (int m = Math.max((int)this.playbackIndex - 10, 0); m < Math.min(Math.ceil(this.playbackIndex) - 1.0, (double)this.targetPositions.size()); m++) {
         boundedHistoryList2.add(this.targetPositions.get(m));
      }

      if (boundedHistoryList.isFull()) {
         double d5 = this.predictLinearRegressionAngle(boundedHistoryList, boundedHistoryList2, 0, flag);
         double d6 = this.predictLinearRegressionAngle(boundedHistoryList, boundedHistoryList2, 1, flag);
         C_94584382 vec6 = vec5.m_88858529(0.0, 1.62, 0.0);
         double[] doubles6 = new double[]{d5, doubles2[1]};
         double[] doubles7 = new double[]{d5, doubles3[1]};
         float f3 = 0.0F;
         float f4 = 1.0F;
         this.renderInterpolatedLookRay(vec6, doubles6, doubles7, d, n2, n3, 1.0F, f4, f3);
         vec6 = vec5.m_88858529(0.0, 1.62, 0.0);
         doubles6 = new double[]{d6, doubles2[1]};
         doubles7 = new double[]{d6, doubles3[1]};
         float f6 = 0.0F;
         float f7 = 1.0F;
         this.renderInterpolatedLookRay(vec6, doubles6, doubles7, d, n2, n3, 1.0F, f7, f6);
      }

      C_94584382 vec9 = vec5.m_88858529(0.0, 1.62, 0.0);
      float f9 = 1.0F;
      float f10 = 1.0F;
      this.renderInterpolatedLookRay(vec9, doubles2, doubles3, d, n2, n3, 1.0F, f10, f9);
      vec9 = vec5.m_88858529(0.0, 1.62, 0.0);
      double[] doubles12 = new double[]{d3, doubles2[1]};
      double[] doubles13 = new double[]{d3, doubles3[1]};
      float f12 = 0.4F;
      float f13 = 0.5F;
      this.renderInterpolatedLookRay(vec9, doubles12, doubles13, d, n2, n3, 0.8F, f13, f12);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.drawOutlinedBoundingBox(box2);
      RenderUtil.end3DRender();
      GL11.glPopMatrix();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private double predictLinearRegressionAngle(BoundedHistoryList boundedHistoryList, BoundedHistoryList boundedHistoryList2, int n, boolean flag) {
      DoubleSampleWindow doubleSampleWindow = new DoubleSampleWindow(4);
      double d = Double.NaN;
      double d2 = 0.0;
      double d3 = 0.0;
      int n2 = 0;

      for (int i = 3; i > 0; i--) {
         PlayerTickSnapshot fromEnd = (PlayerTickSnapshot)boundedHistoryList.getFromEnd(i + 4);
         double[] yawRange = HitboxAngleUtil.getYawRange(
            fromEnd.position, EntityBoundsUtil.createPlayerBoundingBox((C_94584382)boundedHistoryList2.getFromEnd(i + 4), true)
         );
         if (Double.isNaN(d)) {
            d = C_45510667.m_26112402(yawRange[n]);
            doubleSampleWindow.add(0.0);
            d2 = d;
            n2 = ((PlayerTickSnapshot)boundedHistoryList.getFromEnd(0)).ticksExisted - fromEnd.ticksExisted;
         } else {
            double d5 = EntityBoundsUtil.getShortestSignedAngleDelta(C_45510667.m_26112402(d2), C_45510667.m_26112402(yawRange[n])) + d3;
            doubleSampleWindow.add(d5);
            d2 = yawRange[n];
            d3 = d5;
         }
      }

      double[] doubles = doubleSampleWindow.linearRegression();
      double d6 = doubles[0] * n2 + doubles[1];
      double d7 = doubles[0] * (n2 + 1) + doubles[1];
      double d8 = doubleSampleWindow.mean();
      double d9 = 0.0;
      double d10 = 0.0;

      for (int j = 0; j < doubleSampleWindow.getSamples().size(); j++) {
         double d11 = (Double)doubleSampleWindow.getSamples().get(j);
         d9 += Math.pow(d11 - d8, 2.0);
         d10 += Math.pow(d11 - (doubles[0] * j + doubles[1]), 2.0);
      }

      C_94584382 position2 = ((PlayerTickSnapshot)boundedHistoryList.getFromEnd(0)).position;
      C_94584382 fromEnd3 = (C_94584382)boundedHistoryList2.getFromEnd(0);
      double d12 = Math.abs(
         EntityBoundsUtil.getShortestSignedAngleDelta(
            C_45510667.m_26112402(HitboxAngleUtil.getYawRange(position2, EntityBoundsUtil.createPlayerBoundingBox(fromEnd3, true))[n]),
            C_45510667.m_26112402(d6 + d)
         )
      );
      position2 = ((PlayerTickSnapshot)boundedHistoryList.getFromEnd(0)).position;
      fromEnd3 = (C_94584382)boundedHistoryList2.getFromEnd(0);
      double d13 = Math.abs(
         EntityBoundsUtil.getShortestSignedAngleDelta(
            C_45510667.m_26112402(HitboxAngleUtil.getYawRange(position2, EntityBoundsUtil.createPlayerBoundingBox(fromEnd3, true))[n]),
            C_45510667.m_26112402(d7 + d)
         )
      );
      if (flag) {
         String str = "#"
            + this.playbackIndex
            + " delta="
            + MathStatisticsUtil.formatRounded(d6, 3)
            + " r^2="
            + MathStatisticsUtil.formatRounded(1.0 - d10 / d9, 7)
            + " fd="
            + MathStatisticsUtil.formatRounded(d12, 4)
            + " fd2="
            + MathStatisticsUtil.formatRounded(d13, 4)
            + " "
            + Arrays.toString(doubleSampleWindow.getSamples().toArray())
            + " x="
            + n2
            + " func="
            + Arrays.toString(doubles);
         this.sendChatMessage(str);
      }

      return C_45510667.m_26112402(d6 + d);
   }

   private void renderInterpolatedLookRay(C_94584382 vec, double[] doubles, double[] doubles2, double d, int n, int n2, float f, float f2, float f3) {
      double shortestSignedAngleDelta = EntityBoundsUtil.getShortestSignedAngleDelta(C_45510667.m_26112402(doubles[0]), C_45510667.m_26112402(doubles2[0]));
      double d3 = doubles2[1] - doubles[1];
      C_94584382 lookVector = RotationUtil.getLookVector((float)(doubles[1] + d3 * d), (float)(doubles[0] + shortestSignedAngleDelta * d));
      C_94584382 vec2 = ((C_94584382)this.playerPositions.get(n))
         .lerp((C_94584382)this.playerPositions.get(n2), d)
         .m_70240096(this.originOffset)
         .m_88858529(0.0, 1.62, 0.0);
      C_94584382 vec3 = vec2.m_88217972(lookVector.scale(6.0));
      C_94584382 vec4 = vec2.m_88217972(lookVector.scale(0.1));
      C_37925375.m_64365553(f, f2, f3, 1.0F);
      GL11.glBegin(3);
      GL11.glVertex3d(vec2.f_96140729, vec2.f_95060918, vec2.f_88390642);
      GL11.glVertex3d(vec3.f_96140729, vec3.f_95060918, vec3.f_88390642);
      GL11.glEnd();
      C_37925375.m_64365553(1.0F, 0.0F, 0.0F, 1.0F);
      GL11.glBegin(3);
      GL11.glVertex3d(vec2.f_96140729, vec2.f_95060918, vec2.f_88390642);
      GL11.glVertex3d(vec4.f_96140729, vec4.f_95060918, vec4.f_88390642);
      GL11.glEnd();
      C_37925375.m_64365553(0.0F, 0.0F, 1.0F, 1.0F);
   }
}
