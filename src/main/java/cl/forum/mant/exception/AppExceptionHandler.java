package cl.forum.mant.exception;

import cl.forum.mant.model.GetResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class AppExceptionHandler implements ExceptionMapper<AppException> {


    @Override
    public Response toResponse(AppException e) {


        return Response.status(
                        Response.Status.BAD_REQUEST)
                .entity(GetResponse.builder().success(false)
                        .body(e.getMessage())
                        .build())
                .build();
    }
}