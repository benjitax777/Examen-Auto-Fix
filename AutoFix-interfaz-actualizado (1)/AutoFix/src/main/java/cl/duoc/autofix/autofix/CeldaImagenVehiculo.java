package cl.duoc.autofix.autofix;

import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Vehiculo;

import java.util.Optional;

class CeldaImagenVehiculo extends TableCell<Vehiculo, Vehiculo> {

    private final AlmacenImagenes almacen;
    private final ImageView vista = new ImageView();
    private final Label sinImagen = new Label("Sin imagen");

    CeldaImagenVehiculo(AlmacenImagenes almacen) {
        this.almacen = almacen;
        vista.setFitWidth(76);
        vista.setFitHeight(44);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        sinImagen.getStyleClass().add("texto-sin-imagen");
        getStyleClass().add("celda-imagen");
    }

    @Override
    protected void updateItem(Vehiculo vehiculo, boolean vacia) {
        super.updateItem(vehiculo, vacia);
        if (vacia || vehiculo == null) {
            setGraphic(null);
            return;
        }
        Optional<Image> imagen = almacen.cargar(vehiculo.getPatente());
        if (imagen.isPresent()) {
            vista.setImage(imagen.get());
            setGraphic(vista);
        } else {
            setGraphic(sinImagen);
        }
    }
}
