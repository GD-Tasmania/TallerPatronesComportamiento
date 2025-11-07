package co.edu.uniquindio.SOLID.Service.Observer;

import co.edu.uniquindio.SOLID.Model.Pedido;

public interface ObservadorPedido {
    void actualizar(Pedido pedido, String mensaje);
}
