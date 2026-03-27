package cl.forum.mant.repository.params.gestiones;

import cl.forum.mant.config.annotations.ClassNameResultSet;
import cl.forum.mant.config.annotations.RegisterSpParam;

@ClassNameResultSet({"Payments", "Totales", "Paginacion"})
public record SpGetGestiones(
        @RegisterSpParam(name = "parameterCode")
        int parameterCode) {
}
