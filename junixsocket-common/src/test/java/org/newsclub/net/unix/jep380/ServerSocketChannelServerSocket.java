/*
 * junixsocket
 *
 * Copyright 2009-2026 Christian Kohlschütter
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.newsclub.net.unix.jep380;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.channels.AsynchronousCloseException;
import java.nio.channels.ServerSocketChannel;
import java.util.Objects;

import org.newsclub.net.unix.SocketClosedException;

import com.kohlschutter.annotations.compiletime.SuppressFBWarnings;

/**
 * Wraps a blocking {@link ServerSocketChannel} as a {@link ServerSocket}. Mostly for testing
 * purposes.
 *
 * @author Christian Kohlschütter
 * @see JEP380AddressSpecifics
 */
public final class ServerSocketChannelServerSocket extends ServerSocket {
  private final ServerSocketChannel channel;

  @SuppressFBWarnings({"EI_EXPOSE_REP2", "UNENCRYPTED_SERVER_SOCKET"})
  public ServerSocketChannelServerSocket(ServerSocketChannel channel) throws IOException {
    super();
    this.channel = Objects.requireNonNull(channel);
    if (!channel.isBlocking()) {
      throw new IllegalStateException("Channel is not in blocking state");
    }
  }

  @Override
  public Socket accept() throws IOException {
    try {
      return new SocketChannelSocket(channel.accept());
    } catch (AsynchronousCloseException e) {
      throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
    }
  }

  @Override
  public void bind(SocketAddress endpoint) throws IOException {
    channel.bind(endpoint);
  }

  @Override
  public void bind(SocketAddress endpoint, int backlog) throws IOException {
    channel.bind(endpoint, backlog);
  }

  @SuppressFBWarnings("EI_EXPOSE_REP")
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
      throw new RuntimeException(e); // NOPMD.AvoidThrowingRawExceptionTypes
    }
  }
}