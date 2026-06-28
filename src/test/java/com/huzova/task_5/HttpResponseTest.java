package com.huzova.task_5;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HttpResponseTest {

  @Test
  void shouldBuildCorrectResponseWithoutBody() {
    //given
    HttpResponse response = new HttpResponse(HttpStatus.OK);
    response.addHeader("Server", "CustomServer");

    //when
    String actual = new String(response.getBytes(), StandardCharsets.UTF_8);

    //then
    assertThat(actual)
      .startsWith("HTTP/1.1 200 OK\r\n")
      .contains("Server: CustomServer\r\n")
      .endsWith("\r\n\r\n");
  }

  @Test
  void shouldAutomaticallyAddHeadersWhenBodyIsSet() {
    //given
    HttpResponse response = new HttpResponse(HttpStatus.OK);
    response.setBody("For test", "text/plain");

    //when
    String actual = new String(response.getBytes(), StandardCharsets.UTF_8);

    //then
    assertThat(actual)
      .contains("Content-Type: text/plain\r\n")
      .contains("Content-Length: 8\r\n")
      .endsWith("\r\n\r\nFor test");
  }

}
