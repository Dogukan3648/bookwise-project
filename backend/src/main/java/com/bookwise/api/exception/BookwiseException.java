package com.bookwise.api.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BookwiseException extends RuntimeException {
    private HttpStatus httpStatus;

    public BookwiseException(String message,HttpStatus httpStatus){
        super(message);
        this.httpStatus = httpStatus;
    }
}
