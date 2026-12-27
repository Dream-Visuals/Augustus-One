package baritone.api.command.helpers;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.utils.Helper;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent.Action;

public class Paginator implements Helper {
   public final List entries;
   public int pageSize = 8;
   public int page = 1;

   public void display(Function function, String str) {
      int n = (this.page - 1) * this.pageSize;

      for (int j = n; j < n + this.pageSize; j++) {
         if (j < this.entries.size()) {
            this.logDirect(new Text[]{(Text)function.apply(this.entries.get(j))});
         } else {
            this.logDirect3("--", Formatting.DARK_GRAY);
         }
      }

      boolean flag = str != null && this.validPage(this.page - 1);
      boolean flag2 = str != null && this.validPage(this.page + 1);
      LiteralText chatComponentText = new LiteralText("<<");
      if (flag) {
         chatComponentText.getStyle()
            .setClickEvent(new ClickEvent(Action.RUN_COMMAND, String.format("%s %d", str, this.page - 1)))
            .setHoverEvent(new HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, new LiteralText("Click to view previous page")));
      } else {
         chatComponentText.getStyle().setColor(Formatting.DARK_GRAY);
      }

      LiteralText chatComponentText2 = new LiteralText(">>");
      if (flag2) {
         chatComponentText2.getStyle()
            .setClickEvent(new ClickEvent(Action.RUN_COMMAND, String.format("%s %d", str, this.page + 1)))
            .setHoverEvent(new HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, new LiteralText("Click to view next page")));
      } else {
         chatComponentText2.getStyle().setColor(Formatting.DARK_GRAY);
      }

      LiteralText chatComponentText3 = new LiteralText("");
      chatComponentText3.getStyle().setColor(Formatting.GRAY);
      chatComponentText3.append(chatComponentText);
      chatComponentText3.append(" | ");
      chatComponentText3.append(chatComponentText2);
      chatComponentText3.append(String.format(" %d/%d", this.page, this.getMaxPage()));
      this.logDirect(new Text[]{chatComponentText3});
   }

   public void display(Function function) {
      this.display(function, null);
   }

   public static void paginate(IArgConsumer argConsumer, List list, Runnable runnable, Function function) throws CommandException {
      paginate3(argConsumer, new Paginator(list), runnable, function, null);
   }

   public static void paginate5(IArgConsumer argConsumer, Object[] array, Function function, String str) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), null, function, str);
   }

   public boolean validPage(int n) {
      return n > 0 && n <= this.getMaxPage();
   }

   public Paginator skipPages(int n) {
      this.page += n;
      return this;
   }

   public static void paginate3(IArgConsumer argConsumer, List list, Function function) throws CommandException {
      paginate3(argConsumer, new Paginator(list), null, function, null);
   }

   public static void paginate2(IArgConsumer argConsumer, Paginator paginator, Function function) throws CommandException {
      paginate3(argConsumer, paginator, null, function, null);
   }

   public static void paginate(IArgConsumer argConsumer, Object[] array, Function function) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), null, function, null);
   }

   public static void paginate6(IArgConsumer argConsumer, Paginator paginator, Runnable runnable, Function function) throws CommandException {
      paginate3(argConsumer, paginator, runnable, function, null);
   }

   public static void paginate3(IArgConsumer argConsumer, Paginator paginator, Runnable runnable, Function function, String str) throws CommandException {
      int n = 1;
      argConsumer.requireMax(1);
      if (argConsumer.hasAny()) {
         n = (Integer)argConsumer.getAs(Integer.class);
         if (!paginator.validPage(n)) {
            throw new CommandInvalidTypeException(
               argConsumer.consumed(), String.format("a valid page (1-%d)", paginator.getMaxPage()), argConsumer.consumed().getValue()
            );
         }
      }

      paginator.skipPages(n - paginator.page);
      if (runnable != null) {
         runnable.run();
      }

      paginator.display(function, str);
   }

   public Paginator setPageSize(int n) {
      this.pageSize = n;
      return this;
   }

   public Paginator(List list) {
      this.entries = list;
   }

   public static void paginate(IArgConsumer argConsumer, Object[] array, Runnable runnable, Function function, String str) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), runnable, function, str);
   }

   public static void paginate4(IArgConsumer argConsumer, Object[] array, Runnable runnable, Function function) throws CommandException {
      paginate2(argConsumer, Arrays.asList(array), runnable, function, null);
   }

   public static void paginate2(IArgConsumer argConsumer, Paginator paginator, Function function, String str) throws CommandException {
      paginate3(argConsumer, paginator, null, function, str);
   }

   public static void paginate2(IArgConsumer argConsumer, List list, Runnable runnable, Function function, String str) throws CommandException {
      paginate3(argConsumer, new Paginator(list), runnable, function, str);
   }

   public Paginator(Object[] array) {
      this.entries = Arrays.asList(array);
   }

   public int getMaxPage() {
      return (this.entries.size() - 1) / this.pageSize + 1;
   }

   public static void paginate3(IArgConsumer argConsumer, List list, Function function, String str) throws CommandException {
      paginate3(argConsumer, new Paginator(list), null, function, str);
   }
}
