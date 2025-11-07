package co.edu.uniquindio.SOLID.Service;

import co.edu.uniquindio.SOLID.Model.*;
import co.edu.uniquindio.SOLID.Model.DTO.ItemPedidoDTO;
import co.edu.uniquindio.SOLID.Model.DTO.PedidoDTO;
import co.edu.uniquindio.SOLID.Model.DTO.ResumenPedidoDTO;
import co.edu.uniquindio.SOLID.Service.Descuento.GestorDescuentos;
import co.edu.uniquindio.SOLID.Service.Envio.Envio;
import co.edu.uniquindio.SOLID.Service.Envio.EnvioExpress;
import co.edu.uniquindio.SOLID.Service.Notificacion.Notificacion;
import co.edu.uniquindio.SOLID.Service.Notificacion.NotificacionFactory;
import co.edu.uniquindio.SOLID.Service.Notificacion.Decorator.NotificacionConLogging;
import co.edu.uniquindio.SOLID.Service.Observer.*;
import co.edu.uniquindio.SOLID.Service.Pago.MetodoPago;
import co.edu.uniquindio.SOLID.Service.Pago.PagoFactory;

import java.util.ArrayList;
import java.util.List;

public class PedidoService {
    CatalogoProductosService catalogoProductosService;
    ClienteService clienteService;

    public PedidoService(CatalogoProductosService catalogoProductosService) {
        this.catalogoProductosService = catalogoProductosService;
        this.clienteService = new ClienteService();
    }

    public Pedido crearPedido(PedidoDTO pedidoDTO) {

        List<ItemPedido> items = new ArrayList<ItemPedido>();

        for (ItemPedidoDTO item : pedidoDTO.itemsPedido) {
            Producto producto = catalogoProductosService.buscarProducto(item.skuProducto);
            if (producto != null) {
                ItemPedido itemPedido = new ItemPedido(producto, item.cantidad);
                items.add(itemPedido);
            }
        }

        Cliente cliente = clienteService.buscarClienteEntity(pedidoDTO.idCliente);

        PedidoBuilder pedidoBuilder = new PedidoBuilder(pedidoDTO.codigo,cliente,items, pedidoDTO.direccionEnvio);

        if (pedidoDTO.notas != null || !pedidoDTO.notas.isEmpty()){
            pedidoBuilder.withNotas(pedidoDTO.notas);
        }

        if (pedidoDTO.codigoDescuento !=null || !pedidoDTO.codigoDescuento.isEmpty()){
            pedidoBuilder.withCodigoDescuento(pedidoDTO.codigoDescuento);
        }

        Pedido pedido = pedidoBuilder.build();

        Envio envio = new EnvioExpress();
        double total = calcularTotal(pedido, envio);
        System.out.println("Total del pedido $ " + total);

        MetodoPago pago = PagoFactory.crearPago("TARJETA");
        pago.procesarPago(total);


        Notificacion notificacionBase = NotificacionFactory.crearNotificacion("SMS");
        Notificacion notificacion = new NotificacionConLogging(notificacionBase);
        notificacion.enviar("Su pedido " + pedido.getCodigo() + " ha sido procesado exitosamente.");

        return pedido;
    }

    public double calcularSubtotal(Pedido pedido) {
        double subtotal = 0;

        for (ItemPedido item : pedido.getItems()) {
            subtotal += item.getProducto().getPrecio() * item.getCantidad();
        }

        return subtotal;
    }

    public double calcularTotal(Pedido pedido, Envio envio) {
        double subtotal = 0.0;
        for (ItemPedido item : pedido.getItems()) {
            subtotal += item.calcularSubtotal();
        }

        GestorDescuentos gestor = new GestorDescuentos();
        double descuento = gestor.aplicarDescuento(subtotal, pedido);

        double costoEnvio = 0.0;
        if (envio != null) {
            try {
                costoEnvio = envio.calcularCostoEnvio();
            } catch (NoSuchMethodError e) {
                System.err.println("⚠️ Verifica el nombre del método del costo en Envio.java");
            }
        }

        return (subtotal - descuento + costoEnvio);
    }

    public ResumenPedidoDTO procesarPedido(PedidoDTO pedidoDTO) {
        // 1️⃣ Crear el pedido normalmente
        Pedido pedidoCreado = crearPedido(pedidoDTO);

        // 2️⃣ Registrar los observadores (suscriptores) — integración del patrón Observer
        pedidoCreado.agregarObservador(new NotificadorCliente());
        pedidoCreado.agregarObservador(new NotificadorAdministrador());
        pedidoCreado.agregarObservador(new NotificadorBodega());
        pedidoCreado.agregarObservador(new AuditoriaPedidos());

        // 3️⃣ Cambiar los estados del pedido para generar las notificaciones
        pedidoCreado.setEstado(EstadoPedido.CREADO);
        pedidoCreado.setEstado(EstadoPedido.EN_PROCESO);
        pedidoCreado.setEstado(EstadoPedido.ENTREGADO);

        // 4️⃣ Construir el resumen del pedido (manteniendo la lógica original)
        ResumenPedidoDTO resumen = new ResumenPedidoDTO();
        resumen.codigo = pedidoCreado.getCodigo();
        resumen.nombreCliente = pedidoCreado.getCliente().getNombre();
        resumen.items = pedidoDTO.itemsPedido;
        resumen.direccionEnvio = pedidoDTO.direccionEnvio;
        resumen.notas = pedidoDTO.notas;
        resumen.codigoDescuento = pedidoDTO.codigoDescuento;
        resumen.subtotal = calcularSubtotal(pedidoDTO.itemsPedido);
        resumen.costoEnvio = calcularCostoEnvio("ESTANDAR");

        // 🔹 NOTA: aquí se asume que calcularTotal() ahora integra el patrón Strategy.
        resumen.total = calcularTotal(resumen.subtotal, resumen.costoEnvio);

        resumen.estado = "PROCESADO";

        // 5️⃣ Retornar el resumen final del pedido
        return resumen;
    }
    
    /**
     * Calcula subtotal de items DTO
     */
    public double calcularSubtotal(List<ItemPedidoDTO> items) {
        double subtotal = 0;
        for (ItemPedidoDTO item : items) {
            Producto producto = catalogoProductosService.buscarProducto(item.skuProducto);
            if (producto != null) {
                subtotal += producto.getPrecio() * item.cantidad;
            }
        }
        return subtotal;
    }
    
    /**
     * Calcula costo de envío por tipo
     */
    public double calcularCostoEnvio(String tipoEnvio) {
        if (tipoEnvio != null && tipoEnvio.equals("EXPRESS")) {
            return 15000; // EXPRESS
        } else {
            return 7000; // ESTANDAR
        }
    }
    
    /**
     * Calcula total simple
     */
    public double calcularTotal(double subtotal, double costoEnvio) {
        return subtotal + costoEnvio;
    }
}
