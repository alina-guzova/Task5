package com.huzova.task_5.exception;

import com.huzova.task_5.HttpStatus;

public class BadRequestException extends BasicException{

  public BadRequestException(String message) {
    super(HttpStatus.BAD_REQUEST, message);
  }

}
