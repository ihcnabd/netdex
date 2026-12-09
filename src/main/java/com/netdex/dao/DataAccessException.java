// src/main/java/com/netdex/dao/DataAccessException.java
package com.netdex.dao;

public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
