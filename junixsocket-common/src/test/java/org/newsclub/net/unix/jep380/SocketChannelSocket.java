package org.newsclub.net.unix.jep380;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketImpl;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.util.Objects;

/**
 * Wraps a blocking {@link SocketChannel} as a {@link Socket}. Mostly for testing purposes.
 * 
 * @author Christian Kohlschütter
 * @see JEP380AddressSpecifics
 */
public final class SocketChannelSocket extends Socket {
  private final SocketChannel channel;

  private final InputStream in;
  private final OutputStream out;

  public SocketChannelSocket(SocketChannel channel) throws SocketException {
    super((SocketImpl) null);
    this.channel = Objects.requireNonNull(channel);
    if (!channel.isBlocking()) {
      throw new IllegalStateException("Channel is not in blocking state");
    }
    this.in = Channels.newInputStream(channel);
    this.out = Channels.newOutputStream(channel);
  }

  @Override
  public InputStream getInputStream() {
    return in;
  }

  @Override
  public OutputStream getOutputStream() {
    return out;
  }

  @Override
  public SocketChannel getChannel() {
    return channel;
  }

  @Override
  public void connect(SocketAddress endpoint) throws IOException {
    channel.connect(endpoint);
  }

  @Override
  public void bind(SocketAddress bindpoint) throws IOException {
    channel.bind(bindpoint);
  }

  @Override
  public boolean isConnected() {
    return channel.isConnected();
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
  public void shutdownInput() throws IOException {
    channel.shutdownInput();
  }

  @Override
  public void shutdownOutput() throws IOException {
    channel.shutdownOutput();
  }

  @Override
  public SocketAddress getLocalSocketAddress() {
    try {
      return channel.getLocalAddress();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public SocketAddress getRemoteSocketAddress() {
    try {
      return channel.getRemoteAddress();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}