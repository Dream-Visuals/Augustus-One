package net.augustus.modules.misc;

import fr.augustusfabric.added.SimpleSoundInstanceStatics;
import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.NotificationCategoryOption;
import net.augustus.settings.options.StaffDetectorModeOption;
import net.augustus.ui.notifications.NotificationLevel;
import net.augustus.ui.notifications.NotificationManager;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.audio.ClientSounds;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.file.ClientPaths;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_24802826;
import net.minecraft.unmapped.C_26792765;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_59311987;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_70759607;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_70759607.C_05019996;
import net.minecraft.unmapped.C_70759607.C_20916865;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;

public class StaffDetector extends Module implements LoadWorldListener, RenderListener, PacketListener, TickListener {
   private static final String STAFF_LISTS_DIR = ClientPaths.CLIENT_DIR + File.separator + "staffLists";
   private final MultiOptionSetting modes = new MultiOptionSetting(this, "Modes", StaffDetectorModeOption.values());
   private final SettingGroup normalModeSettings = new SettingGroup(this, "Normal-Mode settings").visibleWhen(StaffDetectorModeOption.NORMAL::isSelected);
   private final BooleanValue excludeRawUuids;
   private final BooleanValue showInSpectatorListNormal;
   private final BooleanValue chatMessageNormal;
   private final BooleanValue notificationNormal;
   private final BooleanValue acousticWarningNormal;
   private final SettingGroup simpleModeSettings;
   private final BooleanValue showInSpectatorListSimple;
   private final BooleanValue chatMessageSimple;
   private final BooleanValue notificationSimple;
   private final BooleanValue acousticWarningSimple;
   private final SettingGroup oldgommeModeSettings;
   private final RandomizedRangeSettings checkDelay;
   private final BooleanValue showInSpectatorListGomme;
   private final BooleanValue chatMessageGomme;
   private final BooleanValue notificationGomme;
   private final BooleanValue acousticWarningGomme;
   private final SettingGroup otherModeSettings;
   private final BooleanValue showInSpectatorListOther;
   private final BooleanValue chatMessageOther;
   private final BooleanValue notificationOther;
   private final BooleanValue acousticWarningOther;
   private final SettingGroup listbasedModeSettings;
   private final StringValue lists;
   private final BooleanValue showInSpectatorListListBased;
   private final BooleanValue chatMessageListBased;
   private final BooleanValue notificationListBased;
   private final BooleanValue acousticWarningListBased;
   private final DoubleValue acousticWaringVolume;
   private final DoubleValue scale;
   private final BlurShadowSettings blurShadowSettings;
   private final TimeHelper timeHelper;
   private final ArrayList<String> gommeTabSpectators;
   private final HashSet gommeDetectedStaff;
   private final HashMap<String, Object> gommeSeenPlayersTimestamps;
   private boolean simpleStaffDetected;
   private final HashSet<String> listDetectedStaff;
   private final HashSet configuredStaffNames;
   private long otherModeLastDetectedMs;
   private final HashSet<String> normalDetectedStaff;
   private final HashMap<String, Object> spectatorOverlayEntries;
   private final ArrayList<Runnable> pendingLookupTasks;
   private CompletableFuture activeLookupFuture;

   public StaffDetector() {
      super("StaffDetector", "Moderatorerkenner", new Color(80, 162, 181), Categorys.MISC);
      BooleanValue booleanValue = new BooleanValue(this, "Exclude raw UUIDS", true, this.normalModeSettings);
      SettingGroup normalModeSettings2 = this.normalModeSettings;
      SettingGroup settingGroup = normalModeSettings2;
      this.excludeRawUuids = (BooleanValue)booleanValue.withVisibility(() -> settingGroup.isVisible());
      BooleanValue booleanValue3 = (BooleanValue)new BooleanValue(this, "Show in spectator list normal", true, this.normalModeSettings)
         .withDisplayName("Show in spectator list");
      normalModeSettings2 = this.normalModeSettings;
      SettingGroup settingGroup2 = normalModeSettings2;
      this.showInSpectatorListNormal = (BooleanValue)booleanValue3.withVisibility(() -> settingGroup2.isVisible());
      BooleanValue booleanValue5 = (BooleanValue)new BooleanValue(this, "Chat message normal", true, this.normalModeSettings)
         .withDisplayName("Send chat message");
      normalModeSettings2 = this.normalModeSettings;
      SettingGroup settingGroup3 = normalModeSettings2;
      this.chatMessageNormal = (BooleanValue)booleanValue5.withVisibility(() -> settingGroup3.isVisible());
      this.notificationNormal = (BooleanValue)((BooleanValue)new BooleanValue(this, "Notification normal", true, this.normalModeSettings)
            .withDisplayName("Show notification"))
         .withVisibility(() -> this.isNormalNotificationVisible());
      BooleanValue booleanValue9 = (BooleanValue)new BooleanValue(this, "Acoustic warning normal", true, this.normalModeSettings)
         .withDisplayName("Acoustic warning");
      normalModeSettings2 = this.normalModeSettings;
      SettingGroup settingGroup4 = normalModeSettings2;
      this.acousticWarningNormal = (BooleanValue)booleanValue9.withVisibility(() -> settingGroup4.isVisible());
      this.simpleModeSettings = new SettingGroup(this, "Simple-Mode settings").visibleWhen(StaffDetectorModeOption.SIMPLE::isSelected);
      BooleanValue booleanValue11 = (BooleanValue)new BooleanValue(this, "Show in spectator list simple", true, this.simpleModeSettings)
         .withDisplayName("Show in spectator list");
      normalModeSettings2 = this.simpleModeSettings;
      SettingGroup settingGroup5 = normalModeSettings2;
      this.showInSpectatorListSimple = (BooleanValue)booleanValue11.withVisibility(() -> settingGroup5.isVisible());
      BooleanValue booleanValue13 = (BooleanValue)new BooleanValue(this, "Chat message simple", true, this.simpleModeSettings)
         .withDisplayName("Send chat message");
      normalModeSettings2 = this.simpleModeSettings;
      SettingGroup settingGroup6 = normalModeSettings2;
      this.chatMessageSimple = (BooleanValue)booleanValue13.withVisibility(() -> settingGroup6.isVisible());
      BooleanValue booleanValue15 = (BooleanValue)new BooleanValue(this, "Notification simple", true, this.simpleModeSettings)
         .withDisplayName("Show notification");
      SettingVisibilityCondition condition10 = () -> this.simpleModeSettings.isVisible() && this.isVanishNotificationActive();
      this.notificationSimple = (BooleanValue)booleanValue15.withVisibility(condition10);
      BooleanValue booleanValue17 = (BooleanValue)new BooleanValue(this, "Acoustic warning simple", true, this.simpleModeSettings)
         .withDisplayName("Acoustic warning");
      normalModeSettings2 = this.simpleModeSettings;
      SettingGroup settingGroup7 = normalModeSettings2;
      this.acousticWarningSimple = (BooleanValue)booleanValue17.withVisibility(() -> settingGroup7.isVisible());
      this.oldgommeModeSettings = new SettingGroup(this, "OldGomme-Mode settings").visibleWhen(StaffDetectorModeOption.GOMME::isSelected);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(
            this, "CheckDelay", 2000.0, 3000.0, 500.0, 5000.0, 0, this.oldgommeModeSettings
         )
         .withoutNotInARow();
      normalModeSettings2 = this.oldgommeModeSettings;
      SettingGroup settingGroup8 = normalModeSettings2;
      this.checkDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> settingGroup8.isVisible());
      BooleanValue booleanValue19 = (BooleanValue)new BooleanValue(this, "Show in spectator list gomme", true, this.oldgommeModeSettings)
         .withDisplayName("Show in spectator list");
      normalModeSettings2 = this.oldgommeModeSettings;
      SettingGroup settingGroup9 = normalModeSettings2;
      this.showInSpectatorListGomme = (BooleanValue)booleanValue19.withVisibility(() -> settingGroup9.isVisible());
      BooleanValue booleanValue21 = (BooleanValue)new BooleanValue(this, "Chat message gomme", true, this.oldgommeModeSettings)
         .withDisplayName("Send chat message");
      normalModeSettings2 = this.oldgommeModeSettings;
      SettingGroup settingGroup10 = normalModeSettings2;
      this.chatMessageGomme = (BooleanValue)booleanValue21.withVisibility(() -> settingGroup10.isVisible());
      this.notificationGomme = (BooleanValue)((BooleanValue)new BooleanValue(this, "Notification gomme", true, this.oldgommeModeSettings)
            .withDisplayName("Show notification"))
         .withVisibility(() -> this.isGommeNotificationVisible());
      BooleanValue booleanValue25 = (BooleanValue)new BooleanValue(this, "Acoustic warning gomme", true, this.oldgommeModeSettings)
         .withDisplayName("Acoustic warning");
      normalModeSettings2 = this.oldgommeModeSettings;
      SettingGroup settingGroup11 = normalModeSettings2;
      this.acousticWarningGomme = (BooleanValue)booleanValue25.withVisibility(() -> settingGroup11.isVisible());
      this.otherModeSettings = new SettingGroup(this, "Other-Mode settings").visibleWhen(StaffDetectorModeOption.OTHER::isSelected);
      BooleanValue booleanValue27 = (BooleanValue)new BooleanValue(this, "Show in spectator list other", true, this.otherModeSettings)
         .withDisplayName("Show in spectator list");
      normalModeSettings2 = this.otherModeSettings;
      SettingGroup settingGroup12 = normalModeSettings2;
      this.showInSpectatorListOther = (BooleanValue)booleanValue27.withVisibility(() -> settingGroup12.isVisible());
      BooleanValue booleanValue29 = (BooleanValue)new BooleanValue(this, "Chat message other", true, this.otherModeSettings)
         .withDisplayName("Send chat message");
      normalModeSettings2 = this.otherModeSettings;
      SettingGroup settingGroup13 = normalModeSettings2;
      this.chatMessageOther = (BooleanValue)booleanValue29.withVisibility(() -> settingGroup13.isVisible());
      this.notificationOther = (BooleanValue)((BooleanValue)new BooleanValue(this, "Notification other", true, this.otherModeSettings)
            .withDisplayName("Show notification"))
         .withVisibility(() -> this.isOtherNotificationVisible());
      BooleanValue booleanValue33 = (BooleanValue)new BooleanValue(this, "Acoustic warning other", true, this.otherModeSettings)
         .withDisplayName("Acoustic warning");
      normalModeSettings2 = this.otherModeSettings;
      SettingGroup settingGroup14 = normalModeSettings2;
      this.acousticWarningOther = (BooleanValue)booleanValue33.withVisibility(() -> settingGroup14.isVisible());
      this.listbasedModeSettings = new SettingGroup(this, "ListBased-Mode settings").visibleWhen(StaffDetectorModeOption.LIST_BASED::isSelected);
      StringValue setting = new StringValue(this, "Lists", "GommeHDDefault", new String[0], this.listbasedModeSettings);
      normalModeSettings2 = this.listbasedModeSettings;
      SettingGroup settingGroup15 = normalModeSettings2;
      this.lists = (StringValue)((StringValue)setting.withVisibility(() -> settingGroup15.isVisible())).withChangeListener(() -> this.loadSelectedStaffList());
      BooleanValue booleanValue35 = (BooleanValue)new BooleanValue(this, "Show in spectator list list based", true, this.listbasedModeSettings)
         .withDisplayName("Show in spectator list");
      normalModeSettings2 = this.listbasedModeSettings;
      SettingGroup settingGroup16 = normalModeSettings2;
      this.showInSpectatorListListBased = (BooleanValue)booleanValue35.withVisibility(() -> settingGroup16.isVisible());
      BooleanValue booleanValue37 = (BooleanValue)new BooleanValue(this, "Chat message list based", true, this.listbasedModeSettings)
         .withDisplayName("Send chat message");
      final SettingGroup listbasedModeSettings2 = this.listbasedModeSettings;
      this.chatMessageListBased = (BooleanValue)booleanValue37.withVisibility(() -> listbasedModeSettings2.isVisible());
      this.notificationListBased = (BooleanValue)((BooleanValue)new BooleanValue(this, "Notification list based", true, this.listbasedModeSettings)
            .withDisplayName("Show notification"))
         .withVisibility(() -> this.isListNotificationVisible());
      BooleanValue booleanValue41 = (BooleanValue)new BooleanValue(this, "Acoustic warning list based", true, this.listbasedModeSettings)
         .withDisplayName("Acoustic warning");
      final SettingGroup listbasedModeSettings3 = this.listbasedModeSettings;
      this.acousticWarningListBased = (BooleanValue)booleanValue41.withVisibility(() -> listbasedModeSettings3.isVisible());
      DoubleValue acousticWaringVolumeSetting = new DoubleValue(this, "Acoustic waring volume", 93.0, 0.0, 100.0, 0);
      SettingVisibilityCondition condition29 = () -> this.acousticWarningNormal.getValue() && this.acousticWarningNormal.isVisible()
         || this.acousticWarningGomme.getValue() && this.acousticWarningGomme.isVisible()
         || this.acousticWarningOther.getValue() && this.acousticWarningOther.isVisible()
         || this.acousticWarningListBased.getValue() && this.acousticWarningListBased.isVisible();
      this.acousticWaringVolume = acousticWaringVolumeSetting.visibleWhen(condition29);
      DoubleValue scaleSetting = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2);
      SettingVisibilityCondition condition30 = () -> this.showInSpectatorListNormal.getValue() && this.showInSpectatorListNormal.isVisible()
         || this.showInSpectatorListGomme.getValue() && this.showInSpectatorListGomme.isVisible()
         || this.showInSpectatorListOther.getValue() && this.showInSpectatorListOther.isVisible()
         || this.showInSpectatorListListBased.getValue() && this.showInSpectatorListListBased.isVisible();
      this.scale = scaleSetting.visibleWhen(condition30);
      this.blurShadowSettings = (BlurShadowSettings)new BlurShadowSettings(this)
         .withCustomShadowColor(Color.black)
         .withVisibility(() -> this.isBlurShadowVisible());
      this.timeHelper = new TimeHelper();
      this.gommeTabSpectators = new ArrayList();
      this.gommeDetectedStaff = new HashSet();
      this.gommeSeenPlayersTimestamps = new HashMap();
      this.simpleStaffDetected = false;
      this.listDetectedStaff = new HashSet();
      this.configuredStaffNames = new HashSet();
      this.otherModeLastDetectedMs = 0L;
      this.normalDetectedStaff = new HashSet();
      this.spectatorOverlayEntries = new HashMap();
      this.pendingLookupTasks = new ArrayList();
      this.activeLookupFuture = null;
      this.extractDefaultStaffLists();
   }

   @Override
   public void onEnable() {
      this.refreshStaffListOptions();
      this.clearAllDetectedStaff();
      this.spectatorOverlayEntries.clear();
      this.gommeSeenPlayersTimestamps.clear();
      this.checkDelay.nextValue();
      this.simpleStaffDetected = false;
   }

   @Override
   public void onDisable() {
      this.clearAllDetectedStaff();
      this.spectatorOverlayEntries.clear();
      this.gommeSeenPlayersTimestamps.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (mc.f_70816363 == null && !this.spectatorOverlayEntries.isEmpty() && !KeyboardInputUtil.isKeyDown(15)) {
         GL11.glPushMatrix();
         GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
         double value = this.scale.getValue();
         GL11.glScaled(value, value, 1.0);
         C_43718703 sr2 = Ctors.new_Window(mc.f_31800787 * (1.0 / value), mc.f_74192110 * (1.0 / value), (int)value);
         C_23014920 fontRendererObj = mc.f_21497584;
         int n = sr2.m_39119333() / 2;
         String str = "Spectators:";
         int n2 = fontRendererObj.m_09235706(str) + 4;
         int n3 = fontRendererObj.f_30706543 + 2;

         for (String str2 : this.spectatorOverlayEntries.keySet()) {
            n3 += 11;
            int n4 = fontRendererObj.m_09235706(str2) + 4;
            if (n4 > n2) {
               n2 = n4;
            }
         }

         int n5 = n2;
         int n6 = n3;
         C_37925375.m_55656894(770, 771, 1, 0);
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
            byte b = 1;
            if (shaderRenderPass == ShaderRenderPass.SHADOW) {
               RenderUtil.drawRect(n - n5 / 2, 0, n + n5 / 2, b + n6, this.blurShadowSettings.resolveShadowColor(Color.black.getRGB()));
            } else {
               RenderUtil.drawRect(n - n5 / 2, 0, n + n5 / 2, b + n6, 0, 0, 0, 150);
            }

            RenderUtil.drawRect(n - n5 / 2, 11, n + n5 / 2, 12, 0, 0, 0);
            if (shaderRenderPass == ShaderRenderPass.NONE) {
               fontRendererObj.m_72964882(str, n - fontRendererObj.m_09235706(str) / 2, b, Augustus.getInstance().getClientColor());
               b = 13;

               for (String str3 : this.spectatorOverlayEntries.keySet()) {
                  Boolean bool = (Boolean)this.spectatorOverlayEntries.get(str3);
                  if (bool != null) {
                     Color color2 = bool ? Color.RED : Color.LIGHT_GRAY;
                     fontRendererObj.m_72964882(str3, n - fontRendererObj.m_09235706(str3) / 2, b, color2.getRGB());
                     b = (byte)(b + 11);
                  }
               }
            }
         });
         GL11.glPopMatrix();
         RenderUtil.resetGlColorState();
      }
   }

   @Override
   public void onTick() {
      this.rebuildSpectatorOverlayMap();
      if (StaffDetectorModeOption.GOMME.isSelected()
         && this.timeHelper.reached((long)this.checkDelay.getLastIntValue())
         && !(mc.f_70816363 instanceof C_63704535)) {
         this.checkDelay.nextValue();
         this.timeHelper.reset();
         this.sendGommeTabCompleteProbe();

         for (C_97147141 networkPlayerInfo : mc.m_55181026().m_14477822()) {
            String name2 = networkPlayerInfo.m_15269411().getName();
            this.gommeSeenPlayersTimestamps.remove(name2);
            this.gommeSeenPlayersTimestamps.put(name2, System.currentTimeMillis());
         }

         LinkedList<String> list = new LinkedList();

         for (String str : this.gommeSeenPlayersTimestamps.keySet()) {
            Long val = (Long)this.gommeSeenPlayersTimestamps.get(str);
            if (val == null || val + 15000L < System.currentTimeMillis() && !this.gommeTabSpectators.contains(str)) {
               list.add(str);
            }
         }

         for (String str2 : list) {
            this.gommeSeenPlayersTimestamps.remove(str2);
         }

         for (String str3 : this.gommeTabSpectators) {
            if (this.gommeSeenPlayersTimestamps.get(str3) == null) {
               if (this.acousticWarningGomme.getValue()) {
                  this.playWarningSound();
               }

               this.gommeDetectedStaff.add(str3);
               this.gommeSeenPlayersTimestamps.put(str3, System.currentTimeMillis());
            }
         }
      }

      if (StaffDetectorModeOption.LIST_BASED.isSelected() && !this.configuredStaffNames.isEmpty()) {
         for (C_97147141 networkPlayerInfo2 : mc.m_55181026().m_14477822()) {
            if (networkPlayerInfo2 != null && networkPlayerInfo2.m_15269411() != null) {
               this.checkListBasedStaffName(networkPlayerInfo2.m_15269411().getName());
            }
         }

         for (C_42232651 entity : mc.f_26407825.f_97717459) {
            if (entity instanceof C_40996800) {
               this.checkListBasedStaffName(((C_40996800)entity).m_37763343().getName());
            }
         }
      }

      if (StaffDetectorModeOption.NORMAL.isSelected()
         && !this.pendingLookupTasks.isEmpty()
         && (this.activeLookupFuture == null || !this.activeLookupFuture.isDone())) {
         this.activeLookupFuture = CompletableFuture.runAsync((Runnable)this.pendingLookupTasks.get(0));
         this.pendingLookupTasks.remove(0);
      }

      this.pruneDisabledModeState();
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.clearAllDetectedStaff();
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         if (StaffDetectorModeOption.NORMAL.isSelected() && packet instanceof C_70759607) {
            C_70759607 packet2 = (C_70759607)packet;
            if (Objects.requireNonNull(packet2.m_57710028()) == C_20916865.f_34018823) {
               this.pendingLookupTasks
                  .add(
                     () -> {
                        LinkedList list = new LinkedList();

                        for (C_05019996 addPlayerData : packet2.getPlayers()) {
                           if (!mc.m_55181026().getPlayerInfoMap2().containsKey(addPlayerData.m_76633095().getId())) {
                              UUID id = addPlayerData.m_76633095().getId();

                              try {
                                 HttpURLConnection conn = (HttpURLConnection)new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + id)
                                    .openConnection();
                                 conn.setRequestMethod("GET");
                                 conn.setConnectTimeout(20000);
                                 conn.connect();
                                 BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                                 String str = "";
                                 StringBuilder sb = new StringBuilder();

                                 while ((str = reader.readLine()) != null) {
                                    sb.append(str);
                                 }

                                 conn.disconnect();
                                 IOUtils.closeQuietly(reader);
                                 String[] parts = sb.toString().split("\"");
                                 this.handleNormalStaffDetected(parts[7]);
                                 list.add(parts[7]);
                              } catch (Exception var11x) {
                                 if (!this.excludeRawUuids.getValue()) {
                                    String str3 = id.toString();
                                    this.handleNormalStaffDetected(str3);
                                    list.add(str3);
                                 }
                              }
                           }
                        }

                        this.normalDetectedStaff.removeIf(obj -> !list.contains(obj));
                     }
                  );
            }
         }

         if (StaffDetectorModeOption.SIMPLE.isSelected() && packet instanceof C_70759607) {
            C_70759607 packet4 = (C_70759607)packet;
            if (packet4.m_57710028() == C_20916865.f_34018823) {
               List players = packet4.getPlayers();
               int n = players == null ? 0 : players.size();
               C_88014908 netHandler = mc.m_55181026();
               if (n != (netHandler == null ? 0 : netHandler.m_14477822().size())) {
                  if (!this.simpleStaffDetected) {
                     if (this.acousticWarningSimple.getValue()) {
                        this.playWarningSound();
                     }

                     if (this.chatMessageSimple.getValue()) {
                        String str4 = "unknown";
                        this.sendStaffChatAlert(StaffDetectorModeOption.SIMPLE, str4);
                     }

                     if (this.notificationSimple.getValue()) {
                        String str5 = "unknown";
                        this.sendStaffNotification(StaffDetectorModeOption.SIMPLE, str5);
                     }
                  }

                  this.simpleStaffDetected = true;
               } else {
                  this.simpleStaffDetected = false;
               }
            }
         }

         if (StaffDetectorModeOption.GOMME.isSelected() && packet instanceof C_24802826 && !(mc.f_70816363 instanceof C_63704535)) {
            String[] matches = ((C_24802826)packet).getMatches();
            ArrayList<String> list2 = new ArrayList();

            for (String str6 : matches) {
               boolean flag = !str6.equals(mc.f_69329575.m_46001946());

               for (C_97147141 networkPlayerInfo : mc.m_55181026().m_14477822()) {
                  if (!networkPlayerInfo.m_15269411().getName().equals(mc.f_28396371.m_37763343().getName())) {
                     String str7 = networkPlayerInfo.m_93267006() != null
                        ? networkPlayerInfo.m_93267006().m_30058393()
                        : C_97595263.m_12027240(networkPlayerInfo.m_04726704(), networkPlayerInfo.m_15269411().getName());
                     if (str7.contains(str6)) {
                        flag = false;
                        break;
                     }
                  }
               }

               if (flag) {
                  list2.add(str6);
               }

               if (this.chatMessageGomme.getValue() || this.notificationGomme.getValue()) {
                  for (String str8 : list2) {
                     if (!this.gommeTabSpectators.contains(str8)) {
                        if (this.chatMessageGomme.getValue()) {
                           this.sendStaffChatAlert(StaffDetectorModeOption.GOMME, str8);
                        }

                        if (this.notificationGomme.getValue()) {
                           this.sendStaffNotification(StaffDetectorModeOption.GOMME, str8);
                        }
                     }
                  }
               }

               this.gommeTabSpectators.clear();
               this.gommeTabSpectators.addAll(list2);
            }
         }

         if (StaffDetectorModeOption.OTHER.isSelected()) {
            long currentTimeMs = System.currentTimeMillis();
            if (packet instanceof C_26792765 && mc.f_26407825.m_99124674(((C_26792765)packet).m_99921793()) == null
               || packet instanceof C_48216712 && mc.f_26407825.m_99124674(((C_48216712)packet).getEntityId()) == null
               || packet instanceof C_14614014 && mc.f_26407825.m_99124674(((C_14614014)packet).m_55292927()) == null) {
               if (this.getOtherModeLastDetectedMs() == 0L) {
                  if (this.acousticWarningOther.getValue()) {
                     this.playWarningSound();
                  }

                  if (this.chatMessageOther.getValue()) {
                     String str9 = "unknown";
                     this.sendStaffChatAlert(StaffDetectorModeOption.OTHER, str9);
                  }

                  if (this.notificationOther.getValue()) {
                     String str10 = "unknown";
                     this.sendStaffNotification(StaffDetectorModeOption.OTHER, str10);
                  }
               }

               this.setOtherModeLastDetectedMs(currentTimeMs);
            }

            if (currentTimeMs - this.getOtherModeLastDetectedMs() > 30000L) {
               this.setOtherModeLastDetectedMs(0L);
            }
         }
      }
   }

   private void checkListBasedStaffName(String str) {
      if (this.configuredStaffNames.contains(str) && !this.listDetectedStaff.contains(str)) {
         if (this.acousticWarningListBased.getValue()) {
            this.playWarningSound();
         }

         if (this.chatMessageListBased.getValue()) {
            this.sendStaffChatAlert(StaffDetectorModeOption.LIST_BASED, str);
         }

         if (this.notificationListBased.getValue()) {
            this.sendStaffNotification(StaffDetectorModeOption.LIST_BASED, str);
         }

         this.listDetectedStaff.add(str);
      }
   }

   private void handleNormalStaffDetected(String str) {
      if (!this.normalDetectedStaff.contains(str)) {
         this.normalDetectedStaff.add(str);
         if (this.acousticWarningNormal.getValue()) {
            this.playWarningSound();
         }

         if (this.chatMessageNormal.getValue()) {
            this.sendStaffChatAlert(StaffDetectorModeOption.NORMAL, str);
         }

         if (this.notificationNormal.getValue()) {
            this.sendStaffNotification(StaffDetectorModeOption.NORMAL, str);
         }
      }
   }

   private void sendStaffChatAlert(StaffDetectorModeOption staffDetectorModeOption, String str) {
      this.sendChatMessage("§4§lStaff detected (" + staffDetectorModeOption.getName() + "):§6 " + str);
   }

   private void sendStaffNotification(StaffDetectorModeOption staffDetectorModeOption, String str) {
      if (Augustus.getInstance().getModuleManager().notifications.isToggled() && NotificationCategoryOption.VANISH_NOTIFICATION.isSelected()) {
         String str2 = "§4§lStaff detected (" + staffDetectorModeOption.getName() + "):§6 " + str;
         NotificationLevel info = NotificationLevel.INFO;
         NotificationManager.pushNotification("VanishNotify", str2, info);
      }
   }

   private void sendGommeTabCompleteProbe() {
      C_32594356 pos = null;
      if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
         pos = mc.f_81460813.m_76126067();
      }

      mc.f_28396371.f_92520382.m_43500316(new C_59311987("/tp ", pos));
   }

   private void rebuildSpectatorOverlayMap() {
      this.spectatorOverlayEntries.clear();
      if (StaffDetectorModeOption.GOMME.isSelected() && this.showInSpectatorListGomme.getValue()) {
         for (String str : this.gommeTabSpectators) {
            this.spectatorOverlayEntries.put(str, this.gommeDetectedStaff.contains(str));
         }
      }

      if (StaffDetectorModeOption.OTHER.isSelected() && this.showInSpectatorListOther.getValue() && this.getOtherModeLastDetectedMs() != 0L) {
         this.spectatorOverlayEntries.put("Unknown Staff", true);
      }

      if (StaffDetectorModeOption.SIMPLE.isSelected() && this.showInSpectatorListSimple.getValue() && this.simpleStaffDetected) {
         this.spectatorOverlayEntries.put("Unknown Staff", true);
      }

      if (StaffDetectorModeOption.LIST_BASED.isSelected() && this.showInSpectatorListListBased.getValue()) {
         for (String str2 : this.listDetectedStaff) {
            this.spectatorOverlayEntries.put(str2, true);
         }
      }

      if (StaffDetectorModeOption.NORMAL.isSelected() && this.showInSpectatorListNormal.getValue()) {
         for (String str3 : this.normalDetectedStaff) {
            this.spectatorOverlayEntries.put(str3, true);
         }
      }
   }

   private void pruneDisabledModeState() {
      if (!StaffDetectorModeOption.LIST_BASED.isSelected()) {
         this.listDetectedStaff.clear();
      }

      if (!StaffDetectorModeOption.GOMME.isSelected()) {
         this.gommeTabSpectators.clear();
         this.gommeDetectedStaff.clear();
      }

      if (!StaffDetectorModeOption.OTHER.isSelected()) {
         this.setOtherModeLastDetectedMs(0L);
      }

      if (!StaffDetectorModeOption.NORMAL.isSelected()) {
         this.normalDetectedStaff.clear();
      }
   }

   private void clearAllDetectedStaff() {
      this.gommeTabSpectators.clear();
      this.gommeDetectedStaff.clear();
      this.listDetectedStaff.clear();
      this.setOtherModeLastDetectedMs(0L);
      this.normalDetectedStaff.clear();
   }

   private void extractDefaultStaffLists() {
      String str = Augustus.getInstance().getName().toLowerCase() + "/stafflists";
      ClientFileUtil.extractResource("assets/augustus/stafflists/BlocksMCDefault.txt", str, true);
      str = Augustus.getInstance().getName().toLowerCase() + "/stafflists";
      ClientFileUtil.extractResource("assets/augustus/stafflists/HypixelDefault.txt", str, true);
      str = Augustus.getInstance().getName().toLowerCase() + "/stafflists";
      ClientFileUtil.extractResource("assets/augustus/stafflists/GamsterDefault.txt", str, true);
      str = Augustus.getInstance().getName().toLowerCase() + "/stafflists";
      ClientFileUtil.extractResource("assets/augustus/stafflists/GommeHDDefault.txt", str, true);
      str = Augustus.getInstance().getName().toLowerCase() + "/stafflists";
      ClientFileUtil.extractResource("assets/augustus/stafflists/PikaDefault.txt", str, true);
      this.refreshStaffListOptions();
   }

   private void refreshStaffListOptions() {
      File file = new File(STAFF_LISTS_DIR);
      ClientFileUtil.ensureDirectory(STAFF_LISTS_DIR);
      File[] files = file.listFiles();
      if (files != null) {
         List<String> list = Arrays.stream(files)
            .filter(file2 -> file2 != null && file2.getName().endsWith(".txt"))
            .map(file3 -> file3.getName().substring(0, Math.max(0, file3.getName().length() - 4)))
            .collect(Collectors.toList());
         boolean flag = list.contains(this.lists.getSelectedValue());
         String[] strings = list.toArray(new String[0]);
         if (!flag) {
            String str = strings[0];
            this.lists.setSelectedValue(str);
         }

         this.lists.setOptions(strings);
         this.loadSelectedStaffList();
      }
   }

   private void loadSelectedStaffList() {
      File file = new File(STAFF_LISTS_DIR);
      ClientFileUtil.ensureDirectory(STAFF_LISTS_DIR);
      File[] files = file.listFiles();
      if (files != null) {
         Stream<File> stream = Arrays.stream(files);
         File file2 = stream.filter(obj -> obj.getName().equals(this.lists.getSelectedValue() + ".txt")).findFirst().orElse(null);
         if (file2 != null) {
            ArrayList list = new ArrayList(ClientFileUtil.readAllLines(file2.getAbsolutePath()));
            list.replaceAll(obj2 -> {
               if (((String)obj2).contains(" ")) {
                  obj2 = StringUtils.replace((String)obj2, " ", "");
               }

               return obj2;
            });
            this.configuredStaffNames.clear();
            this.configuredStaffNames.addAll(list);
            this.sendChatMessage("Loaded " + list.size() + " staff names!");
         }
      }
   }

   private void playWarningSound() {
      mc.m_08508000()
         .m_76360080(SimpleSoundInstanceStatics.createWithVolume(ClientSounds.AUGUSTUS_TEXTURE7, (float)(this.acousticWaringVolume.getValue() / 100.0)));
   }

   private synchronized long getOtherModeLastDetectedMs() {
      return this.otherModeLastDetectedMs;
   }

   private synchronized void setOtherModeLastDetectedMs(long l) {
      this.otherModeLastDetectedMs = l;
   }

   public boolean hasConfirmedStaff() {
      for (String str : this.spectatorOverlayEntries.keySet()) {
         Boolean bool = (Boolean)this.spectatorOverlayEntries.get(str);
         if (bool != null && bool) {
            return true;
         }
      }

      return false;
   }

   private boolean isVanishNotificationActive() {
      return ClientManagers.moduleManager.oldNotification.isToggled() && NotificationCategoryOption.VANISH_NOTIFICATION.isSelected();
   }

   private boolean isBlurShadowVisible() {
      return this.showInSpectatorListNormal.getValue() && this.showInSpectatorListNormal.isVisible()
         || this.showInSpectatorListGomme.getValue() && this.showInSpectatorListGomme.isVisible()
         || this.showInSpectatorListOther.getValue() && this.showInSpectatorListOther.isVisible()
         || this.showInSpectatorListListBased.getValue() && this.showInSpectatorListListBased.isVisible();
   }

   private boolean isListNotificationVisible() {
      return this.listbasedModeSettings.isVisible() && this.isVanishNotificationActive();
   }

   private boolean isOtherNotificationVisible() {
      return this.otherModeSettings.isVisible() && this.isVanishNotificationActive();
   }

   private boolean isGommeNotificationVisible() {
      return this.oldgommeModeSettings.isVisible() && this.isVanishNotificationActive();
   }

   private boolean isNormalNotificationVisible() {
      return this.normalModeSettings.isVisible() && this.isVanishNotificationActive();
   }
}
