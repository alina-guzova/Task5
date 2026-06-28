package com.huzova.task_5.exception;

import com.huzova.task_5.HttpStatus;

public class NotFoundException extends BasicException{

  public NotFoundException(String message) {
    super(HttpStatus.NOT_FOUND, message);
  }

}
