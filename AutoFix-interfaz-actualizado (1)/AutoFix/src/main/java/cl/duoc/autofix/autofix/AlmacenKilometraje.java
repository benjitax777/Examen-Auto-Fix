package cl.duoc.autofix.autofix;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

class AlmacenKilometraje {

    private static final Path ARCHIVO = Path.of("kilometrajes.properties");

    private final Properties datos = new Properties();

    AlmacenKilometraje() {
        if (Files.isRegularFile(ARCHIVO)) {
            try (InputStream entrada = Files.newInputStream(ARCHIVO)) {
                datos.load(entrada);
            } catch (IOException e) {
                System.out.println("Error al leer kilometrajes: " + e.getMessage());
            }
        }
    }

    Optional<Long> obtener(String patente) {
        String valor = datos.getProperty(patente);
        if (valor == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(valor));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    boolean guardar(String patente, long kilometraje) {
        datos.setProperty(patente, String.valueOf(kilometraje));
        return persistir();
    }

    void eliminar(String patente) {
        if (datos.remove(patente) != null) {
            persistir();
        }
    }

    private boolean persistir() {
        try (OutputStream salida = Files.newOutputStream(ARCHIVO)) {
            datos.store(salida, null);
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar kilometrajes: " + e.getMessage());
            return false;
        }
    }
}
