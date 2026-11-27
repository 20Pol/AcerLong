package com.acerlong.acerlong_vws.recepcion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoteRepository extends JpaRepository<Lote, Long> {
    Optional<Lote> findByCodigoLote(String codigoLote);

    boolean existsByCodigoLote(String codigoLote);

    List<Lote> findByEstadoOrderByIdAsc(EstadoLote estado);

    long countByCodigoLoteStartingWith(String prefijo);

    @org.springframework.data.jpa.repository.Query("select count(l) from Lote l where l.estado = :estado and l.recepcion.estado <> :excluir")
    long contarPorUbicar(@org.springframework.data.repository.query.Param("estado") EstadoLote estado,
                         @org.springframework.data.repository.query.Param("excluir") EstadoRecepcion excluir);
}
