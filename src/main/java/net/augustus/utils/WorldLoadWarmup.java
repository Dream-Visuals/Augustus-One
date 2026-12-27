package net.augustus.utils;

import java.util.HashMap;
import java.util.Map.Entry;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.cosmetics.MoreCosmeticsCore;
import net.augustus.cosmetics.model.CosmeticModel;
import net.augustus.cosmetics.render.AbstractCosmeticRenderer;
import net.augustus.cosmetics.render.PlayerCosmeticRenderer;
import net.augustus.events.ClickButtonType;
import net.augustus.events.EventClick;
import net.augustus.font.FontManager;
import net.augustus.modules.Module;
import net.augustus.modules.misc.Dummy;
import net.augustus.modules.misc.helper.EventWarmupDummyModule;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.rotation.TargetTrajectoryPredictor;
import net.labymod.ModelData;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class WorldLoadWarmup implements MC {
   private static boolean warmedUp = false;

   public static void warmup() {
      if (!warmedUp) {
         warmedUp = true;
         System.currentTimeMillis();
         RotationUtil rotationUtil = new RotationUtil();
         C_57778754 thePlayer = mc.f_28396371;
         RandomizedRangeSettings yawAcceleration = ClientManagers.moduleManager.killAura.yawAcceleration;
         RandomizedRangeSettings pitchAcceleration = ClientManagers.moduleManager.killAura.pitchAcceleration;
         RandomizedRangeSettings yawSpeed = ClientManagers.moduleManager.killAura.yawSpeed;
         RandomizedRangeSettings pitchSpeed = ClientManagers.moduleManager.killAura.pitchSpeed;
         float rotationYaw = mc.f_28396371.f_80130373;
         float rotationPitch = mc.f_28396371.f_03549461;
         String selectedValue = ClientManagers.moduleManager.killAura.randomizeMode.getSelectedValue();
         boolean value = ClientManagers.moduleManager.killAura.interpolation.getValue();
         boolean value2 = ClientManagers.moduleManager.killAura.smartAim.getValue();
         boolean value3 = ClientManagers.moduleManager.killAura.intave13.getValue();
         float value4 = (float)ClientManagers.moduleManager.killAura.randomStrength.getValue();
         boolean value5 = ClientManagers.moduleManager.killAura.advancedRots.getValue();
         boolean value6 = ClientManagers.moduleManager.killAura.advancedRotsNotAtTarget.getValue();
         String selectedValue2 = ClientManagers.moduleManager.killAura.heuristics.getSelectedValue();
         String selectedValue3 = ClientManagers.moduleManager.killAura.rotationMode.getSelectedValue();
         int value7 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageVertical.getValue();
         int value8 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageHorizontal.getValue();
         int value9 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageVertical1.getValue();
         int value10 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageHorizontal1.getValue();
         String selectedValue4 = ClientManagers.moduleManager.killAura.randomType.getSelectedValue();
         String selectedValue5 = ClientManagers.moduleManager.killAura.fixRotationMode.getSelectedValue();
         boolean value11 = ClientManagers.moduleManager.killAura.smartRotate.getValue();
         boolean value12 = ClientManagers.moduleManager.killAura.reducedRotate.getValue();
         boolean value13 = ClientManagers.moduleManager.killAura.pitchOutliers.getValue();
         RandomizedRangeSettings pitchOutliersAdd = ClientManagers.moduleManager.killAura.pitchOutliersAdd;
         RandomizedRangeSettings pitchOutliersDelay = ClientManagers.moduleManager.killAura.pitchOutliersDelay;
         double value14 = ClientManagers.moduleManager.killAura.reduceRotationPercentage.getValue();
         float value15 = (float)ClientManagers.moduleManager.killAura.maxXAbsDist.getValue();
         float value16 = (float)ClientManagers.moduleManager.killAura.maxYAbsDist.getValue();
         float value17 = (float)ClientManagers.moduleManager.killAura.minAbsDist.getValue();
         float minValue = (float)ClientManagers.moduleManager.killAura.xRelDist.getMinValue();
         float minValue2 = (float)ClientManagers.moduleManager.killAura.yRelDist.getMinValue();
         float maxValue = (float)ClientManagers.moduleManager.killAura.xRelDist.getMaxValue();
         float maxValue2 = (float)ClientManagers.moduleManager.killAura.yRelDist.getMaxValue();
         float value18 = (float)ClientManagers.moduleManager.killAura.maxRotationAngle.getValue();
         float minValue3 = (float)ClientManagers.moduleManager.killAura.innerRadius.getMinValue();
         float value19 = (float)ClientManagers.moduleManager.killAura.bestHitXMinDist.getValue();
         float value20 = (float)ClientManagers.moduleManager.killAura.bestHitYMInDist.getValue();
         boolean value21 = ClientManagers.moduleManager.killAura.betterAcceleration.getValue();
         int value22 = (int)ClientManagers.moduleManager.killAura.fixRotationChance.getValue(true);
         double d = ClientManagers.moduleManager.killAura.maxFixRotationReach.nextValue();
         double value23 = ClientManagers.moduleManager.killAura.minFixRotationAngle.getValue();
         double value24 = ClientManagers.moduleManager.killAura.minDistanceToBestVecYaw.getValue();
         double value25 = ClientManagers.moduleManager.killAura.minDistanceToBestVecPitch.getValue();
         double value26 = ClientManagers.moduleManager.killAura.minDistanceToBestVec.getValue();
         String selectedValue6 = ClientManagers.moduleManager.killAura.minDistanceToBestVecCalculation.getSelectedValue();
         boolean value27 = ClientManagers.moduleManager.killAura.stopRotationInsideTarget.getValue();
         double d8 = 3.0;
         rotationUtil.computeKillAuraRotation(
            thePlayer,
            yawAcceleration,
            pitchAcceleration,
            yawSpeed,
            pitchSpeed,
            rotationYaw,
            rotationPitch,
            selectedValue,
            value,
            value2,
            value3,
            value4,
            (C_94584382)null,
            value5,
            value6,
            selectedValue2,
            selectedValue3,
            d8,
            value7,
            value8,
            value9,
            value10,
            0,
            selectedValue4,
            selectedValue5,
            value11,
            value12,
            value13,
            pitchOutliersAdd,
            pitchOutliersDelay,
            value14,
            value15,
            value16,
            value17,
            minValue,
            minValue2,
            maxValue,
            maxValue2,
            value18,
            minValue3,
            value19,
            value20,
            value21,
            value22,
            d,
            value23,
            value24,
            value25,
            value26,
            selectedValue6,
            value27
         );
         C_57778754 thePlayer2 = mc.f_28396371;
         yawAcceleration = ClientManagers.moduleManager.killAura.yawAcceleration;
         pitchAcceleration = ClientManagers.moduleManager.killAura.pitchAcceleration;
         yawSpeed = ClientManagers.moduleManager.killAura.yawSpeed;
         pitchSpeed = ClientManagers.moduleManager.killAura.pitchSpeed;
         rotationYaw = mc.f_28396371.f_80130373;
         rotationPitch = mc.f_28396371.f_03549461;
         selectedValue = ClientManagers.moduleManager.killAura.randomizeMode.getSelectedValue();
         value = ClientManagers.moduleManager.killAura.interpolation.getValue();
         value2 = ClientManagers.moduleManager.killAura.smartAim.getValue();
         value3 = ClientManagers.moduleManager.killAura.intave13.getValue();
         value4 = (float)ClientManagers.moduleManager.killAura.randomStrength.getValue();
         value5 = ClientManagers.moduleManager.killAura.advancedRots.getValue();
         value6 = ClientManagers.moduleManager.killAura.advancedRotsNotAtTarget.getValue();
         selectedValue2 = ClientManagers.moduleManager.killAura.heuristics.getSelectedValue();
         selectedValue3 = ClientManagers.moduleManager.killAura.rotationMode.getSelectedValue();
         value7 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageVertical.getValue();
         value8 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageHorizontal.getValue();
         value9 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageVertical1.getValue();
         value10 = (int)ClientManagers.moduleManager.killAura.hitBoxPercentageHorizontal1.getValue();
         selectedValue4 = ClientManagers.moduleManager.killAura.randomType.getSelectedValue();
         selectedValue5 = ClientManagers.moduleManager.killAura.fixRotationMode.getSelectedValue();
         value11 = ClientManagers.moduleManager.killAura.smartRotate.getValue();
         value12 = ClientManagers.moduleManager.killAura.reducedRotate.getValue();
         value13 = ClientManagers.moduleManager.killAura.pitchOutliers.getValue();
         pitchOutliersAdd = ClientManagers.moduleManager.killAura.pitchOutliersAdd;
         pitchOutliersDelay = ClientManagers.moduleManager.killAura.pitchOutliersDelay;
         value14 = ClientManagers.moduleManager.killAura.reduceRotationPercentage.getValue();
         value15 = (float)ClientManagers.moduleManager.killAura.maxXAbsDist.getValue();
         value16 = (float)ClientManagers.moduleManager.killAura.maxYAbsDist.getValue();
         value17 = (float)ClientManagers.moduleManager.killAura.minAbsDist.getValue();
         minValue = (float)ClientManagers.moduleManager.killAura.xRelDist.getMinValue();
         minValue2 = (float)ClientManagers.moduleManager.killAura.yRelDist.getMinValue();
         maxValue = (float)ClientManagers.moduleManager.killAura.xRelDist.getMaxValue();
         maxValue2 = (float)ClientManagers.moduleManager.killAura.yRelDist.getMaxValue();
         value18 = (float)ClientManagers.moduleManager.killAura.maxRotationAngle.getValue();
         minValue3 = (float)ClientManagers.moduleManager.killAura.innerRadius.getMinValue();
         value19 = (float)ClientManagers.moduleManager.killAura.bestHitXMinDist.getValue();
         value20 = (float)ClientManagers.moduleManager.killAura.bestHitYMInDist.getValue();
         value21 = ClientManagers.moduleManager.killAura.betterAcceleration.getValue();
         value22 = (int)ClientManagers.moduleManager.killAura.fixRotationChance.getValue(true);
         d = ClientManagers.moduleManager.killAura.maxFixRotationReach.nextValue();
         value23 = ClientManagers.moduleManager.killAura.minFixRotationAngle.getValue();
         value24 = ClientManagers.moduleManager.killAura.minDistanceToBestVecYaw.getValue();
         value25 = ClientManagers.moduleManager.killAura.minDistanceToBestVecPitch.getValue();
         value26 = ClientManagers.moduleManager.killAura.minDistanceToBestVec.getValue();
         selectedValue6 = ClientManagers.moduleManager.killAura.minDistanceToBestVecCalculation.getSelectedValue();
         boolean value28 = ClientManagers.moduleManager.killAura.stopRotationInsideTarget.getValue();
         double d15 = 3.0;
         rotationUtil.computeKillAuraRotation(
            thePlayer2,
            yawAcceleration,
            pitchAcceleration,
            yawSpeed,
            pitchSpeed,
            rotationYaw,
            rotationPitch,
            selectedValue,
            value,
            value2,
            value3,
            value4,
            (C_94584382)null,
            value5,
            value6,
            selectedValue2,
            selectedValue3,
            d15,
            value7,
            value8,
            value9,
            value10,
            0,
            selectedValue4,
            selectedValue5,
            value11,
            value12,
            value13,
            pitchOutliersAdd,
            pitchOutliersDelay,
            value14,
            value15,
            value16,
            value17,
            minValue,
            minValue2,
            maxValue,
            maxValue2,
            value18,
            minValue3,
            value19,
            value20,
            value21,
            value22,
            d,
            value23,
            value24,
            value25,
            value26,
            selectedValue6,
            value28
         );
         RotationUtil.getNearestPointInBox(new C_82690114(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));
         RotationUtil.getNearestPointOnEntity(mc.f_28396371);
         C_57778754 thePlayer3 = mc.f_28396371;
         RotationUtil.getNearestPointFromEntity(mc.f_28396371, thePlayer3);
         C_94584382 vec = new C_94584382(0.0, 0.0, 0.0);
         C_57778754 thePlayer4 = mc.f_28396371;
         C_94584382 vec2 = new C_94584382(0.0, 0.0, 0.0);
         RotationUtil.getNearestPointOnEntityAt(vec, thePlayer4, vec2);
         rotationUtil.generateDeltaCandidates(6.0F, 5);
         RotationUtil.computeAngleBetweenRotations(new Rotation(20.0F, 30.0F), new Rotation(34.0F, 56.0F), new Rotation(100.0F, 102.0F));
         rotationUtil.reset();
         RotationUtil.isNearCardinalYaw(10.0F);
         RotationUtil.applyYawGcd(10.0F, 10.0F);
         RotationUtil.applyPitchGcd(10.0F, 10.0F);
         ClientManagers.moduleManager.scaffold.findBlockPlacementData();
         float f30 = 10.0F;
         ClientManagers.moduleManager.scaffold.isPredictedOutsideNextBlock(f30);
         ClientManagers.moduleManager.scaffold.computePitchRandomOffset(false);
         Rotation rotation5 = new Rotation(10.0F, 10.0F);
         Rotation rotation6 = new Rotation(10.0F, 10.0F);
         double d16 = 10.0;
         rotationUtil.createBezierCurve(rotation5, rotation6, 1, 0.3, d16, false);
         PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
         SilentSlotManager.requestSlot((Module)null, -1, -1);

         try {
            C_06196994 framebuffer = new C_06196994(mc.f_31800787, mc.f_74192110, false);
            framebuffer.m_33031986(false);
            Augustus.getInstance().getClickGui().setMc(Minecraft.m_20213497());
            Augustus.getInstance().getClickGui().m_93956703(10, 10, 0.0F);
            Augustus.getInstance().getClickGui().m_53520780();
            framebuffer.m_33031986(false);
            Augustus.getInstance().getClickGui().m_93956703(10, 10, 0.0F);
            mc.m_17688331().m_33031986(false);
         } catch (Throwable e) {
            e.printStackTrace();
         }

         TargetTrajectoryPredictor predictor = new TargetTrajectoryPredictor();
         double d18 = 1.0;
         double d19 = 1.0;
         double d20 = 1.0;
         C_57778754 thePlayer5 = mc.f_28396371;
         predictor.predictYawBounds(mc.f_28396371, thePlayer5, 1, 1, 1, d20, d19, d18);
         new Dummy().updateEventSubscriptions();
         RayTraceUtil.rayTraceDefaultReach(1.0F, 1.0F, 1.0F);
         C_32594356 pos = new C_32594356(1, 1, 1);
         double d21 = 1.0;
         float f33 = 1.0F;
         RayTraceUtil.rayTraceBlock(pos, 1.0F, f33, d21);
         ClientManagers.moduleManager.killAura.dispatchAttackClick(new EventClick(ClickButtonType.LEFT), false);
         String str13 = "d";
         FontManager.rubikBold32.getStringWidth(str13);
         Augustus.getInstance().setEventWarmupDummyModule(new EventWarmupDummyModule());
         Augustus.getInstance().getEventWarmupDummyModule().setWarmupActive(true);
         Augustus.getInstance().getModuleManager().cosmetics.initLocalPlayerModelData();
         AbstractCosmeticRenderer cosmeticRenderer = MoreCosmeticsCore.getInstance().getCosmeticRenderer();
         if (cosmeticRenderer instanceof PlayerCosmeticRenderer) {
            PlayerCosmeticRenderer playerCosmeticRenderer = (PlayerCosmeticRenderer)cosmeticRenderer;
            HashMap modelsById = MoreCosmeticsCore.getInstance().getModelLoader().getModelsById();
            C_53593123 entityRenderObject = mc.m_64046137().m_12262986(mc.f_28396371);
            if (entityRenderObject instanceof C_34859172) {
               C_34859172 renderPlayer = (C_34859172)entityRenderObject;

               for (Entry entry : (Iterable<Entry>)modelsById.entrySet()) {
                  Integer key = (Integer)entry.getKey();
                  CosmeticModel value29 = (CosmeticModel)entry.getValue();
                  ModelData modelData;
                  if ((modelData = (ModelData)mc.f_28396371.getCosmetics().get(key)) != null) {
                     C_57778754 thePlayer7 = mc.f_28396371;
                     C_06682593 playerModel = renderPlayer.getPlayerModel();
                     float f35 = 1.0F;
                     float f36 = 1.0F;
                     float f37 = 1.0F;
                     float f38 = 1.0F;
                     float f39 = 1.0F;
                     float f40 = 1.0F;
                     playerCosmeticRenderer.renderCosmeticModel(thePlayer7, value29, modelData, f40, f39, f38, f37, f36, f35, playerModel, false);
                  }
               }
            }
         }

         if (!ClientManagers.moduleManager.cosmetics.isToggled()) {
            ClientManagers.moduleManager.cosmetics.clearLocalPlayerCosmetics();
         }
      }
   }
}
