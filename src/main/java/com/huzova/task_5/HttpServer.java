package com.huzova.task_5;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpServer {

  private final int port;
  private final ExecutorService threadPool;
  private ServerSocket serverSocket;
  private volatile boolean isRunning = true;

  public HttpServer(int port) {
    this.port = port;
    this.threadPool = Executors.newFixedThreadPool(10);
  }

  public void start() {
    try {
      serverSocket = new ServerSocket(port);

      while (isRunning) {
        Socket clientSocket = serverSocket.accept();
        threadPool.submit(new HttpHandler(clientSocket));
      }
    } catch (IOException e) {
      if (isRunning) {
        throw new RuntimeException(e);
      }
    } finally {
      stop();
    }
  }

  public void stop() {
    isRunning = false;
    if (serverSocket != null && !serverSocket.isClosed()) {
      try {
        serverSocket.close();
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
    threadPool.shutdownNow();
  }

}
