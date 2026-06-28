package com.huzova.task_5;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpResponse {

  private final HttpStatus status;
  private final Map<String, String> headers = new HashMap<>();
  private byte[] body = new byte[0];

  public HttpResponse(HttpStatus status) {
    this.status = status;
  }

  public void addHeader(String key, String value) {
    headers.put(key, value);
  }

  public void setBody(byte[] body, String contentType) {
    this.body = body;

    addHeader("Content-Type", contentType);
    addHeader("Content-Length", String.valueOf(body.length));
  }

  public void setBody(String text, String contentType){
    setBody(text.getBytes(StandardCharsets.UTF_8), contentType );
  }

  public byte[] getBytes(){

    StringBuilder sb = new StringBuilder();

    sb.append("HTTP/1.1 ").append(status.getCode()).append(" ").append(status.getReasonPhrase()).append("\r\n");

    for (Map.Entry<String, String> header : headers.entrySet()) {
      sb.append(header.getKey()).append(": ").append(header.getValue()).append("\r\n");
    }

    sb.append("\r\n");

    byte[] headerBytes = sb.toString().getBytes(StandardCharsets.UTF_8);

    byte[] result = new byte[headerBytes.length + body.length];

    System.arraycopy(headerBytes, 0, result, 0, headerBytes.length);
    System.arraycopy(body, 0, result, headerBytes.length, body.length);

    return result;
  }

}
