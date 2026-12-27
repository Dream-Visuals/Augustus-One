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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_10517052;
import net.minecraft.unmapped.C_19596493;
import net.minecraft.unmapped.C_55476890;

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
   private C_10517052 cachedClientSettingsPacket;

   public ClientSpoofer() {
      super("ClientSpoofer", "KundenVernebler", new Color(163, 240, 223), Categorys.MISC);
      BooleanValue booleanValue = new BooleanValue(this, "GenerateNewRandomizationOnlyAfterAccountchange", false);
      final BooleanValue booleanValue2 = this.randomizeClientSettings;
      this.generateNewRandomizationOnlyAfterAccountchange = (BooleanValue)((BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue()))
         .markVisualOnly();
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "RandomViewDistance", 10.0, 12.0, 2.0, 16.0, 0);
      final BooleanValue randomizeClientSettings2 = this.randomizeClientSettings;
      this.randomViewDistance = (RandomizedRangeSettings)((RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> randomizeClientSettings2.getValue()))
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
      C_03562565 packet = event.getPacket();
      if ((packet instanceof C_19596493 || packet instanceof C_10517052) && !mc.m_16222516()) {
         if (packet instanceof C_19596493) {
            this.spoofBrandPayload((C_19596493)packet, event);
         }

         if (packet instanceof C_10517052 && this.randomizeClientSettings.getValue()) {
            C_10517052 packet3 = (C_10517052)packet;
            Object[] array = mc.m_38958848().getLanguageMap().values().toArray();
            if (array.length > 0 && array[0] instanceof C_55476890[]) {
               String str = mc.m_69521290() == null ? "" : mc.m_69521290().m_27174212();
               if (!this.generateNewRandomizationOnlyAfterAccountchange.getValue()
                  || !this.lastPlayerUuid.equals(str)
                  || this.cachedClientSettingsPacket == null) {
                  packet3.setLang(
                     ((C_55476890[])array)[DefaultRandomGenerator.instance.nextInt(0, mc.m_38958848().getLanguageMap().values().size() - 1)].m_88805198()
                  );
                  int n2 = (int)this.randomViewDistance.nextValue();
                  mc.f_58088711.f_97289845 = n2;
                  packet3.setView(n2);
                  packet3.setEnableColors(new Random().nextBoolean());
               } else if (this.generateNewRandomizationOnlyAfterAccountchange.getValue() && this.lastPlayerUuid.equals(str)) {
                  packet3.setLang(this.cachedClientSettingsPacket.m_09942914());
                  int view = this.cachedClientSettingsPacket.getView();
                  mc.f_58088711.f_97289845 = view;
                  packet3.setView(view);
                  packet3.setEnableColors(this.cachedClientSettingsPacket.m_25507852());
               }

               this.lastPlayerUuid = str;
               this.cachedClientSettingsPacket = packet3;
            }
         }
      }
   }

   private void spoofBrandPayload(C_19596493 packet, EventPacket event) {
      if (packet.m_02069773().equals("MC|Brand")) {
         String str = this.clients.getSelectedValue();
         switch (str) {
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

   private void setBrandPayloadData(C_19596493 packet, String str) {
      packet.setData(new C_04635774(Unpooled.buffer()).m_67283893(str));
   }

   private boolean isCustomClientMode() {
      return this.clients.getSelectedValue().equals("Custom");
   }
}
