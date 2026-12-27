package net.augustus.modules.misc;

import io.netty.buffer.Unpooled;
import java.awt.Color;
import java.util.Random;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.settings.TextInputSetting;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.resource.language.Language;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;

public class ClientSpoofer extends Module implements PacketListener {
   private final StringValue clients = (StringValue)new StringValue(
         this, "Clients", "Default", new String[]{"Default", "LabyMod", "CheatBreaker", "PvPLounge", "Lunar", "Badlion", "Custom", "CancelPacket"}
      )
      .markVisualOnly();
   public final TextInputSetting customSpoofString = (TextInputSetting)((TextInputSetting)new TextInputSetting(this, "Custom spoof string", "Example Text")
         .withVisibility(() -> this.isCustomClientMode()))
      .markVisualOnly();
   private final BooleanValue randomizeClientSettings = (BooleanValue)new BooleanValue(this, "RandomizeClientSettings", false).markVisualOnly();
   private final BooleanValue generateNewRandomizationOnlyAfterAccountchange;
   private final RandomizedRangeSettings randomViewDistance;
   private String lastPlayerUuid;
   private ClientSettingsC2SPacket cachedClientSettingsPacket;

   public ClientSpoofer() {
      super("ClientSpoofer", "KundenVernebler", new Color(163, 240, 223), Categorys.MISC);
      BooleanValue booleanValue = new BooleanValue(this, "GenerateNewRandomizationOnlyAfterAccountchange", false);
      BooleanValue booleanValue2 = this.randomizeClientSettings;
      BooleanValue booleanValue3 = booleanValue2;
      this.generateNewRandomizationOnlyAfterAccountchange = (BooleanValue)((BooleanValue)booleanValue.withVisibility(() -> booleanValue3.getValue()))
         .markVisualOnly();
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "RandomViewDistance", 10.0, 12.0, 2.0, 16.0, 0);
      booleanValue2 = this.randomizeClientSettings;
      BooleanValue booleanValue4 = booleanValue2;
      this.randomViewDistance = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> booleanValue4.getValue()))
         .markAllVisualOnly();
      this.lastPlayerUuid = "";
      this.cachedClientSettingsPacket = null;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketSendNetty(EventPacket event) {
      Packet packet = event.getPacket();
      if ((packet instanceof CustomPayloadC2SPacket || packet instanceof ClientSettingsC2SPacket) && !mc.isIntegratedServerRunning()) {
         if (packet instanceof CustomPayloadC2SPacket) {
            this.spoofBrandPayload((CustomPayloadC2SPacket)packet, event);
         }

         if (packet instanceof ClientSettingsC2SPacket && this.randomizeClientSettings.getValue()) {
            ClientSettingsC2SPacket packet3 = (ClientSettingsC2SPacket)packet;
            Object[] array = mc.getLanguageManager().getLanguageMap().values().toArray();
            if (array.length > 0 && array[0] instanceof Language[]) {
               String str = mc.getSession() == null ? "" : mc.getSession().getUuid();
               if (!this.generateNewRandomizationOnlyAfterAccountchange.getValue()
                  || !this.lastPlayerUuid.equals(str)
                  || this.cachedClientSettingsPacket == null) {
                  packet3.setLang(
                     ((Language[])array)[DefaultRandomGenerator.instance.nextInt(0, mc.getLanguageManager().getLanguageMap().values().size() - 1)].getCode()
                  );
                  int n2 = (int)this.randomViewDistance.nextValue();
                  mc.options.viewDistance = n2;
                  packet3.setView(n2);
                  packet3.setEnableColors(new Random().nextBoolean());
               } else if (this.generateNewRandomizationOnlyAfterAccountchange.getValue() && this.lastPlayerUuid.equals(str)) {
                  packet3.setLang(this.cachedClientSettingsPacket.getLanguage());
                  int view = this.cachedClientSettingsPacket.getView();
                  mc.options.viewDistance = view;
                  packet3.setView(view);
                  packet3.setEnableColors(this.cachedClientSettingsPacket.getChatColors());
               }

               this.lastPlayerUuid = str;
               this.cachedClientSettingsPacket = packet3;
            }
         }
      }
   }

   private void spoofBrandPayload(CustomPayloadC2SPacket packet, EventPacket event) {
      if (packet.getChannel().equals("MC|Brand")) {
         switch (this.clients.getSelectedValue()) {
            case "LabyMod":
               this.setBrandPayloadData(packet, "LMC");
               break;
            case "CheatBreaker":
               this.setBrandPayloadData(packet, "CB");
               break;
            case "PvPLounge":
               this.setBrandPayloadData(packet, "PLC18");
               break;
            case "Lunar":
               this.setBrandPayloadData(packet, "Lunar-Client");
               break;
            case "Badlion":
               this.setBrandPayloadData(packet, "badlion");
               break;
            case "Custom":
               this.setBrandPayloadData(packet, this.customSpoofString.getValue());
               break;
            case "CancelPacket":
               event.cancel();
         }
      }
   }

   private void setBrandPayloadData(CustomPayloadC2SPacket packet, String str) {
      packet.setData(new PacketByteBuf(Unpooled.buffer()).writeString(str));
   }

   private boolean isCustomClientMode() {
      return this.clients.getSelectedValue().equals("Custom");
   }
}
