package hooks;

import util.ContextoEscenario;
import util.EvidenciaAllure;
import io.appium.java_client.android.AndroidStartScreenRecordingOptions;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;


/** Video por escenario y logcat de Android cuando falla, antes de cerrar la sesion. */
public class DiagnosticoMovilHooks {

    private final ContextoEscenario contexto;
    private final EvidenciaAllure evidencia;
    private boolean grabando;

    public DiagnosticoMovilHooks(ContextoEscenario contexto, EvidenciaAllure evidencia) {
        this.contexto = contexto;
        this.evidencia = evidencia;
    }

    // La sesion se abre en Before(0); los pasos Gherkin todavia no comenzaron.
    @Before(order = 10)
    public void iniciarDiagnostico(Scenario escenario) {
        if (contexto.driver() == null) {
            return;
        }
        try {
            // Leer vacia el buffer de Appium y evita mezclar logs anteriores al escenario.
            contexto.driver().manage().logs().get("logcat");
        } catch (RuntimeException error) {
            escenario.log("No se pudo iniciar la ventana de logcat: " + error.getMessage());
        }
        try {
            contexto.driver().startRecordingScreen(
                    AndroidStartScreenRecordingOptions.startScreenRecordingOptions()
                            .withTimeLimit(Duration.ofSeconds(180))
                            .withBitRate(2_000_000));
            grabando = true;
        } catch (RuntimeException error) {
            escenario.log("No se pudo iniciar el video: " + error.getMessage());
        }
    }

    // After(10) adjunta la evidencia existente y After(0) cierra el driver.
    @After(order = 5)
    public void finalizarDiagnostico(Scenario escenario) {
        if (contexto.driver() == null) {
            return;
        }
        if (escenario.isFailed()) {
            try {
                adjuntarLogcat();
            } catch (RuntimeException error) {
                escenario.log("No se pudo adjuntar logcat: " + error.getMessage());
            }
        }
        if (grabando) {
            grabando = false;
            try {
                String grabacion = contexto.driver().stopRecordingScreen();
                if (grabacion == null || grabacion.isBlank()) {
                    escenario.log("Appium no devolvio contenido para el video del escenario.");
                    return;
                }
                evidencia.adjuntarVideo("Video - " + escenario.getName(),
                        Base64.getDecoder().decode(grabacion));
            } catch (RuntimeException error) {
                escenario.log("No se pudo recuperar o adjuntar el video: " + error.getMessage());
            }
        }
    }

    private void adjuntarLogcat() {
        LogEntries entradas = contexto.driver().manage().logs().get("logcat");
        StringBuilder texto = new StringBuilder(
                "Logcat de Android desde el inicio de los pasos del escenario.\n"
                        + "Incluye mensajes de la aplicacion y del sistema.\n\n");
        boolean hayEntradas = false;
        for (LogEntry entrada : entradas) {
            hayEntradas = true;
            texto.append(Instant.ofEpochMilli(entrada.getTimestamp())).append(' ')
                    .append(entrada.getLevel()).append(' ')
                    .append(entrada.getMessage()).append('\n');
        }
        if (!hayEntradas) {
            texto.append("Android no devolvio entradas de logcat en este periodo.\n");
        }
        evidencia.adjuntarLogcat(texto.toString());
    }
}
