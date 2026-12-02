package cl.duoc.pruebas.service;

import cl.duoc.pruebas.model.Prueba;
import cl.duoc.pruebas.repository.PruebaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Service: la lógica del CRUD. Está entre el Controller y el Repository
@Service
public class PruebaService {

    private final PruebaRepository repository;

    // Spring entrega el repository solo (inyección de dependencias)
    public PruebaService(PruebaRepository repository) {
        this.repository = repository;
    }

    // READ: todas las pruebas
    public List<Prueba> listar() {
        return repository.findAll();
    }

    // READ: una prueba por id (puede no existir)
    public Optional<Prueba> buscarPorId(Long id) {
        return repository.findById(id);
    }

    // CREATE: guarda una prueba nueva. El id lo pone MySQL
    public Prueba guardar(Prueba prueba) {
        prueba.setId(null);
        return repository.save(prueba);
    }

    // UPDATE: cambia una prueba que ya existe. Si no existe devuelve vacío
    public Optional<Prueba> actualizar(Long id, Prueba datos) {
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        return Optional.of(repository.save(datos));
    }

    // DELETE: borra una prueba. Devuelve false si no existía
    public boolean eliminar(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
