import java.util.*;

public class Interpretador{
    private final MotorBD motor;
    
    public Interpretador (MotorBD motor){
        this.motor = motor;
    }
    
    public void executar(String, comando){
        String cmd_limpo = comando.trim();
        
        if(cmd_limpo.isEmpty()) return;
    }
}
