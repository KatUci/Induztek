package cl.duoc.induztek.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Prueba del ViewModel: el login con datos correctos guarda al técnico
class LoginViewModelTest {

    private val vm = LoginViewModel()

    @Test
    fun ingresar_conDatosCorrectos_guardaElTecnico() {
        var entro = false

        // Hago: escribo el usuario de prueba y aprieto Ingresar
        vm.onCorreoChange("tecnico1@induztek.test")
        vm.onClaveChange("1234")
        vm.ingresar { entro = true }

        // Reviso: entró a la app y quedó guardado el nombre del técnico
        assertTrue(entro)
        assertEquals("Camila R.", vm.tecnico.value)
    }
}
