package com.huzova.task_5;

public class Main {
  public static void main(String[] args) {

    HttpServer server = new HttpServer(8085);
    server.start();
  }
}