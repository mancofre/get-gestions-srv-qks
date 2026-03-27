package cl.forum.mant.security;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.java.Log;

import java.io.IOException;

@Provider
@Log(topic = "ResponseInterceptor")
public class ResponseInterceptor implements ContainerResponseFilter {


    @Override
    public void filter(ContainerRequestContext containerRequestContext, ContainerResponseContext containerResponseContext) throws IOException {

        String endpoint = containerRequestContext.getUriInfo().getPath();
        log.info("endpoint: " + endpoint);
        log.info("------ end process ------");
    }
}
