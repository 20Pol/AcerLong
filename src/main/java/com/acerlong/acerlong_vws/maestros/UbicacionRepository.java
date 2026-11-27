package com.acerlong.acerlong_vws.maestros;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Long> {
    Optional<Ubicacion> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Ubicacion> findByZonaOrderByCodigoAsc(Zona zona);

    List<Ubicacion> findAllByOrderByCodigoAsc();

    List<Ubicacion> findByEstadoNotIn(Collection<EstadoUbicacion> estados);

    default List<Ubicacion> findDisponibles() {
        return findByEstadoNotIn(List.of(EstadoUbicacion.BLOQUEADA, EstadoUbicacion.LLENA));
    }
}
