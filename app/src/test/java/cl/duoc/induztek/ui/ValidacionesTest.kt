package cl.duoc.induztek.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas de las validaciones del login y de la lectura de mediciones
class ValidacionesTest {

    @Test
    fun login_conCamposVacios_muestraErrorPorCampo() {
        val vm = LoginViewModel()

        vm.ingresar()

        assertEquals("Ingresa tu correo", vm.form.value.errorCorreo)
        assertEquals("Ingresa tu contraseña", vm.form.value.errorClave)
        assertNull(vm.tecnico.value)
    }

    @Test
    fun login_conCorreoMalEscrito_muestraError() {
        val vm = LoginViewModel()
        vm.onCorreoChange("tecnico1")
        vm.onClaveChange("1234")

        vm.ingresar()

        assertEquals("El correo no es válido", vm.form.value.errorCorreo)
    }

    @Test
    fun login_conClaveIncorrecta_noEntra() {
        val vm = LoginViewModel()
        vm.onCorreoChange("tecnico1@induztek.test")
        vm.onClaveChange("9999")

        vm.ingresar()

        assertEquals("Correo o contraseña incorrectos", vm.form.value.error)
        assertNull(vm.tecnico.value)
    }

    @Test
    fun cerrarSesion_borraAlTecnico() {
        val vm = LoginViewModel()
        vm.onCorreoChange("tecnico1@induztek.test")
        vm.onClaveChange("1234")
        vm.ingresar()

        vm.cerrarSesion()

        assertNull(vm.tecnico.value)
    }

    @Test
    fun leerNumero_aceptaComaYPunto() {
        assertEquals(4.2, leerNumero("4,2")!!, 0.0)
        assertEquals(4.2, leerNumero(" 4.2 ")!!, 0.0)
    }

    @Test
    fun leerNumero_conTexto_devuelveNull() {
        assertNull(leerNumero("abc"))
        assertNull(leerNumero(""))
    }
}
