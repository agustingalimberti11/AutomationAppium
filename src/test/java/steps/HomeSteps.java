package steps;

import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import util.ContextoEscenario;

public class HomeSteps {

    private final ContextoEscenario contexto;

    public HomeSteps(ContextoEscenario contexto) {
        this.contexto = contexto;
    }

    @Dado("que estoy en el catalogo")
    public void que_estoy_en_el_catalogo() {
        contexto.home().esperarCatalogo();
    }

    @Cuando("abro el producto {string}")
    public void abro_el_producto(String producto) {
       contexto.home().abrirProducto(producto);
    }
}
