package ar.edu.unq.po2.integrador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDate;

public class Reserva implements Visitable {
	private final Cliente cliente;
	private List<ItemCatalogo> items = new ArrayList<>();
	private List<Voucher> vouchers = new ArrayList<>();
	private EstadoReserva estadoActual;
	private EstadoTraslado trasladoActual;
	private List<ObservadorReserva> observadores = new ArrayList<>();
	private MetodoPago metodoPago;
	private LocalDate fecha;
	
	public Reserva(Cliente cliente) {
		this.cliente = cliente;
		this.estadoActual = new EstadoSolicitudPendiente();
		
	}
	
	public Cliente getCliente() {
		return cliente;
	}
	
	public List<Voucher> getVouchers(){
		return vouchers;
	}
	
	public MetodoPago getMetodoPago() {
		return metodoPago;
	}
	
	public void setMetodoPago(MetodoPago metodo) {
		this.metodoPago = metodo;
	}
	
	// --------- estados y observadores ---------
	
	public EstadoReserva getEstadoActual() {
		return estadoActual;
	}
	
	public void setEstadoActual(EstadoReserva nuevo) {
		EstadoReserva anterior = this.estadoActual;
		this.estadoActual = nuevo;
		this.notificarObservadores(this, anterior, nuevo);
	}
	
	public void agregarObservador(ObservadorReserva observador) {
		observadores.add(observador);
	}
	
	public void quitarObservador(ObservadorReserva observador) {
		observadores.remove(observador);
	}
	
	private void notificarObservadores(Reserva reserva, EstadoReserva anterior, EstadoReserva nuevo) {
		for (ObservadorReserva o : observadores) {
			o.actualizarEstado(this, anterior, nuevo);
		}
	}
	
	// ------- cupos -------
	
	public void reservarCupos() {
		for (ItemCatalogo item : items) {
			if (!item.tieneCupoDisponible()) {
				throw new CupoInsuficienteException("Sin cupo para: " + item.getNombre());
			}
		}
		for (ItemCatalogo item : items) {
			item.reservarCupo(1);
		}
	}

	public void liberarCupos() {
		for (ItemCatalogo item : items) {
			item.liberarCupo(1);
		}
	}
	
	// ------- costos y reembolsos -------
	
	public double costoServicio() {
		float totalServicios = 0;
	    for (ItemCatalogo item : items) { 
	        totalServicios += item.getPrecioFinal();
	    }
	    return totalServicios;
	}
	
	public void registrarVoucher(Voucher v) {
		vouchers.add(v);
	}
	 	
	public void generarVoucherReembolso(double monto) {
	    Voucher voucher = new Voucher(monto);
	    this.vouchers.add(voucher);
	}
	
	public void procesarReembolsoCompleto() {
	    double totalReembolso = this.costoServicio() + this.costoTraslado(); //asd
	    this.generarVoucherReembolso(totalReembolso);
	    
	}
	
	public void reembolsarServicios() {
		double totalReembolso = this.costoServicio();
	    this.generarVoucherReembolso(totalReembolso);
	}	
	
	private double costoTraslado() {
		if (trasladoActual == null) return 0;
		return trasladoActual.calcularCostoTraslado(this);
	}
	
	public EstadoTraslado getEstrategiaDeTraslado() {
		return trasladoActual;
	}
	
	public void setEstrategiaDeTraslado(EstadoTraslado trasladoActual) {
		this.trasladoActual = trasladoActual;
	}
	
	public List<ItemCatalogo> getItems(){
		return Collections.unmodifiableList(items);
		
	}

	// ------- operaciones: delegan a los estados
	
	public void agregarServicio(ItemCatalogo item) {
		estadoActual.agregarServicio(this, item); 
	}

	public void quitarServicio(ItemCatalogo item) {
		estadoActual.quitarServicio(this, item); 
	}
	
	public void confirmar() {
		estadoActual.confirmar(this);
	}

	public void hacerCheckIn() {
		estadoActual.hacerCheckIn(this);
	}

	public void iniciar() {
		estadoActual.iniciar(this);
	}

	public void finalizar() {
		estadoActual.finalizar(this);
	}

	public void cancelar() {
		estadoActual.cancelar(this);
	}
	
	// ------- metodos de los estados -------
	
	public void incorporarServicio(ItemCatalogo item) {
		items.add(item);
	}
	
	public void retirarServicio(ItemCatalogo item) {
		items.remove(item);
	}
	
	// ------- visitor y fecha -------
	
    @Override
    public void aceptar(ReporteVisitor visitor) { 
		visitor.visitarReserva(this); 
	}

	public LocalDate getFecha() { 
		return fecha; 
	}
	public void setFecha(LocalDate fecha) { 
		this.fecha = fecha; 
	}

	public boolean estaEnPeriodo(Cupo periodo) {
		return fecha != null && periodo.incluye(fecha);
	}

}
