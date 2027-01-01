package org.newsclub.net.unix.jep380;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.util.Objects;

/**
 * Wraps a blocking {@link ServerSocketChannel} as a {@link ServerSocket}. Mostly for testing
 * purposes.
 * 
 * @author Christian Kohlschütter
 * @see JEP380AddressSpecifics
 */
public final class ServerSocketChannelServerSocket extends ServerSocket {
  private final ServerSocketChannel channel;

  public ServerSocketChannelServerSocket(ServerSocketChannel channel) throws IOException {
    super();
    this.channel = Objects.requireNonNull(channel);
    if (!channel.isBlocking()) {
      throw new IllegalStateException("Channel is not in blocking state");
    }
  }

  @Override
  public Socket accept() throws IOException {
    return new SocketChannelSocket(channel.accept());
  }

  @Override
  public void bind(SocketAddress endpoint) throws IOException {
    channel.bind(endpoint);
  }

  @Override
  public void bind(SocketAddress endpoint, int backlog) throws IOException {
    channel.bind(endpoint, backlog);
  }

  @Override
  public ServerSocketChannel getChannel() {
    return channel;
  }

  @Override
  public boolean isBound() {
    try {
      return channel.getLocalAddress() != null;
    } catch (IOException e) {
      e.printStackTrace();
      return false;
    }
  }

  @Override
  public boolean isClosed() {
    return !channel.isOpen();
  }

  @Override
  public void close() throws IOException {
    channel.close();
  }

  @Override
  public SocketAddress getLocalSocketAddress() {
    try {
      return channel.getLocalAddress();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}