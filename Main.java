import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        MotorBD motor = new MotorBD();
        Interpretador interpretador = new Interpretador(motor);

        System.out.println("Mini-SGBD iniciado.");
        interpretador.mostrarAjuda();
        inicio_consola(teclado, interpretador);
        teclado.close();
    }

    private static void inicio_consola(Scanner teclado, Interpretador interpretador) {
        boolean ativo = true;
        while (ativo) {
            System.out.print("db> ");
            String comando = teclado.nextLine();
            
            if (comando.trim().equalsIgnoreCase("EXIT")) {
                ativo = false;
            } else {
                try {
                    interpretador.executar(comando);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
        }
        System.out.println("A encerrar...");
    }
}
