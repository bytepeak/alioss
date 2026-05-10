package com.github.bytepeak.exception;

import java.io.IOException;
import java.net.MalformedURLException;

public class AliOSSException extends RuntimeException{
    public AliOSSException(String message){super(message);}
    public AliOSSException(String message, Throwable cause){super(message,cause);}

    public AliOSSException(MalformedURLException malformedURLException) {
        super(malformedURLException);
    }

    public AliOSSException(IOException ioException) {
        super(ioException);
    }
}
