package cl.duoc.pruebas.service;

import cl.duoc.pruebas.model.Prueba;
import cl.duoc.pruebas.repository.PruebaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Pruebas unitarias del Service. El repository es falso (mock), así no se usa MySQL
@ExtendWith(MockitoExtension.class)
class PruebaServiceTest {

    @Mock
    private PruebaRepository repository;

    @InjectMocks
    private PruebaService service;

    private Prueba crearPrueba() {
        Prueba p = new Prueba();
        p.setEquipoCodigo("TR-001");
        p.setTipoPrueba("Resistencia de aislación");
        p.setFecha(1_700_000_000_000L);
        p.setAtTierra(1500.0);
        p.setBtTierra(1200.0);
        p.setAtBt(1800.0);
        p.setResultado("Aprobado");
        p.setTecnico("tecnico1");
        return p;
    }

    @Test
    void listar_devuelveLasPruebasDelRepository() {
        when(repository.findAll()).thenReturn(List.of(crearPrueba(), crearPrueba()));

        List<Prueba> lista = service.listar();

        assertThat(lista).hasSize(2);
    }

    @Test
    void guardar_devuelveLaPruebaConId() {
        Prueba guardada = crearPrueba();
        guardada.setId(1L);
        when(repository.save(any(Prueba.class))).thenReturn(guardada);

        Prueba resultado = service.guardar(crearPrueba());

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getEquipoCodigo()).isEqualTo("TR-001");
    }

    @Test
    void actualizar_siNoExiste_devuelveVacioYNoGuarda() {
        when(repository.existsById(99L)).thenReturn(false);

        Optional<Prueba> resultado = service.actualizar(99L, crearPrueba());

        assertThat(resultado).isEmpty();
        verify(repository, never()).save(any(Prueba.class));
    }

    @Test
    void eliminar_siExiste_borraYDevuelveTrue() {
        when(repository.existsById(1L)).thenReturn(true);

        boolean borrada = service.eliminar(1L);

        assertThat(borrada).isTrue();
        verify(repository).deleteById(1L);
    }
}
