package baritone.api.command.registry;

import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Registry<T> {
   private final Deque<T> entries = new LinkedList();
   private final Set<T> registered = new HashSet();
   public final Collection<T> registry = Collections.unmodifiableCollection(this.entries);

   public boolean registered(T obj) {
      return this.registered.contains(obj);
   }

   public void unregister(T obj) {
      if (this.registered(obj)) {
         this.entries.remove(obj);
         this.registered.remove(obj);
      }
   }

   public Iterator<T> iterator() {
      return this.entries.iterator();
   }

   public Stream<T> stream() {
      return this.entries.stream();
   }

   public Stream<T> descendingStream() {
      return StreamSupport.stream(Spliterators.spliterator(this.descendingIterator(), (long)this.entries.size(), 16448), false);
   }

   public boolean register(T obj) {
      if (!this.registered(obj)) {
         this.entries.addFirst(obj);
         this.registered.add(obj);
         return true;
      } else {
         return false;
      }
   }

   public Iterator<T> descendingIterator() {
      return this.entries.descendingIterator();
   }
}
