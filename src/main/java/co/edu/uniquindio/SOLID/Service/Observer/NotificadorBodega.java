package co.edu.uniquindio.SOLID.Service.Observer;

import co.edu.uniquindio.SOLID.Model.Pedido;

public class NotificadorBodega implements ObservadorPedido {
    @Override
    public void actualizar(Pedido pedido, String mensaje) {
        System.out.println("🏭 [Bodega] Pedido " + pedido.getCodigo()
                + " listo para preparar. " + mensaje);
    }
}