package cl.duoc.pruebas.repository;

import cl.duoc.pruebas.model.Prueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Repository: habla con MySQL. JpaRepository ya trae findAll, findById, save,
// existsById y deleteById, así que no hay que escribir SQL
@Repository
public interface PruebaRepository extends JpaRepository<Prueba, Long> {
}
