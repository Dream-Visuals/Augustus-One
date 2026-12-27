package net.augustus.modules.render;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import java.awt.Color;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventKey;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.combat.helper.MurderWeaponSlotUtil;
import net.augustus.modules.render.pathfinder.EntityPathJob;
import net.augustus.modules.render.pathfinder.ScoredTargetEntity;
import net.augustus.modules.render.pathfinder.TopKSelector;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.KeybindSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.pathfinding.PathBlockPos;
import net.augustus.utils.pathfinding.PathNode;
import net.augustus.utils.pathfinding.TimedAStarPathFinder;
import net.augustus.utils.rotation.RayTraceUtil;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.lwjgl.opengl.GL11;

public class Pathfinder extends Module implements RenderListener, TickListener, KeyListener {
   private SettingGroup autoTarget = new SettingGroup(this, "Auto Target");
   private final BooleanValue autoTarget2 = new BooleanValue(this, "Auto Target", true, this.autoTarget);
   private final TargetSelectionSettings targetSelectionSettings;
   private final BooleanValue chooseTargetByPathLength;
   private final DoubleValue maxConsideredTargets;
   private final BooleanValue murderMystery;
   private final DoubleValue maxSearchtimePerTick;
   private final DoubleValue maxSteps;
   private final DoubleValue ticksBetweenSearches;
   private final DoubleValue maxFallHeight;
   private final BooleanValue discourageFalldamage;
   private final DoubleValue discourageFalldamageFactor;
   private final KeybindSetting pickTarget;
   private final KeybindSetting resetPickedTarget;
   private final ColorSetting pathColor;
   private final ColorSetting targetColor;
   private C_42232651 autoTargetEntity;
   private java.util.ArrayList currentPath;
   private java.util.ArrayList previousPath;
   private java.util.ArrayList activePathJobs;
   private C_42232651 pickedTargetEntity;
   private PathBlockPos pickedTargetBlock;
   private C_82690114 pickedBlockFaceBox;
   private int searchCooldownTicks;
   private TopKSelector topKSelector;
   private C_94584382 searchOriginPos;

   public Pathfinder() {
      super("Pathfinder", "Pfadfinder", Color.RED, Categorys.RENDER);
      TargetSelectionSettings targetSelectionSettings2 = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter(), this.autoTarget);
      BooleanValue autoTarget22 = this.autoTarget2;
      BooleanValue booleanValue = autoTarget22;
      this.targetSelectionSettings = targetSelectionSettings2.withVisibility(() -> booleanValue.getValue());
      BooleanValue booleanValue2 = new BooleanValue(this, "Choose Target By Path Length", true, this.autoTarget);
      final BooleanValue autoTarget23 = this.autoTarget2;
      this.chooseTargetByPathLength = (BooleanValue)booleanValue2.withVisibility(() -> autoTarget23.getValue());
      DoubleValue maxConsideredTargetsSetting = new DoubleValue(this, "Max considered Targets", 2.0, 2.0, 5.0, 0, this.autoTarget);
      SettingVisibilityCondition condition3 = () -> this.autoTarget2.getValue() && this.chooseTargetByPathLength.getValue();
      this.maxConsideredTargets = maxConsideredTargetsSetting.visibleWhen(condition3);
      BooleanValue booleanValue4 = new BooleanValue(this, "Murder Mystery", false, this.autoTarget);
      SettingVisibilityCondition condition4 = () -> this.autoTarget2.getValue()
         && (
            ClientManagers.moduleManager == null
               || ClientManagers.moduleManager.murdererFinder == null
               || ClientManagers.moduleManager.murdererFinder.isToggled()
         );
      this.murderMystery = (BooleanValue)booleanValue4.withVisibility(condition4);
      this.maxSearchtimePerTick = new DoubleValue(this, "Max Searchtime per Tick", 5.0, 2.0, 40.0, 0);
      this.maxSteps = new DoubleValue(this, "Max Steps", 4.0, 1.0, 20.0, 0);
      this.ticksBetweenSearches = new DoubleValue(this, "Ticks between searches", 4.0, 0.0, 20.0, 0);
      this.maxFallHeight = new DoubleValue(this, "Max Fall Height", 255.0, 1.0, 255.0, 0);
      this.discourageFalldamage = new BooleanValue(this, "Discourage Falldamage", false);
      DoubleValue discourageFalldamageFactor2 = new DoubleValue(this, "Discourage Falldamage Factor", 90.0, 1.0, 100.0, 0);
      final BooleanValue discourageFalldamage2 = this.discourageFalldamage;
      this.discourageFalldamageFactor = discourageFalldamageFactor2.visibleWhen(() -> discourageFalldamage2.getValue());
      this.autoTargetEntity = null;
      this.currentPath = null;
      this.previousPath = null;
      this.activePathJobs = new java.util.ArrayList();
      this.pickedTargetEntity = null;
      this.pickedTargetBlock = null;
      this.pickedBlockFaceBox = null;
      this.searchCooldownTicks = 0;
      this.topKSelector = new TopKSelector();
      this.pickTarget = new KeybindSetting(this, "Pick Target");
      this.resetPickedTarget = new KeybindSetting(this, "Reset picked target");
      this.pathColor = new ColorSetting(this, "Path Color", Color.WHITE);
      this.targetColor = new ColorSetting(this, "Target Color", new Color(255, 255, 255, 100));
      this.pickTarget.setKeyCode(10001);
   }

   @Override
   public void onEnable() {
      this.currentPath = null;
      this.autoTargetEntity = null;
   }

   @Override
   public void onDisable() {
      this.currentPath = null;
      this.autoTargetEntity = null;
      this.pickedTargetEntity = null;
      this.pickedTargetBlock = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(14);
   }

   @Override
   public void onPostTick() {
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         this.previousPath = null;
         if (this.currentPath != null) {
            C_94584382 vec = (C_94584382)this.currentPath.get(0);
            double d = (vec.f_96140729 + 0.5 - mc.f_28396371.f_78826675) * (vec.f_96140729 + 0.5 - mc.f_28396371.f_78826675)
               + (vec.f_95060918 - mc.f_28396371.f_31030949) * (vec.f_95060918 - mc.f_28396371.f_31030949)
               + (vec.f_88390642 + 0.5 - mc.f_28396371.f_97691941) * (vec.f_88390642 + 0.5 - mc.f_28396371.f_97691941);
            if (d <= 1.0 && this.pickedTargetBlock != null
               || this.pickedTargetEntity != null && mc.f_26407825.m_99124674(this.pickedTargetEntity.m_27036738()) == null) {
               this.currentPath = null;
               this.autoTargetEntity = null;
               this.pickedTargetBlock = null;
               this.pickedTargetEntity = null;
               this.resetSearchCooldown();
            }
         }

         if (!this.activePathJobs.isEmpty()) {
            this.stepActivePathJobs();
         } else {
            if (this.searchCooldownTicks < 0) {
               this.searchCooldownTicks = 0;
            }

            if (this.searchCooldownTicks == 0) {
               this.startPathSearch();
            } else {
               this.searchCooldownTicks--;
            }

            if (this.searchCooldownTicks > this.ticksBetweenSearches.getValue()) {
               this.searchCooldownTicks = (int)this.ticksBetweenSearches.getValue();
            }
         }
      } else {
         this.currentPath = null;
         this.autoTargetEntity = null;
         this.pickedTargetBlock = null;
         this.pickedTargetEntity = null;
         this.resetSearchCooldown();
      }
   }

   private void stepActivePathJobs() {
      java.util.ArrayList list = new java.util.ArrayList();
      java.util.ArrayList list2 = new java.util.ArrayList();

      for (int i = 0; i < this.activePathJobs.size(); i++) {
         TimedAStarPathFinder pathFinder = ((EntityPathJob)this.activePathJobs.get(i)).pathFinder;
         java.util.ArrayList list3 = pathFinder.computePathWithTimeout((long)this.maxSearchtimePerTick.getValue());
         if (list3 != null && !list3.isEmpty()) {
            list.add(list3);
            list2.add(((EntityPathJob)this.activePathJobs.get(i)).targetEntity);
            this.activePathJobs.remove(i);
            i--;
         } else if (pathFinder.iterations >= this.maxSteps.getValue() || list3 != null && list3.isEmpty()) {
            this.activePathJobs.remove(i);
            i--;
         }
      }

      if (list.isEmpty() && this.activePathJobs.isEmpty()) {
         this.resetSearchCooldown();
         this.currentPath = null;
         this.autoTargetEntity = null;
      } else if (!list.isEmpty()) {
         java.util.ArrayList list4 = null;
         C_42232651 entity = null;
         double positiveinfinity = Double.POSITIVE_INFINITY;

         for (int j = 0; j < list.size(); j++) {
            java.util.ArrayList list5 = (java.util.ArrayList)list.get(j);
            if (!list5.isEmpty()) {
               double gCost = ((PathNode)list5.get(0)).getGCost();
               if (gCost < positiveinfinity) {
                  positiveinfinity = gCost;
                  list4 = list5;
                  entity = (C_42232651)list2.get(j);
               }
            }
         }

         this.previousPath = this.currentPath;
         this.currentPath = this.convertPathNodesToVec3(list4);
         this.autoTargetEntity = entity;
         this.resetSearchCooldown();
      }
   }

   private java.util.ArrayList convertPathNodesToVec3(java.util.ArrayList<PathNode> list) {
      java.util.ArrayList list2 = new java.util.ArrayList(list.size());

      for (PathNode pathNode : list) {
         list2.add(new C_94584382(pathNode.getPos().x + 0.5, pathNode.getPos().y, pathNode.getPos().z + 0.5));
      }

      return list2;
   }

   private void resetSearchCooldown() {
      this.searchCooldownTicks = (int)this.ticksBetweenSearches.getValue();
      this.activePathJobs.clear();
   }

   private void startPathSearch() {
      this.activePathJobs.clear();
      C_94584382 interpolatedPos = mc.f_28396371.getInterpolatedPos(1.0F);
      PathBlockPos pathBlockPos = new PathBlockPos(
         (int)Math.floor(interpolatedPos.f_96140729), (int)Math.floor(interpolatedPos.f_95060918), (int)Math.floor(interpolatedPos.f_88390642)
      );
      PathBlockPos pathBlockPos2 = null;
      C_42232651 entity = null;
      boolean flag = false;
      if (this.pickedTargetEntity != null) {
         C_94584382 interpolatedPos2 = this.pickedTargetEntity.getInterpolatedPos(1.0F);
         pathBlockPos2 = new PathBlockPos(
            (int)Math.floor(interpolatedPos2.f_96140729), (int)Math.floor(interpolatedPos2.f_95060918), (int)Math.floor(interpolatedPos2.f_88390642)
         );
      } else if (this.pickedTargetBlock != null) {
         pathBlockPos2 = this.pickedTargetBlock;
      } else if (this.autoTarget2.getValue()) {
         if (this.chooseTargetByPathLength.getValue()) {
            this.enqueueTopTargetPathJobs();
            if (this.activePathJobs.isEmpty()) {
               this.currentPath = null;
               this.autoTargetEntity = null;
            }

            return;
         }

         entity = this.findNearestTargetEntity();
         if (entity != null) {
            C_94584382 interpolatedPos3 = entity.getInterpolatedPos(1.0F);
            pathBlockPos2 = new PathBlockPos(
               (int)Math.floor(interpolatedPos3.f_96140729), (int)Math.floor(interpolatedPos3.f_95060918), (int)Math.floor(interpolatedPos3.f_88390642)
            );
            flag = entity instanceof C_06774341;
         }
      }

      if (pathBlockPos2 != null) {
         this.searchOriginPos = interpolatedPos;
         java.util.ArrayList activePathJobs2 = this.activePathJobs;
         boolean isToggled = Augustus.getInstance().getModuleManager().jesus.isToggled();
         activePathJobs2.add(new EntityPathJob(this, this.createPathFinder(pathBlockPos, pathBlockPos2, isToggled, flag), entity));
      } else {
         this.currentPath = null;
         this.autoTargetEntity = null;
      }
   }

   private void enqueueTopTargetPathJobs() {
      java.util.ArrayList list = new java.util.ArrayList();
      List<? extends C_42232651> list2;
      if (this.murderMystery.getValue()
         && ClientManagers.moduleManager.murdererFinder.isToggled()
         && MurderWeaponSlotUtil.findMurderWeaponSlot() == -1
         && MurderWeaponSlotUtil.findBowSlot() != -1) {
         list2 = mc.f_26407825.f_51003174;
      } else {
         list2 = mc.f_26407825.f_97717459;
      }

      boolean flag = this.murderMystery.getValue()
         && ClientManagers.moduleManager.murdererFinder.isToggled()
         && MurderWeaponSlotUtil.findMurderWeaponSlot() == -1;

      for (C_42232651 entity : list2) {
         if (this.isValidTargetEntity(entity, flag)) {
            list.add(entity);
         }
      }

      java.util.ArrayList<ScoredTargetEntity> list3 = this.selectNearestTargets(list, (int)this.maxConsideredTargets.getValue(true));
      boolean isToggled = Augustus.getInstance().getModuleManager().jesus.isToggled();
      C_94584382 vec = this.searchOriginPos = mc.f_28396371.getInterpolatedPos(1.0F);
      PathBlockPos pathBlockPos = new PathBlockPos((int)Math.floor(vec.f_96140729), (int)Math.floor(vec.f_95060918), (int)Math.floor(vec.f_88390642));
      this.activePathJobs.clear();

      for (ScoredTargetEntity scoredTargetEntity : list3) {
         PathBlockPos pathBlockPos2 = new PathBlockPos(
            (int)Math.floor(ScoredTargetEntity.getEntity(scoredTargetEntity).f_78826675),
            (int)Math.floor(ScoredTargetEntity.getEntity(scoredTargetEntity).f_31030949),
            (int)Math.floor(ScoredTargetEntity.getEntity(scoredTargetEntity).f_97691941)
         );
         TimedAStarPathFinder timedAStarPathFinder = this.createPathFinder(
            pathBlockPos, pathBlockPos2, isToggled, ScoredTargetEntity.getEntity(scoredTargetEntity) instanceof C_06774341
         );
         this.activePathJobs.add(new EntityPathJob(this, timedAStarPathFinder, ScoredTargetEntity.getEntity(scoredTargetEntity)));
      }
   }

   private TimedAStarPathFinder createPathFinder(PathBlockPos pathBlockPos, PathBlockPos pathBlockPos2, boolean flag, boolean flag2) {
      TimedAStarPathFinder timedAStarPathFinder = new TimedAStarPathFinder(pathBlockPos, pathBlockPos2, flag, true, false);
      timedAStarPathFinder.smoothPath = true;
      timedAStarPathFinder.avoidFallDamage = this.discourageFalldamage.getValue();
      timedAStarPathFinder.fallDamagePenalty = 1.001 - this.discourageFalldamageFactor.getValue(true) / 100.0;
      timedAStarPathFinder.maxFallDistance = this.maxFallHeight.getValue(true);
      if (flag2) {
         timedAStarPathFinder.goalTolerance = 1.6;
      }

      return timedAStarPathFinder;
   }

   private java.util.ArrayList interpolatePathNodes(java.util.ArrayList<PathNode> list) {
      java.util.ArrayList list2 = new java.util.ArrayList(list.size());
      C_94584382 vec = null;

      for (PathNode pathNode : list) {
         C_94584382 vec2 = new C_94584382(pathNode.getPos().x, pathNode.getPos().y, pathNode.getPos().z);
         double d;
         if (vec != null && (d = vec.m_07468360(vec2)) > 2.0) {
            double d2 = Math.sqrt(d);
            double d3 = (vec2.f_96140729 - vec.f_96140729) / d2;
            double d4 = (vec2.f_95060918 - vec.f_95060918) / d2;
            double d5 = (vec2.f_88390642 - vec.f_88390642) / d2;

            for (int i = 0; i < d2 - 1.0; i++) {
               list2.add((vec = new C_94584382(vec.f_96140729 + d3, vec.f_95060918 + d4, vec.f_88390642 + d5)).m_88858529(0.5, 0.0, 0.5));
            }
         }

         list2.add(vec2.m_88858529(0.5, 0.0, 0.5));
         vec = vec2;
      }

      return list2;
   }

   @Override
   public void onRender3D(float partialTicks) {
      GL11.glPushMatrix();
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      GL11.glEnable(2848);
      C_37925375.m_21251773();
      C_37925375.m_52015173();
      C_37925375.m_34926523();
      if (Config.isShaderPackLoaded()) {
         Shaders.disableTexture2D();
      }

      C_37925375.m_96682108();
      C_37925375.m_94091499(false);
      GL11.glLineWidth(2.0F);
      GL11.glTranslated(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());
      this.pathColor.getColorInt(0);
      C_37925375.m_64365553(
         this.pathColor.getRed() / 255.0F, this.pathColor.getGreen() / 255.0F, this.pathColor.getBlue() / 255.0F, this.pathColor.getAlpha() / 255.0F
      );
      if (this.currentPath != null && !this.currentPath.isEmpty()) {
         GL11.glBegin(3);
         if (this.pickedTargetEntity != null) {
            GL11.glVertex3d(
               MathStatisticsUtil.lerp(this.pickedTargetEntity.f_09368719, this.pickedTargetEntity.f_78826675, (double)partialTicks),
               MathStatisticsUtil.lerp(this.pickedTargetEntity.f_93723721, this.pickedTargetEntity.f_31030949, (double)partialTicks),
               MathStatisticsUtil.lerp(this.pickedTargetEntity.f_84066837, this.pickedTargetEntity.f_97691941, (double)partialTicks)
            );
         } else if (this.autoTargetEntity != null) {
            GL11.glVertex3d(
               MathStatisticsUtil.lerp(this.autoTargetEntity.f_09368719, this.autoTargetEntity.f_78826675, (double)partialTicks),
               MathStatisticsUtil.lerp(this.autoTargetEntity.f_93723721, this.autoTargetEntity.f_31030949, (double)partialTicks),
               MathStatisticsUtil.lerp(this.autoTargetEntity.f_84066837, this.autoTargetEntity.f_97691941, (double)partialTicks)
            );
         }

         double d = MathStatisticsUtil.lerp(mc.f_28396371.f_09368719, mc.f_28396371.f_78826675, (double)partialTicks);
         double d2 = MathStatisticsUtil.lerp(mc.f_28396371.f_93723721, mc.f_28396371.f_31030949, (double)partialTicks);
         double d3 = MathStatisticsUtil.lerp(mc.f_28396371.f_84066837, mc.f_28396371.f_97691941, (double)partialTicks);
         if (ClientManagers.moduleManager.freeCam.isToggled()) {
            d = MathStatisticsUtil.lerp(
               ClientManagers.moduleManager.freeCam.realLastTickPosX, ClientManagers.moduleManager.freeCam.realPosX, (double)partialTicks
            );
            d2 = MathStatisticsUtil.lerp(
               ClientManagers.moduleManager.freeCam.realLastTickPosY, ClientManagers.moduleManager.freeCam.realPosY, (double)partialTicks
            );
            d3 = MathStatisticsUtil.lerp(
               ClientManagers.moduleManager.freeCam.realLastTickPosZ, ClientManagers.moduleManager.freeCam.realPosZ, (double)partialTicks
            );
         }

         java.util.ArrayList currentPath2 = this.currentPath;
         if (this.previousPath != null) {
            currentPath2 = new java.util.ArrayList(Math.max(currentPath2.size(), this.previousPath.size()));
            int n = Math.min(this.currentPath.size(), this.previousPath.size());

            for (int i = 0; i < n; i++) {
               currentPath2.add(((C_94584382)this.previousPath.get(i)).lerp((C_94584382)this.currentPath.get(i), partialTicks));
            }

            if (n < this.currentPath.size()) {
               for (int j = n; j < this.currentPath.size(); j++) {
                  currentPath2.add(this.currentPath.get(j));
               }
            }
         }

         C_94584382 vec = null;
         int n2 = -1;
         double positiveinfinity = Double.POSITIVE_INFINITY;

         for (int k = 0; k < currentPath2.size() - 1; k++) {
            C_94584382 vec2 = (C_94584382)currentPath2.get(k);
            C_94584382 vec3 = (C_94584382)currentPath2.get(k + 1);
            double xCoord = vec2.f_96140729;
            double zCoord = vec2.f_88390642;
            C_94584382 vec4 = this.closestPointOnSegment(
               vec3.f_96140729 - vec2.f_96140729,
               vec3.f_95060918 - vec2.f_95060918,
               vec3.f_88390642 - vec2.f_88390642,
               xCoord,
               vec2.f_95060918,
               zCoord,
               d,
               d2,
               d3
            );
            double d7 = vec4.squareDistanceTo(d, d2, d3);
            if (d7 < positiveinfinity) {
               positiveinfinity = d7;
               vec = vec4;
               n2 = k;
            }
         }

         for (int m = 0; m < currentPath2.size(); m++) {
            C_94584382 vec5 = (C_94584382)currentPath2.get(m);
            GL11.glVertex3d(vec5.f_96140729, vec5.f_95060918 + 0.01, vec5.f_88390642);
            if (m == n2) {
               GL11.glVertex3d(vec.f_96140729, vec.f_95060918 + 0.01, vec.f_88390642);
               break;
            }
         }

         GL11.glVertex3d(d, d2, d3);
         GL11.glEnd();
      }

      this.targetColor.getColorInt(0);
      C_37925375.m_64365553(
         this.targetColor.getRed() / 255.0F, this.targetColor.getGreen() / 255.0F, this.targetColor.getBlue() / 255.0F, this.targetColor.getAlpha() / 255.0F
      );
      if (this.pickedTargetBlock != null) {
         RenderUtil.drawFilledBox(this.pickedBlockFaceBox);
      }

      GL11.glPopMatrix();
      C_37925375.m_94091499(true);
      C_37925375.m_15324905();
      C_37925375.m_33736929();
      if (Config.isShaderPackLoaded()) {
         Shaders.enableTexture2D();
      }

      C_37925375.m_62426402();
      C_37925375.m_72824863();
      C_37925375.m_12614319(770, 771);
      GL11.glDisable(2848);
      C_37925375.m_65692258();
   }

   private C_94584382 closestPointOnSegment(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
      double d11 = C_45510667.m_07556073((d * d7 + d2 * d8 + d3 * d9 - (d * d4 + d2 * d5 + d3 * d6)) / (d * d + d2 * d2 + d3 * d3), 0.0, 1.0);
      double d12 = d4 + d11 * d;
      double d13 = d5 + d11 * d2;
      double d14 = d6 + d11 * d3;
      return new C_94584382(d12, d13, d14);
   }

   private java.util.ArrayList selectNearestTargets(java.util.ArrayList<C_42232651> list, int n) {
      java.util.ArrayList list2 = new java.util.ArrayList(list.size());
      C_57778754 thePlayer = mc.f_28396371;

      for (C_42232651 entity : list) {
         list2.add(new ScoredTargetEntity(this, entity, entity.m_10588239(thePlayer)));
      }

      return this.topKSelector.selectTopK(list2, n, true);
   }

   private C_42232651 findNearestTargetEntity() {
      C_42232651 entity = null;
      double d = 0.0;
      boolean flag = this.murderMystery.getValue()
         && ClientManagers.moduleManager.murdererFinder.isToggled()
         && MurderWeaponSlotUtil.findMurderWeaponSlot() == -1;

      for (C_42232651 entity2 : mc.f_26407825.f_97717459) {
         if (entity2 != mc.f_28396371 && this.isValidTargetEntity(entity2, flag)) {
            double distanceSqToEntityFloat = mc.f_28396371.getDistanceSqToEntityFloat(entity2);
            if (distanceSqToEntityFloat < d || entity == null) {
               entity = entity2;
               d = distanceSqToEntityFloat;
            }
         }
      }

      return entity;
   }

   private boolean isValidTargetEntity(C_42232651 entity, boolean flag) {
      if (entity == mc.f_28396371) {
         return false;
      } else if (!flag) {
         return this.targetSelectionSettings.getTargetFilter().matches(entity);
      } else if (MurderWeaponSlotUtil.findBowSlot() != -1 && !ClientManagers.moduleManager.murdererFinder.detectedMurderers.isEmpty()) {
         return ClientManagers.moduleManager.murdererFinder.isMurderer(entity.m_98997855());
      } else if (!(entity instanceof C_06774341)) {
         return false;
      } else {
         C_06774341 entityItem = (C_06774341)entity;
         return entityItem.m_93160078() != null && entityItem.m_93160078().m_23235460() == C_97448347.f_38743102;
      }
   }

   @Override
   public void onToggleKey(EventKey event) {
      if (event.getKeyCode() == this.pickTarget.getKeyCode()) {
         C_24654288 hit = this.rayTracePickTarget();
         if (hit.f_92820457 == C_25850426.f_19478796) {
            if (hit.f_38514196 != this.pickedTargetEntity) {
               this.pickedTargetEntity = hit.f_38514196;
               this.pickedTargetBlock = null;
               this.currentPath = null;
               this.autoTargetEntity = null;
               this.resetSearchCooldown();
               this.startPathSearch();
               this.onLateTick();
            }
         } else if (hit.f_92820457 == C_25850426.f_13890456) {
            C_93816630 directionVec = hit.f_72698539.m_50026159();
            C_32594356 blockPos = hit.m_76126067();
            this.pickedTargetBlock = new PathBlockPos(
               blockPos.m_32364273() + directionVec.m_32364273(),
               blockPos.m_62825721() + directionVec.m_62825721(),
               blockPos.m_23514936() + directionVec.m_23514936()
            );
            this.pickedBlockFaceBox = BlockOverlay.getFaceBoundingBox(
               mc.f_26407825.m_77852500(blockPos).m_41958956().m_25332652(mc.f_26407825, blockPos), hit.f_72698539
            );
            this.pickedTargetEntity = null;
            this.currentPath = null;
            this.autoTargetEntity = null;
            this.resetSearchCooldown();
            this.startPathSearch();
            this.onLateTick();
         }
      } else if (event.getKeyCode() == this.resetPickedTarget.getKeyCode() && (this.pickedTargetBlock != null || this.pickedTargetEntity != null)) {
         this.pickedTargetBlock = null;
         this.pickedTargetEntity = null;
         this.currentPath = null;
         this.autoTargetEntity = null;
         this.resetSearchCooldown();
         this.startPathSearch();
      }
   }

   private C_24654288 rayTracePickTarget() {
      double posX = mc.f_28396371.f_78826675;
      double posY = mc.f_28396371.f_31030949;
      double posZ = mc.f_28396371.f_97691941;
      float rotationYaw = mc.f_28396371.f_80130373;
      float rotationPitch = mc.f_28396371.f_03549461;
      boolean flag = false;
      if (ClientManagers.moduleManager.freeCam.isToggled()) {
         flag = true;
         mc.f_28396371.f_78826675 = ClientManagers.moduleManager.freeCam.cameraPos.f_96140729;
         mc.f_28396371.f_31030949 = ClientManagers.moduleManager.freeCam.cameraPos.f_95060918;
         mc.f_28396371.f_97691941 = ClientManagers.moduleManager.freeCam.cameraPos.f_88390642;
         rotationYaw = ClientManagers.moduleManager.freeCam.cameraYaw;
         rotationPitch = ClientManagers.moduleManager.freeCam.cameraPitch;
      }

      C_24654288 hit = RayTraceUtil.rayTrace(1.0F, rotationYaw, rotationPitch, 300.0, 300.0, 0.0);
      if (flag) {
         mc.f_28396371.f_78826675 = posX;
         mc.f_28396371.f_31030949 = posY;
         mc.f_28396371.f_97691941 = posZ;
      }

      return hit;
   }
}
