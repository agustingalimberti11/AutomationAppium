package steps;

import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import util.ContextoEscenario;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProductoSteps {

    private final ContextoEscenario contexto;

    public ProductoSteps(ContextoEscenario contexto) {
        this.contexto = contexto;
    }

    @Entonces("el detalle muestra el producto {string}")
    public void el_detalle_muestra_el_producto(String mensaje) {
        assertEquals(mensaje, contexto.producto().textoTitulo());
    }
    @Y("el precio del producto contiene {string}")
    public void el_precio_del_producto_contiene(String precio) {
        assertEquals(precio, contexto.producto().textoPrecio());
    }
}
