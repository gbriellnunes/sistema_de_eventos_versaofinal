
import java.time.LocalDateTime;

public class EventoOnline extends Evento {

    public EventoOnline(int id, String nome, String endereco,
                        String categoria, LocalDateTime data,
                        String descricao) {

        super(id, nome, endereco, categoria, data, descricao);
    }

    public EventoOnline(int id, String nome, String endereco, String categoria,
                        LocalDateTime data, LocalDateTime termino, String descricao) {
        super(id, nome, endereco, categoria, data, termino, descricao);
    }

    @Override
    public String getTipo() {
        return "Online";
    }

    @Override
    public void mostrarTipo() {
        System.out.println("Este evento será online.");
    }
}
