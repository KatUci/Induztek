package cl.duoc.pruebas.controller;

import cl.duoc.pruebas.model.Prueba;
import cl.duoc.pruebas.service.PruebaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Controller: recibe las peticiones HTTP de la app (o de Postman) y responde en JSON
@RestController
@RequestMapping("/api/v1/pruebas")
public class PruebaController {

    private final PruebaService service;

    public PruebaController(PruebaService service) {
        this.service = service;
    }

    // GET /api/v1/pruebas -> lista de pruebas (200)
    @GetMapping
    public List<Prueba> listar() {
        return service.listar();
    }

    // GET /api/v1/pruebas/{id} -> una prueba (200) o 404 si no existe
    @GetMapping("/{id}")
    public ResponseEntity<Prueba> buscar(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/v1/pruebas -> crea la prueba y la devuelve con su id (201)
    @PostMapping
    public ResponseEntity<Prueba> crear(@RequestBody Prueba prueba) {
        Prueba creada = service.guardar(prueba);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // PUT /api/v1/pruebas/{id} -> modifica y la devuelve (200) o 404
    @PutMapping("/{id}")
    public ResponseEntity<Prueba> actualizar(@PathVariable Long id, @RequestBody Prueba prueba) {
        return service.actualizar(id, prueba)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/v1/pruebas/{id} -> borra (204) o 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (service.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
