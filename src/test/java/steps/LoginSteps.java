package steps;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.qameta.allure.Step;
import util.ContextoEscenario;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LoginSteps {

    private final ContextoEscenario contexto;

    public LoginSteps(ContextoEscenario contexto) {
        this.contexto = contexto;
    }


    @Dado("que estoy en la pantalla de login")
    @Step("Abrir y esperar la pantalla del login")
    public void que_estoy_en_la_pantalla_de_login() {
        contexto.home().irALogin();
        contexto.login().esperarPantalla();
    }

    @Cuando("ingreso el usuario {string}")
    @Step("Completar usuario: {string}")
    public void ingreso_el_usuario(String string) {
        contexto.login().escribirUsuario(string);
    }
    @Cuando("ingreso la contraseña {string}")
    public void ingreso_la_contraseña(String string) {
        contexto.login().escribirPassword(string);
    }
    @Cuando("envío el formulario de login")
    @Step("Enviar el formulario de inicio de sesion")
    public void envío_el_formulario_de_login() {
        contexto.login().tapLogin();
    }

    @Entonces("veo el titulo {string}")
    public void veo_el_titulo(String string) {
        contexto.home().muestraTitulo(string);
    }

    @Entonces("permanezco en la pantalla de login")
    public void permanezco_en_la_pantalla_de_login() {
        contexto.login().muestraCampoUsuario();
    }
    @Entonces("veo el error de contraseña {string}")
    public void veo_el_error_de_contraseña(String mensaje) {
        assertEquals(mensaje, contexto.login().textoErrorPassword());
    }

    @Entonces("veo el error de usuario {string}")
    public void veo_el_error_de_usuario(String mensaje) {
        assertEquals(mensaje, contexto.login().textoErrorUsuario());
    }
}
