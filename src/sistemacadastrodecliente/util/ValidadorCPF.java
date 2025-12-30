
package sistemacadastrodecliente.util;

/**
 *
 * @author diomar.alexandrino
 */
public class ValidadorCPF {

    public static boolean validar(String cpf) {

        // Remove tudo que não for número
        cpf = cpf.replaceAll("[^0-9]", "");

        // Deve ter 11 dígitos
        if (cpf.length() != 11) {
            return false;
        }

        // CPFs inválidos conhecidos (todos dígitos iguais)
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        try {
            // Primeiro dígito verificador
            int soma = 0;
            for (int i = 0; i < 9; i++) {
                soma += (cpf.charAt(i) - '0') * (10 - i);
            }
            int resto = 11 - (soma % 11);
            char digito1 = (resto == 10 || resto == 11) ? '0' : (char) (resto + '0');

            // Segundo dígito verificador
            soma = 0;
            for (int i = 0; i < 10; i++) {
                soma += (cpf.charAt(i) - '0') * (11 - i);
            }
            resto = 11 - (soma % 11);
            char digito2 = (resto == 10 || resto == 11) ? '0' : (char) (resto + '0');

            // Verifica se os dígitos calculados são iguais aos informados
            return digito1 == cpf.charAt(9) && digito2 == cpf.charAt(10);

        } catch (Exception e) {
            return false;
        }
    }
}
