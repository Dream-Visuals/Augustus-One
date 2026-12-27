package net.augustus.modules.misc;

import fr.augustusfabric.added.ConnectScreenStatics;
import java.awt.Color;
import net.augustus.events.listeners.DisconnectListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.settings.TextInputSetting;
import net.augustus.ui.menu.AbstractMainMenuScreen;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_91543234;

public class AutoReconnect extends Module implements TickListener, DisconnectListener {
   private final StringValue mode = (StringValue)new StringValue(this, "Mode", "LastServer", new String[]{"LastServer", "CustomServer"}).markVisualOnly();
   private final TextInputSetting serverIP = (TextInputSetting)((TextInputSetting)new TextInputSetting(this, "ServerIP", "localhost:25565")
         .withVisibility(() -> this.isCustomServerMode()))
      .markVisualOnly();
   private final BooleanValue reconnectOnManualDisconnect = (BooleanValue)new BooleanValue(this, "ReconnectOnManualDisconnect", false).markVisualOnly();
   private final BooleanValue reconnectMessage = (BooleanValue)new BooleanValue(this, "ReconnectMessage", true).markVisualOnly();
   private final BooleanValue abortReconnectProcessAtJoin = (BooleanValue)new BooleanValue(this, "AbortReconnectProcessAtJoin", true).markVisualOnly();
   private final RandomizedRangeSettings reconnectDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "ReconnectDelay", 5.0, 6.0, 0.0, 30.0, 1)
      .withoutNotInARow()
      .markAllVisualOnly();
   private final TimeHelper timeHelper = new TimeHelper();
   private boolean reconnectPending = false;
   private String lastServerIp = "";
   private int lastServerPort = 25565;
   private boolean reconnectedFlag = false;

   public AutoReconnect() {
      super("AutoReconnect", "AutoReconnect", Color.CYAN, Categorys.MISC);
   }

   @Override
   public void onEnable() {
      this.reconnectPending = false;
      this.reconnectedFlag = false;
   }

   @Override
   public void onDisable() {
      this.reconnectPending = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(62);
   }

   @Override
   public void onDisconnect() {
      if (this.reconnectOnManualDisconnect.getValue() && !mc.m_10057689()) {
         this.captureLastServerAddress();
         this.reconnectPending = true;
         this.timeHelper.reset();
      }
   }

   @Override
   public void onPreTick() {
      if (mc.f_70816363 instanceof C_19869088 && !mc.m_10057689() && !this.reconnectPending) {
         this.captureLastServerAddress();
         this.reconnectPending = true;
         this.timeHelper.reset();
      }

      if (mc.f_26407825 != null && mc.f_28396371 != null && this.reconnectedFlag && this.reconnectMessage.getValue()) {
         this.sendChatMessage("Automatic reconnect successfully :)");
         this.reconnectedFlag = false;
      }

      if ((mc.f_70816363 instanceof C_43496149 || mc.m_10057689() || mc.f_70816363 == null)
         && this.reconnectPending
         && this.abortReconnectProcessAtJoin.getValue()) {
         this.reconnectPending = false;
      }

      if (this.reconnectPending) {
         long l = (long)(this.reconnectDelay.getLastValue() * 1000.0);
         if (this.timeHelper.reached(l)) {
            this.connectToServer();
            this.reconnectPending = false;
         }
      }
   }

   private void connectToServer() {
      String str;
      int n;
      if (this.mode.getSelectedValue().equals("CustomServer")) {
         String value = this.serverIP.getValue();
         if (value.contains(":")) {
            String[] parts = value.split(":");
            str = parts[0];

            try {
               n = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
               n = 25565;
            }
         } else {
            str = value;
            n = 25565;
         }
      } else {
         str = this.lastServerIp;
         n = this.lastServerPort;
      }

      if (str != null && !str.isEmpty()) {
         String str2 = str + ":" + n;
         C_91543234 serverData = new C_91543234(str2, str2, false);
         mc.m_52715402(new C_43496149(new C_84978437(AbstractMainMenuScreen.createMainMenuScreen()), mc, serverData));
         this.reconnectDelay.nextValue();
         this.reconnectedFlag = true;
      }
   }

   private void captureLastServerAddress() {
      this.lastServerIp = ConnectScreenStatics.lastServerIp;
      this.lastServerPort = ConnectScreenStatics.lastServerPort;
   }

   private boolean isCustomServerMode() {
      return this.mode.getSelectedValue().equals("CustomServer");
   }
}
