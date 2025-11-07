package co.edu.uniquindio.SOLID.Service.Observer;

import co.edu.uniquindio.SOLID.Model.Pedido;

import java.time.LocalDateTime;

public class AuditoriaPedidos implements ObservadorPedido {

    @Override
    public void actualizar(Pedido pedido, String mensaje) {
        System.out.println("📝 [Auditoría] "
                + LocalDateTime.now() + " - "
                + "Pedido " + pedido.getCodigo()
                + " cambió de estado. " + mensaje);
    }
}