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

package org.newsclub.net.unix;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

public abstract class ReadAfterWriteExceptionTest<A extends SocketAddress> extends
    SocketTestBase<A> {
  private static final byte[] DATA = "Hello".getBytes(StandardCharsets.UTF_8);
  private final Semaphore serverReadySema = new Semaphore(0);
  private final Semaphore connectionClosedSema = new Semaphore(0);

  protected ReadAfterWriteExceptionTest(AddressSpecifics<A> asp) {
    super(asp);
  }

  @Test
  public void testReadAfterWriteException() {
    assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {

      CompletableFuture<Throwable> exceptionFuture = new CompletableFuture<>();
      try (ServerThread serverThread = new TestServerThread(exceptionFuture)) {
        try {
          try (Socket sock = connectTo(serverThread.getServerAddress()); //
              OutputStream out = sock.getOutputStream()) {
            out.write(DATA);
          }
          assertTrue(serverThread.isAlive());
        } finally {
          connectionClosedSema.release();
        }

        Throwable exc = exceptionFuture.get(2, TimeUnit.SECONDS);
        if (exc != null) {
          throw exc;
        }
      }
    });
  }

  private final class TestServerThread extends ServerThread {
    private final CompletableFuture<Throwable> exceptionFuture;

    public TestServerThread(CompletableFuture<Throwable> exceptionFuture) throws IOException,
        InterruptedException {
      super();
      this.exceptionFuture = exceptionFuture;
    }

    @Override
    protected void onServerReady() {
      serverReadySema.release();
    }

    @Override
    protected void handleConnection(final Socket sock) {
      try {
        try (OutputStream out = sock.getOutputStream(); //
            InputStream in = sock.getInputStream()) {
          assertTrue(connectionClosedSema.tryAcquire(1, TimeUnit.SECONDS));

          try {
            out.write(DATA);
          } catch (BrokenPipeSocketException e) {
            // expected
          } catch (IOException e) {
            String message = e.getMessage();
            if (message != null && message.toLowerCase(Locale.ENGLISH).contains("pipe")) {
              // expected (for JEP380: IOException with "Broken pipe")
            } else {
              e.printStackTrace();
            }
          }

          byte[] buf = new byte[4096];
          int numReceived = 0;
          do {
            int ret = in.read();
            if (ret == -1) {
              break;
            }
            assertTrue(ret >= 0);
            buf[numReceived++] = (byte) ret;
          } while (numReceived != DATA.length);

          assertEquals(numReceived, DATA.length);
          byte[] received = new byte[numReceived];
          System.arraycopy(buf, 0, received, 0, numReceived);
          assertArrayEquals(DATA, received);
        }
      } catch (Throwable e) {
        exceptionFuture.complete(e);
      } finally {
        exceptionFuture.complete(null);
      }
    }

    @Override
    protected void handleAcceptFailure(Socket sock) throws IOException {
      exceptionFuture.complete(new AssertionFailedError("accept failed"));
    }
  }
}
