package co.edu.uniquindio.SOLID.Model;

import co.edu.uniquindio.SOLID.Service.Observer.ObservadorPedido;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private String codigo;
    private LocalDateTime fechaCreacion;
    private Cliente cliente;
    private List<ItemPedido> items;
    private int totalItems;
    private String direccionEnvio;
    private String notas;
    private String codigoDescuento;

    private EstadoPedido estado;
    private List<ObservadorPedido> observadores;

    public Pedido(PedidoBuilder builder) {
        this.codigo = builder.codigo;
        this.fechaCreacion = builder.fechaCreacion;
        this.cliente = builder.cliente;
        this.items = builder.items;
        this.direccionEnvio = builder.direccionEnvio;
        this.notas = builder.notas;
        this.codigoDescuento = builder.codigoDescuento;
        this.totalItems = this.items.size();
        this.estado = EstadoPedido.CREADO;
        this.observadores = new ArrayList<>();
    }


    public String getCodigo() {return codigo;}
    public LocalDateTime getFechaCreacion() {return fechaCreacion;}
    public Cliente getCliente() {return cliente;}
    public List<ItemPedido> getItems() {return items;}
    public String getDireccionEnvio() {return direccionEnvio;}
    public String getNotas() {return notas;}
    public String getCodigoDescuento() {return codigoDescuento;}
    public int getTotalItems() {return totalItems;}

    public void agregarObservador(ObservadorPedido observador) {
        observadores.add(observador);
    }

    public void eliminarObservador(ObservadorPedido observador) {
        observadores.remove(observador);
    }

    private void notificarObservadores(String mensaje) {
        for (ObservadorPedido obs : observadores) {
            obs.actualizar(this, mensaje);
        }
    }

    public void setEstado(EstadoPedido nuevoEstado) {
        this.estado = nuevoEstado;
        String mensaje = "El pedido " + codigo + " ha cambiado a estado: " + nuevoEstado;
        notificarObservadores(mensaje);
    }

    public EstadoPedido getEstado() {
        return estado;
    }
}
