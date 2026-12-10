import java.util.*;

public class Interpretador {
    private final MotorBD motor;
    private final Scanner scanner = new Scanner(System.in);

    public Interpretador(MotorBD motor) {
        this.motor = motor;
    }

    public void executar(String comando) {
        if (comando == null) return;
        String cmdLimpo = comando.trim().replaceAll(";$", "").trim();

        if (cmdLimpo.isEmpty()) return;

        String cmdUpper = cmdLimpo.toUpperCase();

        if (cmdUpper.startsWith("CREATE TABLE")) {
            processarCreateTable(cmdLimpo);
        } else if (cmdUpper.startsWith("INSERT INTO")) {
            processarInsert(cmdLimpo);
        } else if (cmdUpper.startsWith("SELECT")) {
            processarSelect(cmdLimpo);
        } else if (cmdUpper.startsWith("DROP TABLE")) {
            processarDropTable(cmdLimpo);
        } else if (cmdUpper.equals("SHOW TABLES")) {
            Set<String> tabelas = motor.lista_de_tabelas();
            System.out.println(tabelas.isEmpty() ? "Nenhuma tabela criada ainda." : "Tabelas: " + tabelas);
        } else if (cmdUpper.equals("ASSISTENTE")) {
            iniciarAssistente();
        } else if (cmdUpper.equals("HELP")) {
            mostrarAjuda();
        } else {
            System.out.println("Comando não reconhecido: '" + cmdLimpo + "'");
            System.out.println("Dica: Escreva 'HELP' para ver exemplos ou 'ASSISTENTE' para modo guiado.");
        }
    }

    public void mostrarAjuda() {
        System.out.println("""
                
                ================ GUIA RÁPIDO ================
                1. Criar tabela:
                   CREATE TABLE plantas (id INT PRIMARY KEY, nome STRING, pais STRING)
                   * Tipos válidos: INT, STRING, DOUBLE, BOOLEAN

                2. Inserir dados:
                   INSERT INTO plantas VALUES (1, 'Rosa', 'Portugal')
                   * Textos (STRING) levam aspas simples ('...')

                3. Ver dados:
                   SELECT * FROM plantas

                4. Outros comandos:
                   SHOW TABLES        -> Lista todas as tabelas
                   DROP TABLE plantas -> Apaga a tabela
                   ASSISTENTE         -> Cria tabelas/insere dados passo a passo
                   HELP               -> Mostra este guia
                   EXIT               -> Sai do programa
                =============================================
                """);
    }

    private void iniciarAssistente() {
        System.out.println("\n--- MODO ASSISTENTE ---");
        System.out.println("1 - Criar uma tabela nova");
        System.out.println("2 - Inserir dados numa tabela");
        System.out.print("Escolha uma opção (1 ou 2): ");
        String opcao = scanner.nextLine().trim();

        if (opcao.equals("1")) {
            System.out.print("Nome da tabela (ex: plantas): ");
            String nomeTabela = scanner.nextLine().trim();

            System.out.print("Quantas colunas vai ter? ");
            int qtd = Integer.parseInt(scanner.nextLine().trim());

            List<Coluna> colunas = new ArrayList<>();
            for (int i = 1; i <= qtd; i++) {
                System.out.print("Nome da coluna " + i + " (ex: nome): ");
                String nomeCol = scanner.nextLine().trim();

                System.out.print("Tipo da coluna '" + nomeCol + "' (INT, STRING, DOUBLE, BOOLEAN): ");
                DataType tipo = DataType.valueOf(scanner.nextLine().trim().toUpperCase());

                System.out.print("É chave primária? (s/n): ");
                boolean pk = scanner.nextLine().trim().equalsIgnoreCase("s");

                colunas.add(new Coluna(nomeCol, tipo, pk));
            }
            motor.criar_tabela(nomeTabela, colunas);
            System.out.println("Sucesso! Tabela '" + nomeTabela + "' criada.");

        } else if (opcao.equals("2")) {
            System.out.print("Nome da tabela onde quer inserir: ");
            String nomeTabela = scanner.nextLine().trim();
            Tabela tabela = motor.obter_tabela(nomeTabela);

            Map<String, Object> linha = new HashMap<>();
            for (Coluna col : tabela.obter_colunas()) {
                System.out.print("Valor para '" + col.nome() + "' (" + col.tipo() + "): ");
                String val = scanner.nextLine().trim();
                if (col.tipo() == DataType.STRING && !val.startsWith("'")) {
                    val = "'" + val + "'";
                }
                linha.put(col.nome(), converterValor(val, col.tipo()));
            }
            tabela.inserir(linha);
            System.out.println("Registo guardado com sucesso!");
        } else {
            System.out.println("Opção inválida. A sair do assistente.");
        }
    }
    private void processarCreateTable(String cmd) {
        int abreParenteses = cmd.indexOf('(');
        int fechaParenteses = cmd.lastIndexOf(')');

        if (abreParenteses == -1 || fechaParenteses == -1 || fechaParenteses < abreParenteses) {
            throw new IllegalArgumentException("""
                    Faltam os parênteses com as colunas!
                    Exemplo correto: CREATE TABLE plantas (nome STRING, pais STRING)""");
        }

        String cabecalhoCmd = cmd.substring(12, abreParenteses).trim();
        if (cabecalhoCmd.isEmpty()) {
            throw new IllegalArgumentException("Falta o nome da tabela. Exemplo: CREATE TABLE plantas (nome STRING)");
        }

        String corpoColunas = cmd.substring(abreParenteses + 1, fechaParenteses).trim();
        String[] definicoes = corpoColunas.split(",");
        List<Coluna> listaColunas = new ArrayList<>();

        for (String def : definicoes) {
            String[] partes = def.trim().split("\\s+");
            if (partes.length < 2) {
                throw new IllegalArgumentException("Falta indicar o tipo da coluna '" + partes[0] + "'.\n" +
                        "Exemplo: " + partes[0] + " STRING (Tipos: INT, STRING, DOUBLE, BOOLEAN)");
            }

            String nomeColuna = partes[0];
            DataType tipo;
            try {
                tipo = DataType.valueOf(partes[1].toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("O tipo '" + partes[1] + "' não existe. Use: INT, STRING, DOUBLE ou BOOLEAN.");
            }

            boolean isPrimaryKey = def.toUpperCase().contains("PRIMARY KEY");
            listaColunas.add(new Coluna(nomeColuna, tipo, isPrimaryKey));
        }

        motor.criar_tabela(cabecalhoCmd, listaColunas);
        System.out.println("Tabela '" + cabecalhoCmd + "' criada com sucesso!");
    }

    private void processarInsert(String cmd) {
        String cmdUpper = cmd.toUpperCase();
        int idxValues = cmdUpper.indexOf("VALUES");

        if (idxValues == -1) {
            throw new IllegalArgumentException("Falta a palavra VALUES.\nExemplo: INSERT INTO plantas VALUES ('Rosa', 'Portugal')");
        }

        String nomeTabela = cmd.substring(11, idxValues).trim();
        Tabela tabela = motor.obter_tabela(nomeTabela);

        int abreParenteses = cmd.indexOf('(', idxValues);
        int fechaParenteses = cmd.lastIndexOf(')');

        if (abreParenteses == -1 || fechaParenteses == -1) {
            throw new IllegalArgumentException("Os valores devem estar entre parênteses. Exemplo: VALUES ('Rosa', 'Portugal')");
        }

        String conteudoValores = cmd.substring(abreParenteses + 1, fechaParenteses);
        List<String> valoresBrutos = dividirValores(conteudoValores);
        List<Coluna> colunas = new ArrayList<>(tabela.obter_colunas());

        if (valoresBrutos.size() != colunas.size()) {
            throw new IllegalArgumentException("A tabela '" + nomeTabela + "' tem " + colunas.size() +
                    " colunas, mas escreveu " + valoresBrutos.size() + " valores.");
        }

        Map<String, Object> dadosLinha = new HashMap<>();
        for (int i = 0; i < colunas.size(); i++) {
            Coluna col = colunas.get(i);
            Object valorConvertido = converterValor(valoresBrutos.get(i), col.tipo());
            dadosLinha.put(col.nome(), valorConvertido);
        }

        tabela.inserir(dadosLinha);
        System.out.println("1 linha inserida em '" + tabela.obter_titulo() + "'.");
    }
    private void processarSelect(String cmd) {
        String[] partes = cmd.split("\\s+");
        if (partes.length < 4 || !partes[1].equals("*") || !partes[2].equalsIgnoreCase("FROM")) {
            throw new IllegalArgumentException("Sintaxe inválida. Use: SELECT * FROM nome_tabela");
        }

        String nomeTabela = partes[3];
        Tabela tabela = motor.obter_tabela(nomeTabela);
        List<Linha> linhas = tabela.selecionar_tudo();

        if (linhas.isEmpty()) {
            System.out.println("(Tabela '" + nomeTabela + "' está vazia)");
            return;
        }

        List<String> nomesColunas = new ArrayList<>();
        for (Coluna c : tabela.obter_colunas()) {
            nomesColunas.add(c.nome());
        }
        System.out.println("\n" + String.join(" | ", nomesColunas));
        System.out.println("-".repeat(nomesColunas.size() * 14));

        for (Linha linha : linhas) {
            List<String> valores = new ArrayList<>();
            for (String col : nomesColunas) {
                valores.add(String.valueOf(linha.obter_o_valor(col)));
            }
            System.out.println(String.join(" | ", valores));
        }
        System.out.println();
    }

    private void processarDropTable(String cmd) {
        String nomeTabela = cmd.substring(10).trim();
        motor.apagar_tabela(nomeTabela);
        System.out.println("Tabela '" + nomeTabela + "' apagada.");
    }

    private List<String> dividirValores(String texto) {
        List<String> resultado = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean dentroAspas = false;

        for (char c : texto.toCharArray()) {
            if (c == '\'') {
                dentroAspas = !dentroAspas;
                atual.append(c);
            } else if (c == ',' && !dentroAspas) {
                resultado.add(atual.toString().trim());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        resultado.add(atual.toString().trim());
        return resultado;
    }

    private Object converterValor(String valorStr, DataType tipo) {
        if (valorStr.equalsIgnoreCase("NULL")) return null;

        try {
            return switch (tipo) {
                case INT -> Integer.parseInt(valorStr);
                case DOUBLE -> Double.parseDouble(valorStr);
                case BOOLEAN -> {
                    if (!valorStr.equalsIgnoreCase("true") && !valorStr.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException();
                    }
                    yield Boolean.parseBoolean(valorStr);
                }
                case STRING -> {
                    if (valorStr.startsWith("'") && valorStr.endsWith("'") && valorStr.length() >= 2) {
                        yield valorStr.substring(1, valorStr.length() - 1);
                    }
                    throw new IllegalArgumentException("Strings devem estar entre aspas simples. Exemplo: 'Portugal'");
                }
            };
        } catch (IllegalArgumentException e) {
            if (e.getMessage() != null) throw e;
            throw new IllegalArgumentException("O valor '" + valorStr + "' não é válido para o tipo " + tipo + ".");
        }
    }
}
