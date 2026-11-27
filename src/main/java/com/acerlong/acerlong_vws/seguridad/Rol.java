package com.acerlong.acerlong_vws.seguridad;

public enum Rol {
    ADMIN("Administrador"),
    JEFE("Jefe de almacén"),
    RECEPCIONISTA("Recepcionista"),
    OPERADOR("Operador de almacén"),
    DESPACHO("Auxiliar de despacho"),
    CONTROLLER("Controller de inventario");

    private final String descripcion;

    Rol(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
