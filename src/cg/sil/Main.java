package cg.sil;

import cg.sil.bl.exceptions.PersistenciaException;
import cg.sil.tl.Controller;
import cg.sil.ui.Menu;

public class Main {
    public static void main(String[] args) {
        Controller controller = new Controller();
        try {
            controller.cargarDatos(); // pasa los datos de MySQL a memoria
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            return; // sin base de datos el programa no puede trabajar
        }
        new Menu(controller).iniciar();
    }
}