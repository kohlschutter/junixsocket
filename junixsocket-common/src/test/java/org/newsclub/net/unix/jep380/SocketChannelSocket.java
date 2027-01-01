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

import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketImpl;
import java.nio.channels.AsynchronousCloseException;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.util.Objects;

import org.newsclub.net.unix.SocketClosedException;

import com.kohlschutter.annotations.compiletime.SuppressFBWarnings;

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

  @SuppressFBWarnings({"EI_EXPOSE_REP2", "UNENCRYPTED_SOCKET"})
  public SocketChannelSocket(SocketChannel channel) throws SocketException {
    super((SocketImpl) null);
    this.channel = Objects.requireNonNull(channel);
    if (!channel.isBlocking()) {
      throw new IllegalStateException("Channel is not in blocking state");
    }
    this.in = new SocketChannelInputStream(channel);
    this.out = new SocketChannelOutputStream(channel);
  }

  @SuppressFBWarnings("EI_EXPOSE_REP")
  @Override
  public InputStream getInputStream() {
    return in;
  }

  @SuppressFBWarnings("EI_EXPOSE_REP")
  @Override
  public OutputStream getOutputStream() {
    return out;
  }

  @SuppressFBWarnings("EI_EXPOSE_REP")
  @Override
  public SocketChannel getChannel() {
    return channel;
  }

  @Override
  public void connect(SocketAddress endpoint) throws IOException {
    try {
      channel.connect(endpoint);
    } catch (AsynchronousCloseException e) {
      throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
    }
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
      throw new RuntimeException(e); // NOPMD.AvoidThrowingRawExceptionTypes
    }
  }

  @Override
  public SocketAddress getRemoteSocketAddress() {
    try {
      return channel.getRemoteAddress();
    } catch (IOException e) {
      throw new RuntimeException(e); // NOPMD.AvoidThrowingRawExceptionTypes
    }
  }

  private static final class SocketChannelInputStream extends FilterInputStream {
    private SocketChannelInputStream(SocketChannel channel) {
      super(Channels.newInputStream(channel));
    }

    @Override
    public int read() throws IOException {
      try {
        return super.read();
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public int read(byte[] b) throws IOException {
      try {
        return super.read(b);
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
      try {
        return super.read(b, off, len);
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public long skip(long n) throws IOException {
      try {
        return super.skip(n);
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public int available() throws IOException {
      try {
        return super.available();
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }
  }

  private static final class SocketChannelOutputStream extends FilterOutputStream {
    private SocketChannelOutputStream(SocketChannel channel) {
      super(Channels.newOutputStream(channel));
    }

    @Override
    public void write(int b) throws IOException {
      try {
        super.write(b);
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public void write(byte[] b) throws IOException {
      try {
        super.write(b);
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
      try {
        super.write(b, off, len);
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }

    @Override
    public void flush() throws IOException {
      try {
        super.flush();
      } catch (AsynchronousCloseException e) {
        throw (SocketClosedException) new SocketClosedException(e.getMessage()).initCause(e);
      }
    }
  }
}