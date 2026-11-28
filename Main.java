import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.Base64;

public class Main {
    private static final Scanner entrada = new Scanner(System.in);
    private static final List<Usuario> usuarios = new ArrayList<>();
    private static final List<Evento> eventos = new ArrayList<>();
    private static final List<Inscricao> inscricoes = new ArrayList<>();
    private static final String ARQUIVO = "events.data";
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[] CATEGORIAS = {"Tecnologia", "Educação", "Música", "Esporte", "Cultura", "Gastronomia", "Outros"};
    private static int idUsuario = 1, idEvento = 1, idInscricao = 1;

    public static void main(String[] args) {
        carregarDados();
        int opcao;
        do {
            System.out.println("\n================================\n ROLE-ON | SISTEMA DE EVENTOS\n Pouso Alegre - MG\n================================");
            System.out.println("1 - Cadastrar usuário\n2 - Cadastrar evento\n3 - Consultar eventos\n4 - Fazer inscrição\n5 - Minhas inscrições\n6 - Cancelar inscrição\n0 - Sair");
            opcao = lerNumero("Escolha uma opção: ");
            switch (opcao) {
                case 1: cadastrarUsuario(); break;
                case 2: cadastrarEvento(); break;
                case 3: consultarEventos(); break;
                case 4: fazerInscricao(); break;
                case 5: minhasInscricoes(); break;
                case 6: cancelarInscricao(); break;
                case 0: salvarDados(); System.out.println("Dados salvos. Até logo!"); break;
                default: System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void cadastrarUsuario() {
        System.out.println("\n--- CADASTRO DE USUÁRIO ---");
        String nome = lerObrigatorio("Nome: ");
        String email = lerObrigatorio("Email: ").toLowerCase(Locale.ROOT);
        String telefone = lerObrigatorio("Telefone: ");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) { System.out.println("Email inválido."); return; }
        if (usuarios.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email))) { System.out.println("Já existe usuário cadastrado com esse email."); return; }
        Usuario usuario = new Usuario(idUsuario++, nome, email, telefone);
        usuarios.add(usuario); salvarDados();
        System.out.println("Usuário cadastrado com sucesso. Código: " + usuario.getId());
    }

    private static void cadastrarEvento() {
        System.out.println("\n--- CADASTRO DE EVENTO ---");
        String nome = lerObrigatorio("Nome do evento: ");
        for (int i = 0; i < CATEGORIAS.length; i++) System.out.println((i + 1) + " - " + CATEGORIAS[i]);
        int cat = lerNumero("Categoria: ");
        if (cat < 1 || cat > CATEGORIAS.length) { System.out.println("Categoria inválida."); return; }
        System.out.println("1 - Presencial\n2 - Online");
        int tipo = lerNumero("Tipo: ");
        if (tipo != 1 && tipo != 2) { System.out.println("Tipo inválido."); return; }
        String endereco = lerObrigatorio(tipo == 1 ? "Endereço físico: " : "Link de acesso: ");
        LocalDateTime inicio = lerData("Início (dd/MM/yyyy HH:mm): ");
        if (inicio == null) return;
        LocalDateTime termino = lerData("Término (dd/MM/yyyy HH:mm): ");
        if (termino == null) return;
        if (!termino.isAfter(inicio)) { System.out.println("O término deve ser posterior ao início."); return; }
        String descricao = lerObrigatorio("Descrição: ");
        Evento evento = tipo == 1
                ? new EventoPresencial(idEvento++, nome, endereco, CATEGORIAS[cat - 1], inicio, termino, descricao)
                : new EventoOnline(idEvento++, nome, endereco, CATEGORIAS[cat - 1], inicio, termino, descricao);
        eventos.add(evento); salvarDados();
        System.out.println("Evento cadastrado com sucesso:"); evento.mostrarEvento();
    }

    private static void consultarEventos() {
        System.out.println("\n--- EVENTOS CADASTRADOS ---");
        if (eventos.isEmpty()) { System.out.println("Nenhum evento cadastrado."); return; }
        List<Evento> ordenados = new ArrayList<>(eventos);
        ordenados.sort(Comparator.comparing((Evento e) -> !e.getStatus().equals("Futuro")).thenComparing(Evento::getData));
        ordenados.forEach(e -> { e.mostrarEvento(); System.out.println("------------------------------"); });
    }

    private static void fazerInscricao() {
        int uId = lerNumero("Código do usuário: "), eId = lerNumero("Código do evento: ");
        Usuario usuario = buscarUsuario(uId); Evento evento = buscarEvento(eId);
        if (usuario == null) { System.out.println("Usuário não encontrado."); return; }
        if (evento == null) { System.out.println("Evento não encontrado."); return; }
        if (!evento.getStatus().equals("Futuro")) { System.out.println("Inscrições disponíveis somente antes do início do evento."); return; }
        if (inscricoes.stream().anyMatch(i -> i.getUsuario().getId() == uId && i.getEvento().getId() == eId && i.isConfirmada())) { System.out.println("Você já possui inscrição confirmada neste evento."); return; }
        inscricoes.add(new Inscricao(idInscricao++, usuario, evento)); salvarDados();
        System.out.println("Inscrição confirmada para: " + evento.getNome());
    }

    private static void minhasInscricoes() {
        int codigo = lerNumero("Código do usuário: "); Usuario usuario = buscarUsuario(codigo);
        if (usuario == null) { System.out.println("Usuário não encontrado."); return; }
        boolean encontrou = false;
        for (Inscricao i : inscricoes) if (i.getUsuario().getId() == codigo) {
            Evento e = i.getEvento(); encontrou = true;
            System.out.println("\nEvento: " + e.getNome() + "\nCategoria: " + e.getCategoria() + "\nData e horário: " + e.getData().format(FORMATO) + " até " + e.getTermino().format(FORMATO) + "\nEndereço/link: " + e.getEndereco() + "\nTipo: " + e.getTipo() + "\nSituação do evento: " + e.getStatus() + "\nSituação da inscrição: " + (i.isConfirmada() ? "Confirmada" : "Cancelada"));
        }
        if (!encontrou) System.out.println("Você ainda não possui inscrições.");
    }

    private static void cancelarInscricao() {
        int u = lerNumero("Código do usuário: "), e = lerNumero("Código do evento: ");
        for (Inscricao i : inscricoes) if (i.getUsuario().getId() == u && i.getEvento().getId() == e && i.isConfirmada()) {
            i.cancelar(); salvarDados(); System.out.println("Inscrição cancelada com sucesso."); return;
        }
        System.out.println("Inscrição confirmada não encontrada.");
    }

    private static LocalDateTime lerData(String mensagem) {
        String valor = lerObrigatorio(mensagem);
        try { return LocalDateTime.parse(valor, FORMATO); }
        catch (DateTimeParseException ex) { System.out.println("Data ou horário inválido. Use dd/MM/aaaa HH:mm."); return null; }
    }
    private static String lerObrigatorio(String mensagem) {
        while (true) { System.out.print(mensagem); String valor = entrada.nextLine().trim(); if (!valor.isEmpty()) return valor; System.out.println("Este campo é obrigatório."); }
    }
    private static int lerNumero(String mensagem) {
        while (true) { System.out.print(mensagem); try { return Integer.parseInt(entrada.nextLine().trim()); } catch (NumberFormatException ex) { System.out.println("Digite um número válido."); } }
    }
    private static Usuario buscarUsuario(int id) { return usuarios.stream().filter(u -> u.getId() == id).findFirst().orElse(null); }
    private static Evento buscarEvento(int id) { return eventos.stream().filter(e -> e.getId() == id).findFirst().orElse(null); }
    private static String codificar(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private static String decodificar(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
    private static File arquivoDados() {
        File local = new File(ARQUIVO);
        File raiz = new File("..", ARQUIVO);
        return !local.exists() && raiz.exists() ? raiz : local;
    }

    private static void salvarDados() {
        File destino = arquivoDados();
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            for (Usuario u : usuarios) out.println("U|" + u.getId() + "|" + codificar(u.getNome()) + "|" + codificar(u.getEmail()) + "|" + codificar(u.getTelefone()));
            for (Evento e : eventos) out.println("E|" + e.getId() + "|" + e.getTipo() + "|" + codificar(e.getNome()) + "|" + codificar(e.getEndereco()) + "|" + codificar(e.getCategoria()) + "|" + e.getData() + "|" + codificar(e.getDescricao()) + "|" + e.getTermino());
            for (Inscricao i : inscricoes) out.println("I|" + i.getId() + "|" + i.getUsuario().getId() + "|" + i.getEvento().getId() + "|" + i.isConfirmada());
            if (out.checkError()) System.out.println("Erro ao salvar events.data.");
        } catch (IOException ex) { System.out.println("Erro ao salvar events.data: " + ex.getMessage()); }
    }

    private static void carregarDados() {
        File arquivo = arquivoDados();
        if (!arquivo.exists()) { System.out.println("Arquivo events.data ainda não existe; será criado ao salvar os dados."); return; }
        List<String> linhas = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha; while ((linha = in.readLine()) != null) linhas.add(linha);
        } catch (IOException ex) { System.out.println("Não foi possível ler events.data: " + ex.getMessage()); return; }
        // Carrega usuários e eventos antes das inscrições, mesmo que registros estejam fora de ordem.
        for (int fase = 0; fase < 2; fase++) for (String linha : linhas) try {
            String[] d = linha.split("\\|", -1);
            if (fase == 0 && d[0].equals("U") && d.length == 5) {
                Usuario u = new Usuario(Integer.parseInt(d[1]), decodificar(d[2]), decodificar(d[3]), decodificar(d[4]));
                usuarios.add(u); idUsuario = Math.max(idUsuario, u.getId() + 1);
            } else if (fase == 1 && d[0].equals("E") && (d.length == 8 || d.length == 9)) {
                int id = Integer.parseInt(d[1]); String nome = decodificar(d[3]), endereco = decodificar(d[4]), categoria = decodificar(d[5]);
                LocalDateTime inicio = LocalDateTime.parse(d[6]), fim = d.length == 9 ? LocalDateTime.parse(d[8]) : LocalDateTime.parse(d[6]).plusHours(2);
                String descricao = decodificar(d[7]);
                Evento e = d[2].equals("Presencial") ? new EventoPresencial(id, nome, endereco, categoria, inicio, fim, descricao) : d[2].equals("Online") ? new EventoOnline(id, nome, endereco, categoria, inicio, fim, descricao) : null;
                if (e != null) { eventos.add(e); idEvento = Math.max(idEvento, id + 1); }
            }
        } catch (Exception ex) { System.out.println("Registro ignorado por estar inválido: " + linha); }
        for (String linha : linhas) try {
            String[] d = linha.split("\\|", -1);
            if (d[0].equals("I") && d.length == 5) {
                int id = Integer.parseInt(d[1]); Usuario u = buscarUsuario(Integer.parseInt(d[2])); Evento e = buscarEvento(Integer.parseInt(d[3]));
                if (u != null && e != null) { inscricoes.add(new Inscricao(id, u, e, Boolean.parseBoolean(d[4]))); idInscricao = Math.max(idInscricao, id + 1); }
                else System.out.println("Inscrição ignorada: usuário ou evento inexistente.");
            }
        } catch (Exception ex) { System.out.println("Inscrição inválida ignorada: " + linha); }
        System.out.println("Dados carregados: " + usuarios.size() + " usuário(s), " + eventos.size() + " evento(s), " + inscricoes.size() + " inscrição(ões).");
    }
}
