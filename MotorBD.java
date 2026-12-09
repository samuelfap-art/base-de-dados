import java.util.*;

public class MotorBD{
    private final Map<String,Tabela> arquivo_tabelas = new HashMap<>();
    
    public void criar_tabela(String titulo_tabela, List<Coluna> lista_colunas){
        String chave_titulo_tabela = titulo_tabela.toLowerCase();
        
        if (arquivo_tabelas.containsKey(chave_titulo_tabela)){
            throw new IllegalArgumentException("Erro: A tabela '" + titulo_tabela +
            "' já existe.");
        }
        
        Tabela nova_tabela = new Tabela(titulo_tabela, lista_colunas);
        arquivo_tabelas.put(chave_titulo_tabela, nova_tabela);
    }
    
    public Tabela obter_tabela(String titulo_tabela){
        Tabela tabela_encontrada = arquivo_tabelas.get(titulo_tabela.toLowerCase());
        
        if(tabela_encontrada==null){
            throw new IllegalArgumentException("Erro: A tabela '" + titulo_tabela + 
            "' não existe.");
        }
        
        return tabela_encontrada;
    }
    
    public void apagar_tabela(String titulo_tabela){
        String chave_titulo_tabela = titulo_tabela.toLowerCase();
        
        if (!arquivo_tabelas.containsKey(chave_titulo_tabela)){
            throw new IllegalArgumentException("Erro: A tabela '" + titulo_tabela + "' não existe.");
        }
        
        arquivo_tabelas.remove(chave_titulo_tabela);
    }
    
    public Set<String> lista_de_tabelas(){
        return Collections.unmodifiableSet(arquivo_tabelas.keySet());
    }
}
