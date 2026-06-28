package com.huzova.task_5;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.Socket;
import com.huzova.task_5.exception.BadRequestException;
import com.huzova.task_5.exception.BasicException;
import com.huzova.task_5.exception.MethodNotAllowedException;
import com.huzova.task_5.exception.NotFoundException;

public class HttpHandler implements Runnable {

  private final Socket socket;

  public HttpHandler(Socket socket) {
    this.socket = socket;
  }

  @Override
  public void run() {

    try (Socket s = this.socket) {

      BufferedReader reader = null;
      BufferedOutputStream output = null;

      try {
        reader = new BufferedReader(new InputStreamReader(s.getInputStream()));
        output = new BufferedOutputStream(s.getOutputStream());

        String firstLine = reader.readLine();
        if (firstLine == null || firstLine.isEmpty()) {
          return;
        }

        String[] parts = firstLine.split(" ");

        if (parts.length < 3) {
          throw new BadRequestException("Invalid request format");
        }

        String method = parts[0];
        String path = parts[1];

        if (!method.equals("GET")) {
          throw new MethodNotAllowedException("Allowed methods: GET");
        }

        HttpResponse response;

        if (path.equals("/")) {

          response = new HttpResponse(HttpStatus.OK);
          response.addHeader("Connection", "close");
          response.setBody("Hello from Custom Server", "text/plain");

        } else {

          byte[] fileBytes = readFileFromResources(path.substring(1));

          response = new HttpResponse(HttpStatus.OK);
          response.addHeader("Connection", "close");
          response.setBody(fileBytes, guessContentType(path));
        }

        output.write(response.getBytes());
        output.flush();

      } catch (BasicException e) {
        sendError(output, e.getStatus(), e.getMessage());
      } catch (Exception e) {
        sendError(output, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
      }
    } catch (IOException e) {

    }
  }

  private byte[] readFileFromResources(String path) {

    try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)) {

      if (inputStream == null) {
        throw new NotFoundException("File not found: " + path);
      }

      return inputStream.readAllBytes();

    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public String guessContentType(String path) {
    String lowerPath = path.toLowerCase();

    if (lowerPath.endsWith(".html") || lowerPath.endsWith(".htm")) {
      return "text/html";
    } else if (lowerPath.endsWith(".css")) {
      return "text/css";
    } else if (lowerPath.endsWith(".js")) {
      return "application/javascript";
    } else if (lowerPath.endsWith(".png")) {
      return "image/png";
    } else if (lowerPath.endsWith(".jpg") || lowerPath.endsWith(".jpeg")) {
      return "image/jpeg";
    } else if (lowerPath.endsWith(".json")) {
      return "application/json";
    }

    return "application/octet-stream";
  }

  private void sendError(BufferedOutputStream output, HttpStatus status, String message) {
    if (output == null) {
      return;
    }
    try {
      HttpResponse response = new HttpResponse(status);
      response.addHeader("Connection", "close");
      response.setBody(message, "text/plain");
      output.write(response.getBytes());
      output.flush();
    } catch (IOException e) {
    }
  }

}
