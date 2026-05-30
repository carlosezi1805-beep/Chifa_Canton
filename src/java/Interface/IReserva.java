package Interface;

import Model.EstadoReserva;
import Model.Reserva;
import java.util.List;

public interface IReserva {

    public List<Reserva> lista();
    public List<Reserva> listaPorEstado(EstadoReserva estado);
    public boolean insert(Reserva r);
    public boolean update(Reserva r);
    public Reserva searchById(int id);
    public boolean cambiarEstado(int id, EstadoReserva estado);
    public boolean delete(int id);
    
}
