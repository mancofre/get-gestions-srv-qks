package cl.forum.mant.security;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.java.Log;

import java.io.IOException;

@Provider
@Log(topic = "RequestInterceptor")
public class RequestInterceptor implements ContainerRequestFilter {


    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {

        String endpoint = containerRequestContext.getUriInfo().getPath();
        log.info("------ start process ------");
        log.info("endpoint: " + endpoint);


    }
}
