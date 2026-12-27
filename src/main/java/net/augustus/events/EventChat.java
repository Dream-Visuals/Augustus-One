package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.ChatListener;

public class EventChat extends CancellableEvent<ChatListener> {
   public static final int ID = 5;
   private String message;

   public void call(ChatListener listener) {
      listener.onChat(this);
   }

   private void reset(String str) {
      this.setCancelled(false);
      this.message = str;
   }

   public String getMessage() {
      return this.message;
   }

   public static void reset(EventChat event, String str) {
      event.reset(str);
   }
}
