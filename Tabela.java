import java.util.*;

public class Tabela {
    private final String titulo_tabela;
    private final Map<String, Coluna> cabecalho = new LinkedHashMap<>();
    private final List<Linha> corpo = new ArrayList<>();
    
    
    
    
    public Tabela(String titulo_tabela, List<Coluna> lista_colunas) {   //define as colunas
        this.titulo_tabela = titulo_tabela;
        
        for (Coluna campo : lista_colunas) {
            if (cabecalho.containsKey(campo.nome())) {
                throw new IllegalArgumentException("Coluna duplicada: " + campo.nome());
            }
            cabecalho.put(campo.nome(), campo);
        }
    }
    
    
    
    public void inserir(Map<String, Object> dados_recebidos){  //valida os dados recebidos
        Map<String, Object> dados_validados = new HashMap<>();
        
        for (Coluna campo : cabecalho.values()){
            Object valor_atual = dados_recebidos.get(campo.nome());
            
            if (!campo.tipo().isValid(valor_atual)){
                throw new IllegalArgumentException("Tipo inválido na coluna '" + campo.nome() + "'. Esperado: " +
                campo.tipo());
            }
            dados_validados.put(campo.nome(), valor_atual);
        }
        corpo.add(new Linha (dados_validados));
    }
    
    
    
    public List<Linha> selecionar_tudo(){    //selecionar
        return Collections.unmodifiableList(corpo);
    }
    
    
    public String obter_titulo(){
        return titulo_tabela;
    }
    
    public Collection<Coluna> obter_colunas(){
        return Collections.unmodifiableCollection(cabecalho.values());
    }
}
