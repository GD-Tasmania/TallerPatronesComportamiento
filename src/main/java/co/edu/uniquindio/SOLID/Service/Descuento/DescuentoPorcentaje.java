package co.edu.uniquindio.SOLID.Service.Descuento;

import co.edu.uniquindio.SOLID.Model.Pedido;

public class DescuentoPorcentaje implements EstrategiaDescuento {
    private String codigo;
    private double porcentaje;

    public DescuentoPorcentaje(String codigo, double porcentaje) {
        this.codigo = codigo;
        this.porcentaje = porcentaje;
    }

    @Override
    public double calcularDescuento(double subtotal, Pedido pedido) {
        return subtotal * (this.porcentaje / 100.0);
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    @Override
    public boolean esAplicable(Pedido pedido) {
        return true;
    }
}