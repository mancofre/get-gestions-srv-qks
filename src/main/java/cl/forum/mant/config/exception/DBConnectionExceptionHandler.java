package cl.forum.mant.config.exception;

import cl.forum.mant.model.GetResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;


public class DBConnectionExceptionHandler implements ExceptionMapper<DBConnectionException> {


    @Override
    public Response toResponse(DBConnectionException e) {


        return Response.status(
                        Response.Status.BAD_REQUEST)
                .entity(GetResponse.builder().success(false)
                        .body(e.getMessage())
                        .build())
                .build();
    }
}