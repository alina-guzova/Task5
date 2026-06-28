package com.huzova.task_5;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class HttpHandlerTest {

  private Socket createMockSocket(String rawRequest, ByteArrayOutputStream outputStream) throws Exception{
    ByteArrayInputStream inputStream = new ByteArrayInputStream(rawRequest.getBytes());

    Socket mockSocket = mock(Socket.class);
    when(mockSocket.getInputStream()).thenReturn(inputStream);
    when(mockSocket.getOutputStream()).thenReturn(outputStream);

    return mockSocket;
  }

  private static Stream<Arguments> provideHttpRequests() {
    return Stream.of(
      Arguments.of(
        "GET / HTTP/1.1\r\nHost: localhost\r\n\r\n", List.of("HTTP/1.1 200 OK", "Hello from Custom Server")),
      Arguments.of(
        "POST /index.html HTTP/1.1\r\nHost: localhost\r\n\r\n", List.of("405", "Allowed methods: GET")),
      Arguments.of(
        "GET /\r\nHost: localhost\r\n\r\n", List.of("400", "Invalid request format"))
    );
  }

  @ParameterizedTest()
  @MethodSource("provideHttpRequests")
  void shouldCorrectlyProcessVariousHttpRequests(String rawRequest, List<String> expectedSubstrings) throws Exception {
    //given
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    Socket mockSocket = createMockSocket(rawRequest, outputStream);
    HttpHandler handler = new HttpHandler(mockSocket);

    //when
    handler.run();
    String actual = outputStream.toString();

    //then
    for (String expected : expectedSubstrings) {
      assertThat(actual).contains(expected);
    }
  }

}
