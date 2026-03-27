package cl.forum.mant.repository;


import cl.forum.mant.config.DBConnection;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

@ApplicationScoped
@lombok.RequiredArgsConstructor
public class CallProcedureRepository {

    private final DBConnection service;

    public Map<String, Object> executeProcedure(Object body, String storeProcedure) {

        return service.callStoreProcedure(body, storeProcedure);
    }

}
