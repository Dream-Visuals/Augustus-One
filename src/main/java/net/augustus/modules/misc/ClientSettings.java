package net.augustus.modules.misc;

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
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Style;
import net.minecraft.text.HoverEvent.Action;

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
      Packet packet = event.getPacket();
      if (packet instanceof ChatMessageS2CPacket && this.chatCopySymbol.getValue()) {
         ChatMessageS2CPacket chatPacket = (ChatMessageS2CPacket)packet;
         if (chatPacket.getType() == 2) {
            return;
         }

         String stripped = StringUtils.stripFormatting(chatPacket.getMessage().getString());
         if (!stripped.replace(" ", "").isEmpty()) {
            LiteralText copySymbol = new LiteralText(Formatting.DARK_GRAY + "✍");
            Style style = new Style()
               .setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new LiteralText(Formatting.GRAY + "Copy message")))
               .setClickEvent(new ClickEvent(net.minecraft.text.ClickEvent.Action.SUGGEST_COMMAND, stripped));
            copySymbol.setStyle(style);
            chatPacket.getMessage().append(new LiteralText(Formatting.RESET + " "));
            chatPacket.getMessage().append(copySymbol);
         }
      }
   }

   @Override
   public void onLateTick() {
      GameRenderer.shaderProgramSwitchEnabled = this.tryFixingRendermodulesWithOptifineShaders.getValue();
      GameRenderer.shaderNameTagFix = this.tryFixingNametagsWithOptifineShaders.getValue();
      if (HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN && mc.player != null && this.holidaySoundTimer.reached(this.halloweenSoundDelay)) {
         ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE14);
         this.halloweenSoundDelay = DefaultRandomGenerator.instance.nextLong(220000L, 500000L);
         this.holidaySoundTimer.reset();
      }

      if (HolidayDetector.getCurrentHoliday() == ClientHoliday.FIRST_APRIL && mc.player != null && this.holidaySoundTimer.reached(this.aprilFoolsSoundDelay)) {
         ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE12);
         this.aprilFoolsSoundDelay = DefaultRandomGenerator.instance.nextLong(800000L, 1000000L);
         this.holidaySoundTimer.reset();
      }
   }

   @Override
   public void onPreTick() {
      boolean shadersCompatible = BlurShadowManager.isShadersCompatible();
      if (this.lastBlurState != shadersCompatible) {
         WindowResizeListener.postWindowResize(mc.width, mc.height);
         this.lastBlurState = shadersCompatible;
      }
   }

   public static void renderMainMenuAccountInfo() {
      if (!ClientManagers.moduleManager.clientSettings.hideMainMenuAccountInfos.getValue()) {
         ProxyEntry proxy = Augustus.getInstance().getProxy();
         String statusColor = mc.session.getAccessToken().length() < 5 ? "§c" : "§a";
         mc.textRenderer.drawWithShadow("Account: " + statusColor + mc.getSession().getUsername(), 2.0F, 2.0F, -1);
         mc.textRenderer.drawWithShadow("Proxy: " + (proxy == null ? "§cNot connected!" : "§7" + proxy.getHost() + ":" + proxy.getPort()), 2.0F, 12.0F, -1);
      }
   }

   public static void playButtonClickSound() {
      switch (Augustus.getInstance().getModuleManager().clientSettings.mode.getSelectedValue()) {
         case "Vanilla":
            mc.getSoundManager().play(SimpleSoundInstance.of(new Identifier("gui.button.press"), 1.0F));
            break;
         case "Piano":
         case "Sigma":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE);
      }
   }

   public static void playModuleEnableSound() {
      switch (Augustus.getInstance().getModuleManager().clientSettings.mode.getSelectedValue()) {
         case "Vanilla":
            mc.getSoundManager().play(SimpleSoundInstance.of(ClientSounds.GUI_TEXTURE, 1.0F));
            break;
         case "Piano":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE5);
            break;
         case "Sigma":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE4);
      }
   }

   public static void playModuleDisableSound() {
      switch (Augustus.getInstance().getModuleManager().clientSettings.mode.getSelectedValue()) {
         case "Vanilla":
            mc.getSoundManager().play(SimpleSoundInstance.of(ClientSounds.GUI_TEXTURE, 1.0F));
            break;
         case "Piano":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE13);
            break;
         case "Sigma":
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE11);
      }
   }
}
