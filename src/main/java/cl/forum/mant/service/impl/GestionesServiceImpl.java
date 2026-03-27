package cl.forum.mant.service.impl;

import cl.forum.mant.model.GetResponse;
import cl.forum.mant.repository.CallProcedureRepository;
import cl.forum.mant.repository.params.gestiones.SpGetGestiones;
import cl.forum.mant.service.GestionesService;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

@ApplicationScoped
@lombok.RequiredArgsConstructor
public class GestionesServiceImpl implements GestionesService {
    private final CallProcedureRepository repository;

    @ConfigProperty(name = "spGetGestiones")
    protected String spGestiones;

    @Override
    public GetResponse<Object> getGestiones(SpGetGestiones params) {
        Map<String, Object> object = repository.executeProcedure(params, spGestiones);
        return GetResponse.builder().success(true).body(object).build();
    }
}
