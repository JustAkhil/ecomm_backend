package com.ecommerce.sb_ecomm.Exceptions;

public class ApiException extends RuntimeException {
    public ApiException(){}
    public ApiException(String message){
        super(message);
    }
}
