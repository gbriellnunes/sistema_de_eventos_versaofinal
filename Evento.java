
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Evento {

    protected int id;
    protected String nome;
    private String endereco;
    private String categoria;
    private LocalDateTime data;
    private LocalDateTime termino;
    private String descricao;

    public Evento(int id, String nome, String endereco,
                  String categoria, LocalDateTime data,
                  String descricao) {
        this(id, nome, endereco, categoria, data, data.plusHours(2), descricao);
    }

    public Evento(int id, String nome, String endereco, String categoria,
                  LocalDateTime data, LocalDateTime termino, String descricao) {

        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.data = data;
        this.termino = termino;
        this.descricao = descricao;
    }

    public abstract String getTipo();

    public abstract void mostrarTipo();

    public String getStatus() {

        LocalDateTime agora = LocalDateTime.now();
        if (agora.isBefore(data)) return "Futuro";
        if (agora.isBefore(termino)) return "Acontecendo";
        return "Encerrado";
    }

    public void mostrarEvento() {

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        System.out.println("\nCódigo: " + id);
        System.out.println("Nome: " + nome);
        System.out.println("Endereço: " + endereco);
        System.out.println("Categoria: " + categoria);
        System.out.println("Data: " + data.format(formato));
        System.out.println("Término: " + termino.format(formato));
        System.out.println("Descrição: " + descricao);
        System.out.println("Tipo: " + getTipo());
        System.out.println("Status: " + getStatus());
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public LocalDateTime getData() {
        return data;
    }

    public LocalDateTime getTermino() { return termino; }
    public String getEndereco() { return endereco; }
    public String getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
}
