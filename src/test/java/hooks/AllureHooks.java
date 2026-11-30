package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.model.Label;
import io.qameta.allure.model.TestResult;
import org.openqa.selenium.WebDriverException;
import util.ContextoEscenario;
import util.EvidenciaAllure;

import java.util.*;

public class AllureHooks {

    private static final String PREFIJO_ETIQUETA = "@allure.label.";
    private final ContextoEscenario contexto;
    private final EvidenciaAllure evidencia;

    public AllureHooks(ContextoEscenario contexto, EvidenciaAllure evidencia) {
        this.contexto = contexto;
        this.evidencia = evidencia;
    }

    // Un único hook para cualquier feature, antes de abrir Appium.
    @Before(order = -100)
    public void aplicarMetadatos(Scenario escenario) {
        // En un @Before el contexto activo es el fixture; usamos el UUID del escenario.
        Allure.getLifecycle().updateTestCase(escenario.getId(),
                resultado -> aplicarEtiquetas(resultado, escenario.getSourceTagNames()));
    }

    static void aplicarEtiquetas(TestResult resultado, Collection<String> tags) {
        Map<String, String> etiquetas = new LinkedHashMap<>();
        // Cucumber entrega primero los tags heredados y luego los del escenario/ejemplos.
        // El valor más específico reemplaza el valor general de la misma etiqueta.
        for (String tag : tags) {
            if (!tag.startsWith(PREFIJO_ETIQUETA)) {
                continue;
            }
            int separador = tag.indexOf(':', PREFIJO_ETIQUETA.length());
            if (separador <= PREFIJO_ETIQUETA.length() || separador == tag.length() - 1) {
                throw new IllegalArgumentException("Tag inválido: " + tag
                        + ". Usar @allure.label.nombre:valor");
            }
            String nombre = tag.substring(PREFIJO_ETIQUETA.length(), separador);
            String valor = tag.substring(separador + 1);
            if ("severity".equals(nombre)) {
                valor = SeverityLevel.valueOf(valor.toUpperCase(Locale.ROOT)).value();
            }
            etiquetas.put(nombre, valor);
        }
        if (etiquetas.isEmpty()) {
            return;
        }
        List<Label> actuales = new ArrayList<>(resultado.getLabels());
        actuales.removeIf(etiqueta -> etiquetas.containsKey(etiqueta.getName())
                // Evita que el generador vuelva a interpretar el tag y duplique etiquetas.
                || ("tag".equals(etiqueta.getName())
                && etiqueta.getValue().startsWith(PREFIJO_ETIQUETA.substring(1))));
        etiquetas.forEach((nombre, valor) ->
                actuales.add(new Label().setName(nombre).setValue(valor)));
        resultado.setLabels(actuales);
    }

    // Los @After corren de mayor a menor orden: evidencia antes del cierre (orden 0).
    @After(order = 10)
    public void adjuntarEvidencias(Scenario escenario) {
        evidencia.adjuntarContexto(escenario);
        if (contexto.driver() == null) {
            escenario.log("Sin sesión móvil disponible para capturar evidencia visual.");
            return;
        }

        try {
            if (escenario.isFailed()) {
                evidencia.adjuntarJerarquia();
                // Hooks.cerrarApp conserva la captura de pantalla de fallo para toda la suite.
            } else {
                evidencia.adjuntarPantalla("Pantalla final - " + escenario.getName());
            }
        } catch (WebDriverException error) {
            escenario.log("No se pudo adjuntar evidencia móvil: " + error.getMessage());
        }
    }
}
