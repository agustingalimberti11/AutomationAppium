package util;

import io.cucumber.java.Scenario;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;

public class EvidenciaAllure {

    private final ContextoEscenario contexto;

    public EvidenciaAllure(ContextoEscenario contexto) {
        this.contexto = contexto;
    }

    @Attachment(value = "{nombre}", type = "image/png", fileExtension = ".png")
    public byte[] adjuntarPantalla(String nombre) {
        return contexto.driver().getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Jerarquía de la pantalla al fallar", type = "application/xml", fileExtension = ".xml")
    public String adjuntarJerarquia() {
        return contexto.driver().getPageSource();
    }

    @Attachment(value = "Contexto de la ejecución móvil", type = "text/plain", fileExtension = ".txt")
    public String adjuntarContexto(Scenario escenario) {
        String dispositivo = contexto.driver() == null ? "Sin sesión de Appium"
                : contexto.driver().getCapabilities().toString();
        return """
                Escenario: %s
                Estado: %s
                Feature: %s
                Línea: %s
                Tags: %s
                Dispositivo: %s
                """.formatted(escenario.getName(), escenario.getStatus(), escenario.getUri(),
                escenario.getLine(), escenario.getSourceTagNames(), dispositivo);
    }

    @Attachment(value = "{nombre}", type = "video/mp4", fileExtension = ".mp4")
    public byte[] adjuntarVideo(String nombre, byte[] video) {
        return video;
    }

    @Attachment(value = "Logcat de Android al fallar", type = "text/plain", fileExtension = ".txt")
    public String adjuntarLogcat(String logs) {
        return logs;
    }
}
