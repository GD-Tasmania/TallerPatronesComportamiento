package co.edu.uniquindio.SOLID.Service.Observer;
import co.edu.uniquindio.SOLID.Model.Pedido;

public class NotificadorCliente implements ObservadorPedido {
    @Override
    public void actualizar(Pedido pedido, String mensaje) {
        System.out.println("📢 [Cliente] Notificación al cliente "
                + pedido.getCliente().getNombre()
                + ": " + mensaje);
    }
}