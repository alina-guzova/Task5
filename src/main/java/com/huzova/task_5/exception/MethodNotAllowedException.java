package com.huzova.task_5.exception;

import com.huzova.task_5.HttpStatus;

public class MethodNotAllowedException extends BasicException{

  public MethodNotAllowedException(String message) {
    super(HttpStatus.METHOD_NOT_ALLOWED, message);
  }

}
