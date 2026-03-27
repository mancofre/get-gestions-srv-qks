package cl.forum.mant.exception;
import java.io.Serializable;

public class AppException extends RuntimeException implements Serializable {


    public AppException(String message) {
        super(message);
    }

}