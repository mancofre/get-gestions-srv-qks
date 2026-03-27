package cl.forum.mant.config.exception;

import java.io.Serializable;

public class DBConnectionException extends RuntimeException implements Serializable {


    public DBConnectionException() {

    }

    public DBConnectionException(String message) {
        super(message);
    }

    public DBConnectionException(Throwable cause) {
        super(cause);
    }

    public DBConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
