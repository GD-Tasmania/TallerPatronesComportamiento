package co.edu.uniquindio.SOLID.Service.Descuento;

import co.edu.uniquindio.SOLID.Model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class GestorDescuentos {
    private List<EstrategiaDescuento> estrategias;

    public GestorDescuentos() {
        this.estrategias = new ArrayList<>();

        estrategias.add(new DescuentoPorcentaje("DTO10", 10.0));
        estrategias.add(new DescuentoCantidadFija("DESC5000", 5000.0));
        estrategias.add(new DescuentoPorVolumen("VOL15", 5, 15.0));
    }

    public double aplicarDescuento(double subtotal, Pedido pedido) {
        String codigoDescuento = pedido.getCodigoDescuento();

        if (codigoDescuento == null || codigoDescuento.isEmpty()) {
            return 0.0;
        }

        for (EstrategiaDescuento estrategia : estrategias) {
            if (estrategia.getCodigo().equalsIgnoreCase(codigoDescuento)
                    && estrategia.esAplicable(pedido)) {
                return estrategia.calcularDescuento(subtotal, pedido);
            }
        }

        // Si no se encuentra una estrategia válida
        return 0.0;
    }
}