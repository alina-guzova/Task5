package com.huzova.task_5;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HttpServerIT {

  private ExecutorService serverExecutor;
  private HttpClient httpClient;
  private HttpServer server;

  @BeforeEach
  void setUp() throws Exception{
    httpClient = HttpClient.newHttpClient();
    serverExecutor = Executors.newSingleThreadExecutor();

    server = new HttpServer(8085);
    serverExecutor.submit(() -> server.start());

    Thread.sleep(500);
  }

  @AfterEach
  void tearDown(){
    server.stop();
    serverExecutor.shutdownNow();
  }

  @Test
  void shouldHandleSuccessfulGetRequests() throws Exception {
    HttpRequest requestRoot = HttpRequest.newBuilder().uri(URI.create("http://localhost:8085/")).GET().build();
    HttpResponse<String> responseRoot = httpClient.send(requestRoot, HttpResponse.BodyHandlers.ofString());
    assertThat(responseRoot.statusCode()).isEqualTo(200);

    HttpRequest requestFile = HttpRequest.newBuilder()
      .uri(URI.create("http://localhost:8085/httpServerTest.html"))
      .GET()
      .build();

    HttpResponse responseFile = httpClient.send(requestFile, HttpResponse.BodyHandlers.ofString());
    assertThat(responseFile.statusCode()).isEqualTo(200);
    assertThat(responseFile.body()).isEqualTo("<h1>Server is working</h1>");
  }

  @Test
  void shouldHandleInvalidRequests() throws Exception {
    HttpRequest postRequest = HttpRequest.newBuilder()
      .uri(URI.create("http://localhost:8085/"))
      .POST(HttpRequest.BodyPublishers.noBody())
      .build();

    HttpResponse<String> response405 = httpClient.send(postRequest, HttpResponse.BodyHandlers.ofString());
    assertThat(response405.statusCode()).isEqualTo(405);

    HttpRequest request404 = HttpRequest.newBuilder().uri(URI.create("http://localhost:8085/ghost.html")).GET().build();
    HttpResponse<String> response404 = httpClient.send(request404, HttpResponse.BodyHandlers.ofString());
    assertThat(response404.statusCode()).isEqualTo(404);
  }

  @Test
  void shouldHandle50ConcurrentRequests() {
    List<CompletableFuture<HttpResponse<String>>> futures = new ArrayList<>();

    for (int i = 0; i < 50; i++) {
      HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8085/")).GET().build();

      futures.add(httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()));
    }

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

    for (CompletableFuture<HttpResponse<String>> future : futures) {
      assertThat(future.join().statusCode()).isEqualTo(200);
    }
  }

  @Test
  void shouldHandleLargeFile() throws Exception {
    HttpRequest request = HttpRequest.newBuilder()
      .uri(URI.create("http://localhost:8085/payloadTest.txt"))
      .GET()
      .build();
    HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body().length).isGreaterThan(8192);
  }

}
