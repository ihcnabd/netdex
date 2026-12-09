// src/main/java/com/netdex/dao/DataAccessException.java
package com.netdex.dao;

/**
 * "The database failed." DAOs wrap JDBC's checked {@code SQLException} in this unchecked exception,
 * so services and controllers don't have to know JDBC exists. Uncaught, it ends as a 500 error page,
 * and Tomcat logs the full details.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
