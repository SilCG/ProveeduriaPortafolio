package cg.sil.bl.entities;

import cg.sil.bl.exceptions.DatoInvalidoException;
import cg.sil.utils.Validador;

import java.util.Objects;

public class Cliente {

    // Atributos
    private String nombreCompleto;
    private String cedula;
    private String correoElectronico;
    private String tipoCliente;

    // Métodos
    // Constructor
    public Cliente (String nombreCompleto, String cedula, String correoElectronico, String tipoCliente) throws DatoInvalidoException {
        this.nombreCompleto = Validador.texto(nombreCompleto, "El nombre completo");
        this.cedula = Validador.soloDigitos(cedula, "La cédula", 9, 12);
        this.correoElectronico = Validador.correo(correoElectronico, "El correo");
        this.tipoCliente = validarTipoCliente(tipoCliente);
    }

    // Validacion
    public static boolean tipoValido(String tipoCliente){
        if (tipoCliente == null) {
            return false;
        }
        String limpio = tipoCliente.trim();
        return limpio.equalsIgnoreCase("Estudiante") || limpio.equalsIgnoreCase("Padre de familia") || limpio.equalsIgnoreCase("Profesor") || limpio.equalsIgnoreCase("Administrativo");
    }

    // Getters
    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCedula() {
        return cedula;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    // Setters
    public void setNombreCompleto(String nombreCompleto) throws DatoInvalidoException {
        this.nombreCompleto = Validador.texto(nombreCompleto, "El nombre completo");
    }

    public void setCedula(String cedula) throws DatoInvalidoException {
        this.cedula = Validador.soloDigitos(cedula, "La cédula", 9, 12);
    }

    public void setCorreoElectronico(String correoElectronico) throws DatoInvalidoException {
        this.correoElectronico = Validador.correo(correoElectronico, "El correo");
    }

    public void setTipoCliente(String tipoCliente) throws DatoInvalidoException {
        this.tipoCliente = validarTipoCliente(tipoCliente);
    }

    // Dependencia - Reciba la canasta como parametro pero no se guarda
    public void comprar(Canasta canasta) throws DatoInvalidoException {
        if (canasta == null) {
            throw new DatoInvalidoException("La canasta no puede ser nula.");
        }
        System.out.println(nombreCompleto + " (" + tipoCliente + ") compra:");
        System.out.println(canasta);
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Cliente)) return false;
        Cliente otro = (Cliente) objeto;
        return this.cedula.equals(otro.cedula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    // toString()
    @Override
    public String toString() {
        return "\ncg.sil.cg.sil.bl.bl.entities.entities.Cliente: " + nombreCompleto + ", Cédula: " + cedula
                + ", Correo: " + correoElectronico + ", Tipo: " + tipoCliente;
    }

    // Validar tipo de cg.sil.cg.sil.bl.bl.entities.entities.Cliente
    private static String validarTipoCliente(String tipo) throws DatoInvalidoException {
        if (!tipoValido(tipo)) {
            throw new DatoInvalidoException("El tipo de cliente debe ser Estudiante, Padre de familia, Profesor o Administrativo.");
        }
        return tipo.trim();
    }




}

