package co.edu.uniquindio.SOLID.Service.Observer;

import co.edu.uniquindio.SOLID.Model.Pedido;

public class NotificadorAdministrador implements ObservadorPedido {
    @Override
    public void actualizar(Pedido pedido, String mensaje) {
        System.out.println("🧑‍💼 [Administrador] Alerta: "
                + mensaje + " (Código: " + pedido.getCodigo() + ")");
    }
}