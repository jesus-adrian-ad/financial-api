package com.yisoft.development.domain.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

  private final String title;
  private final int status;

    public CustomException(String title, String message, int status) {
        super(message);
        this.title = title;
        this.status = status;
    }
}
