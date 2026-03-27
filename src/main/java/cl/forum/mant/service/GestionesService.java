package cl.forum.mant.service;

import cl.forum.mant.model.GetResponse;
import cl.forum.mant.repository.params.gestiones.SpGetGestiones;

public interface GestionesService {
    GetResponse<Object> getGestiones(SpGetGestiones params);
}
