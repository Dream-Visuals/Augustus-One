package net.augustus.modules.misc;

import fr.augustusfabric.added.GameRendererStatics;
import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventManager;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.WindowResizeListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.StringValue;
import net.augustus.utils.ClientHoliday;
import net.augustus.utils.HolidayDetector;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.audio.ClientSounds;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.network.ProxyEntry;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.unmapped.C_02777445;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_50927867;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_47749898.C_56863378;
import net.minecraft.unmapped.C_63482794.C_03200280;

public class ClientSettings extends Module implements TickListener, PacketListener {
   private final SettingGroup guiButtons = (SettingGroup)new SettingGroup(this, "GuiButtons", true).markVisualOnly();
   public final BooleanValue roundedButtons = (BooleanValue)new BooleanValue(this, "RoundedButtons", true, this.guiButtons).markVisualOnly();
   public final DoubleValue roundFactor = (DoubleValue)new DoubleValue(this, "RoundFactor", 2.0, 1.0, 20.0, 0, this.guiButtons)
      .visibleWhen(this.roundedButtons::getValue)
      .markVisualOnly();
   private final SettingGroup sounds = (SettingGroup)new SettingGroup(this, "Sounds", true).markVisualOnly();
   public final StringValue mode = (StringValue)new StringValue(this, "Mode", "Sigma", new String[]{"Vanilla", "Sigma", "Piano"}, this.sounds).markVisualOnly();
   public final BooleanValue moduleToggleSound = (BooleanValue)new BooleanValue(this, "ModuleToggleSound", true, this.sounds).markVisualOnly();
   public final BooleanValue welcomeSound = (BooleanValue)new BooleanValue(this, "WelcomeSound", true, this.sounds).markVisualOnly();
   private final SettingGroup commandStuff = (SettingGroup)new SettingGroup(this, "CommandStuff", true).markVisualOnly();
   public final StringValue commandPrefixes = (StringValue)new StringValue(
         this, "CommandPrefixes", ".", new String[]{".", "-", "_", ":", ",", "+", "!", "#", "?", "\\", ">", "<"}, this.commandStuff
      )
      .markVisualOnly();
   private final SettingGroup configSettings = (SettingGroup)new SettingGroup(this, "ConfigSettings", true).markVisualOnly();
   public final BooleanValue loadKeysFromConfigs = (BooleanValue)new BooleanValue(this, "LoadKeysFromConfigs", false, this.configSettings).markVisualOnly();
   private final SettingGroup chatSettings = (SettingGroup)new SettingGroup(this, "ChatSettings", true).markVisualOnly();
   private final BooleanValue chatCopySymbol = (BooleanValue)new BooleanValue(this, "ChatCopySymbol", false, this.chatSettings).markVisualOnly();
   public final BooleanValue fastServerPining1 = (BooleanValue)((BooleanValue)new BooleanValue(this, "FastServerPining1", false).withVisibility(() -> false))
      .markVisualOnly();
   public final StringValue banStatistics = (StringValue)((StringValue)new StringValue(this, "BanStatistics", "Icon", new String[0])
         .withVisibility(() -> false))
      .markVisualOnly();
   public final BooleanValue removeFramerateLimitInScreens = (BooleanValue)new BooleanValue(this, "RemoveFramerateLimitInScreens", true).markVisualOnly();
   public final BooleanValue limitFrameRateIfScreenNotFocused = (BooleanValue)new BooleanValue(this, "LimitFrameRateIfScreenNotFocused", true).markVisualOnly();
   private final SettingGroup backgroundSettings = (SettingGroup)new SettingGroup(this, "BackgroundSettings", true).markVisualOnly();
   public final BooleanValue customBackground = (BooleanValue)new BooleanValue(this, "CustomBackground", true, this.backgroundSettings).markVisualOnly();
   public final BooleanValue mouseInputsOnBackgrounds = (BooleanValue)new BooleanValue(this, "MouseInputsOnBackgrounds", false, this.backgroundSettings)
      .markVisualOnly();
   public final BooleanValue useAntialiasedRoundRects = (BooleanValue)new BooleanValue(this, "UseAntialiasedRoundRects", true).markVisualOnly();
   public final BooleanValue tryFixingRendermodulesWithOptifineShaders = (BooleanValue)new BooleanValue(
         this, "Try fixing rendermodules with optifine shaders", true
      )
      .markVisualOnly();
   public final BooleanValue tryFixingNametagsWithOptifineShaders = (BooleanValue)new BooleanValue(this, "Try fixing nametags with optifine shaders", true)
      .markVisualOnly();
   public final BooleanValue hideMainMenuAccountInfos = (BooleanValue)new BooleanValue(this, "HideMainMenuAccountInfos", false).markVisualOnly();
   public final BooleanValue sideMainMenu = (BooleanValue)new BooleanValue(this, "SideMainMenu", true).markVisualOnly();
   private final TimeHelper holidaySoundTimer = new TimeHelper();
   private long halloweenSoundDelay = DefaultRandomGenerator.instance.nextLong(220000L, 400000L);
   private long aprilFoolsSoundDelay = DefaultRandomGenerator.instance.nextLong(800000L, 1000000L);
   private boolean lastBlurState;

   public ClientSettings() {
      super("ClientSettings", "KundenEinstellungen", true, new Color(158, 168, 50), Categorys.MISC);
      this.setToggled(true);
      EventManager.getEventBus().subscribe(40, this);
      EventManager.getEventBus().subscribe(26, this);
      this.lastBlurState = BlurShadowManager.isShadersCompatible();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_47185453 && this.chatCopySymbol.getValue()) {
         C_47185453 chatPacket = (C_47185453)packet;
         if (chatPacket.m_75486485() == 2) {
            return;
         }

         String stripped = C_02777445.m_45487430(chatPacket.m_02570234().m_30058393());
         if (!stripped.replace(" ", "").isEmpty()) {
            C_69136080 copySymbol = new C_69136080(C_49122968.f_66329312 + "✍");
            C_50927867 style = new C_50927867()
               .m_34059425(new C_47749898(C_56863378.f_02587035, new C_69136080(C_49122968.f_63112394 + "Copy message")))
               .m_77998104(new C_63482794(C_03200280.f_77525978, stripped));
            copySymbol.m_37197707(style);
            chatPacket.m_02570234().m_17670681(new C_69136080(C_49122968.f_97748739 + " "));
            chatPacket.m_02570234().m_17670681(copySymbol);
         }
      }
   }

   @Override
   public void onLateTick() {
      GameRendererStatics.shaderProgramSwitchEnabled = this.tryFixingRendermodulesWithOptifineShaders.getValue();
      GameRendererStatics.shaderNameTagFix = this.tryFixingNametagsWithOptifineShaders.getValue();
      if (HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN && mc.f_28396371 != null && this.holidaySoundTimer.reached(this.halloweenSoundDelay)) {
         ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE14);
         this.halloweenSoundDelay = DefaultRandomGenerator.instance.nextLong(220000L, 500000L);
         this.holidaySoundTimer.reset();
      }

      if (HolidayDetector.getCurrentHoliday() == ClientHoliday.FIRST_APRIL
         && mc.f_28396371 != null
         && this.holidaySoundTimer.reached(this.aprilFoolsSoundDelay)) {
         ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE12);
         this.aprilFoolsSoundDelay = DefaultRandomGenerator.instance.nextLong(800000L, 1000000L);
         this.holidaySoundTimer.reset();
      }
   }

   @Override
   public void onPreTick() {
      boolean shadersCompatible = BlurShadowManager.isShadersCompatible();
      if (this.lastBlurState != shadersCompatible) {
         WindowResizeListener.postWindowResize(mc.f_31800787, mc.f_74192110);
         this.lastBlurState = shadersCompatible;
      }
   }

   public static void renderMainMenuAccountInfo() {
      if (!ClientManagers.moduleManager.clientSettings.hideMainMenuAccountInfos.getValue()) {
         ProxyEntry proxy = Augustus.getInstance().getProxy();
         String statusColor = mc.f_69329575.m_50076801().length() < 5 ? "§c" : "§a";
         mc.f_21497584.m_27673420("Account: " + statusColor + mc.m_69521290().m_46001946(), 2.0F, 2.0F, -1);
         mc.f_21497584.m_27673420("Proxy: " + (proxy == null ? "§cNot connected!" : "§7" + proxy.getHost() + ":" + proxy.getPort()), 2.0F, 12.0F, -1);
      }
   }

   public static void playButtonClickSound() {
      String str = Augustus.getInstance().getModuleManager().clientSettings.mode.getSelectedValue();
      switch (str) {
         case "Vanilla":
            mc.m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("gui.button.press"), 1.0F));
            break;
         case "Piano":
         case "Sigma":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE);
      }
   }

   public static void playModuleEnableSound() {
      String str = Augustus.getInstance().getModuleManager().clientSettings.mode.getSelectedValue();
      switch (str) {
         case "Vanilla":
            mc.m_08508000().m_76360080(C_70106630.m_45291123(ClientSounds.GUI_TEXTURE, 1.0F));
            break;
         case "Piano":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE5);
            break;
         case "Sigma":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE4);
      }
   }

   public static void playModuleDisableSound() {
      String str = Augustus.getInstance().getModuleManager().clientSettings.mode.getSelectedValue();
      switch (str) {
         case "Vanilla":
            mc.m_08508000().m_76360080(C_70106630.m_45291123(ClientSounds.GUI_TEXTURE, 1.0F));
            break;
         case "Piano":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE13);
            break;
         case "Sigma":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE11);
      }
   }
}
