package cl.duoc.autofix.autofix;

import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

class AlmacenImagenes {

    static final List<String> EXTENSIONES = List.of("png", "jpg", "jpeg", "gif", "bmp");

    private static final Path CARPETA = Path.of("imagenes_vehiculos");
    private static final double ANCHO_MAXIMO = 600;
    private static final double ALTO_MAXIMO = 400;

    private final Map<String, Image> cache = new HashMap<>();

    boolean esImagenValida(File archivo) {
        if (archivo == null || !archivo.isFile() || extensionDe(archivo.getName()).isEmpty()) {
            return false;
        }
        Image imagen = new Image(archivo.toURI().toString());
        return !imagen.isError();
    }

    boolean guardar(String patente, File origen) {
        try {
            Files.createDirectories(CARPETA);
            eliminarArchivos(patente);
            String extension = extensionDe(origen.getName());
            Path destino = CARPETA.resolve(nombreBase(patente) + "." + extension);
            Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
            cache.remove(patente);
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar imagen: " + e.getMessage());
            return false;
        }
    }

    void eliminar(String patente) {
        eliminarArchivos(patente);
        cache.remove(patente);
    }

    Optional<Image> cargar(String patente) {
        if (cache.containsKey(patente)) {
            return Optional.ofNullable(cache.get(patente));
        }
        Optional<Path> archivo = buscarArchivo(patente);
        Image imagen = null;
        if (archivo.isPresent()) {
            Image leida = new Image(archivo.get().toUri().toString(), ANCHO_MAXIMO, ALTO_MAXIMO, true, true);
            if (!leida.isError()) {
                imagen = leida;
            }
        }
        cache.put(patente, imagen);
        return Optional.ofNullable(imagen);
    }

    private Optional<Path> buscarArchivo(String patente) {
        if (!Files.isDirectory(CARPETA)) {
            return Optional.empty();
        }
        String base = nombreBase(patente);
        for (String extension : EXTENSIONES) {
            Path candidato = CARPETA.resolve(base + "." + extension);
            if (Files.isRegularFile(candidato)) {
                return Optional.of(candidato);
            }
        }
        return Optional.empty();
    }

    private void eliminarArchivos(String patente) {
        if (!Files.isDirectory(CARPETA)) {
            return;
        }
        String base = nombreBase(patente);
        try (Stream<Path> archivos = Files.list(CARPETA)) {
            archivos.filter(ruta -> {
                String nombre = ruta.getFileName().toString();
                int punto = nombre.lastIndexOf('.');
                return punto > 0 && nombre.substring(0, punto).equals(base);
            }).forEach(ruta -> {
                try {
                    Files.deleteIfExists(ruta);
                } catch (IOException e) {
                    System.out.println("Error al eliminar imagen: " + e.getMessage());
                }
            });
        } catch (IOException e) {
            System.out.println("Error al eliminar imagen: " + e.getMessage());
        }
    }

    private String nombreBase(String patente) {
        return patente.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private String extensionDe(String nombre) {
        int punto = nombre.lastIndexOf('.');
        if (punto < 0) {
            return "";
        }
        String extension = nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
        return EXTENSIONES.contains(extension) ? extension : "";
    }
}
