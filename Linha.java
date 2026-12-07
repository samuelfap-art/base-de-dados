import java.util.*;

public class Linha{
    private final Map<String,Object> dados; //faz mapeamento e guarda na variavel dados
    
    public Linha(Map<String,Object> dados){
        this.dados = Collections.unmodifiableMap(new HashMap<>(dados));
    }
    
    public Object obter_o_valor(String nome_da_coluna){
        return dados.get(nome_da_coluna);
    }
    
    public Map<String, Object> obter_dadoslinha(){
        return dados;
    }
    
    @Override
    public String toString(){
        return dados.toString();
    }
}
