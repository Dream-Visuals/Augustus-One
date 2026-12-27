package fr.augustusfabric.compat;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Queue;

public final class SocksProxyHandler extends ChannelDuplexHandler {
   private final int version;
   private final InetSocketAddress proxy;
   private final String user;
   private final String pass;
   private InetSocketAddress target;
   private ChannelPromise connectPromise;
   private final Queue<Object[]> pending = new ArrayDeque<>();
   private ByteBuf in = Unpooled.buffer();
   private int stage;
   private boolean done;

   public SocksProxyHandler(int version, SocketAddress proxy, String user, String pass) {
      this.version = version;
      this.proxy = (InetSocketAddress)proxy;
      this.user = user;
      this.pass = pass;
   }

   public void connect(ChannelHandlerContext ctx, SocketAddress remote, SocketAddress local, ChannelPromise promise) {
      this.target = (InetSocketAddress)remote;
      this.connectPromise = promise;
      ctx.connect(this.proxy, local, ctx.newPromise().addListener(f -> {
         if (!f.isSuccess()) {
            this.fail(ctx, f.cause());
         }
      }));
   }

   public void channelActive(ChannelHandlerContext ctx) {
      if (this.version == 5) {
         boolean auth = this.user != null && !this.user.isEmpty();
         ctx.writeAndFlush(Unpooled.wrappedBuffer(auth ? new byte[]{5, 2, 0, 2} : new byte[]{5, 1, 0}));
         this.stage = 1;
      } else {
         ByteBuf b = Unpooled.buffer();
         b.writeByte(4).writeByte(1).writeShort(this.target.getPort());
         if (this.target.isUnresolved()) {
            b.writeInt(1);
         } else {
            b.writeBytes(this.target.getAddress().getAddress());
         }

         if (this.user != null) {
            b.writeBytes(this.user.getBytes(StandardCharsets.US_ASCII));
         }

         b.writeByte(0);
         if (this.target.isUnresolved()) {
            b.writeBytes(this.target.getHostString().getBytes(StandardCharsets.US_ASCII));
            b.writeByte(0);
         }

         ctx.writeAndFlush(b);
         this.stage = 10;
      }
   }

   public void channelRead(ChannelHandlerContext ctx, Object msg) {
      if (this.done) {
         ctx.fireChannelRead(msg);
      } else {
         ByteBuf m = (ByteBuf)msg;
         this.in.writeBytes(m);
         m.release();

         try {
            this.handshake(ctx);
         } catch (Exception e) {
            this.fail(ctx, e);
         }
      }
   }

   private void handshake(ChannelHandlerContext ctx) throws Exception {
      if (this.stage == 1) {
         if (this.in.readableBytes() < 2) {
            return;
         }

         this.in.readByte();
         int method = this.in.readUnsignedByte();
         if (method == 2) {
            byte[] u = this.user.getBytes(StandardCharsets.UTF_8);
            byte[] p = (this.pass == null ? "" : this.pass).getBytes(StandardCharsets.UTF_8);
            ByteBuf b = Unpooled.buffer();
            b.writeByte(1).writeByte(u.length).writeBytes(u).writeByte(p.length).writeBytes(p);
            ctx.writeAndFlush(b);
            this.stage = 2;
         } else {
            if (method != 0) {
               throw new IllegalStateException("méthode SOCKS 5 refusée : " + method);
            }

            this.sendConnect5(ctx);
         }
      }

      if (this.stage == 2) {
         if (this.in.readableBytes() < 2) {
            return;
         }

         this.in.readByte();
         if (this.in.readUnsignedByte() != 0) {
            throw new IllegalStateException("identifiants SOCKS 5 refusés");
         }

         this.sendConnect5(ctx);
      }

      if (this.stage == 3) {
         if (this.in.readableBytes() < 5) {
            return;
         }

         int type = this.in.getUnsignedByte(this.in.readerIndex() + 3);
         int len = type == 1 ? 10 : (type == 4 ? 22 : 7 + this.in.getUnsignedByte(this.in.readerIndex() + 4));
         if (this.in.readableBytes() < len) {
            return;
         }

         int rep = this.in.getUnsignedByte(this.in.readerIndex() + 1);
         this.in.skipBytes(len);
         if (rep != 0) {
            throw new IllegalStateException("le proxy SOCKS 5 a refusé la connexion (code " + rep + ")");
         }

         this.established(ctx);
      }

      if (this.stage == 10) {
         if (this.in.readableBytes() < 8) {
            return;
         }

         this.in.readByte();
         int rep = this.in.readUnsignedByte();
         this.in.skipBytes(6);
         if (rep != 90) {
            throw new IllegalStateException("le proxy SOCKS 4 a refusé la connexion (code " + rep + ")");
         }

         this.established(ctx);
      }
   }

   private void sendConnect5(ChannelHandlerContext ctx) {
      ByteBuf b = Unpooled.buffer();
      b.writeByte(5).writeByte(1).writeByte(0);
      if (this.target.isUnresolved()) {
         byte[] h = this.target.getHostString().getBytes(StandardCharsets.US_ASCII);
         b.writeByte(3).writeByte(h.length).writeBytes(h);
      } else {
         byte[] a = this.target.getAddress().getAddress();
         b.writeByte(a.length == 4 ? 1 : 4).writeBytes(a);
      }

      b.writeShort(this.target.getPort());
      ctx.writeAndFlush(b);
      this.stage = 3;
   }

   private void established(ChannelHandlerContext ctx) {
      this.done = true;
      ByteBuf rest = this.in.readableBytes() > 0 ? this.in.readBytes(this.in.readableBytes()) : null;
      this.in.release();
      this.connectPromise.setSuccess();
      ctx.fireChannelActive();

      while (!this.pending.isEmpty()) {
         Object[] w = this.pending.poll();
         ctx.write(w[0], (ChannelPromise)w[1]);
      }

      ctx.flush();
      if (rest != null) {
         ctx.fireChannelRead(rest);
      }

      ctx.pipeline().remove(this);
   }

   public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
      if (!this.done && this.stage != 0) {
         this.pending.add(new Object[]{msg, promise});
      } else {
         ctx.write(msg, promise);
      }
   }

   public void flush(ChannelHandlerContext ctx) {
      if (this.done) {
         ctx.flush();
      }
   }

   private void fail(ChannelHandlerContext ctx, Throwable cause) {
      if (this.connectPromise != null && !this.connectPromise.isDone()) {
         this.connectPromise.setFailure(cause);
      }

      ctx.close();
   }

   public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
      if (!this.done) {
         this.fail(ctx, cause);
      } else {
         ctx.fireExceptionCaught(cause);
      }
   }
}
