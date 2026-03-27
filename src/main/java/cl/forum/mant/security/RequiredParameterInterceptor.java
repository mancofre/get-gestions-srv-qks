package cl.forum.mant.security;

import cl.forum.mant.config.annotations.Required;
import cl.forum.mant.exception.AppException;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;

import java.lang.reflect.Parameter;


@Provider
public class RequiredParameterInterceptor implements ContainerRequestFilter {

    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        for (Parameter parameter : resourceInfo.getResourceMethod().getParameters()) {
            // Check is this parameter is a query parameter
            QueryParam queryAnnotation = parameter.getAnnotation(QueryParam.class);


            if ((queryAnnotation != null && parameter.isAnnotationPresent(Required.class)) && (!requestContext.getUriInfo().getQueryParameters().containsKey(queryAnnotation.value()))) {
                throw new AppException(queryAnnotation.value() + " cannot be null");

            }

        }
    }
}
