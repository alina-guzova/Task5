package com.huzova.task_5.exception;

import com.huzova.task_5.HttpStatus;

public class BasicException extends RuntimeException{

  private final HttpStatus status;

  public BasicException(HttpStatus status, String message) {
    super(message);
    this.status = status;
  }

  public HttpStatus getStatus() {
    return status;
  }
}
