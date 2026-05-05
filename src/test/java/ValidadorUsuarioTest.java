import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ValidadorUsuario")
public class ValidadorUsuarioTest {

    private ValidadorUsuario validador;

    @BeforeEach
    void setUp() {
        validador = new ValidadorUsuario();
    }

    @Nested
    @DisplayName("validação de nome de usuário")
    class ValidacaoNomeUsuario {

        @Test
        @DisplayName("aceita os limites exatos: 3 e 20 caracteres")
        void testNomeUsuarioValidoNosLimites() {
            assertAll(
                    () -> assertTrue(validador.validarNomeUsuario("Ana"), "3 caracteres é o mínimo válido"),
                    () -> assertTrue(validador.validarNomeUsuario(textoComTamanho(20)), "20 caracteres é o máximo válido")
            );
        }

        @ParameterizedTest(name = "{0} caracteres => {1}")
        @CsvSource({
                "2, false",
                "3, true",
                "20, true",
                "21, false"
        })
        @DisplayName("documenta a fronteira matemática: 2 reprova, 3 aprova, 20 aprova, 21 reprova")
        void testNomeUsuarioNaRegiaoDeFronteira(int tamanho, boolean esperado) {
            assertEquals(esperado, validador.validarNomeUsuario(textoComTamanho(tamanho)));
        }

        @TestFactory
        @DisplayName("propriedade: qualquer tamanho entre 0 e 25 segue exatamente a regra 3 <= tamanho <= 20")
        List<DynamicTest> testNomeUsuarioPorPropriedadeDeTamanho() {
            return IntStream.rangeClosed(0, 25)
                    .mapToObj(tamanho -> DynamicTest.dynamicTest(
                            "tamanho " + tamanho,
                            () -> assertEquals(
                                    tamanho >= 3 && tamanho <= 20,
                                    validador.validarNomeUsuario(textoComTamanho(tamanho))
                            )
                    ))
                    .toList();
        }

        @ParameterizedTest(name = "nome válido: \"{0}\"")
        @ValueSource(strings = {"usuario", "usuarioValido123", "MariaSilva", "abc"})
        @DisplayName("aceita nomes dentro da faixa permitida")
        void testNomeUsuarioValido(String nome) {
            assertTrue(validador.validarNomeUsuario(nome));
        }

        @ParameterizedTest(name = "nome inválido por tamanho mínimo: {0}")
        @NullAndEmptySource
        @ValueSource(strings = {"a", "ab"})
        @DisplayName("rejeita nome nulo, vazio ou curto demais")
        void testNomeUsuarioMuitoCurtoOuNulo(String nome) {
            assertFalse(validador.validarNomeUsuario(nome));
        }

        @Test
        @DisplayName("rejeita exatamente 21 caracteres, provando a fronteira superior")
        void testNomeUsuarioMuitoLongo() {
            assertFalse(validador.validarNomeUsuario(textoComTamanho(21)));
        }
    }

    @Nested
    @DisplayName("validação de email")
    class ValidacaoEmail {

        @ParameterizedTest(name = "email válido: {0}")
        @ValueSource(strings = {
                "usuario@email.com",
                "nome.sobrenome@dominio.com.br",
                "usuario-123@sub.dominio.org",
                "usuario_teste@dominio.net"
        })
        @DisplayName("aceita formatos compatíveis com a expressão regular do enunciado")
        void testEmailValido(String email) {
            assertTrue(validador.validarEmail(email));
        }

        @ParameterizedTest(name = "email inválido: \"{0}\" - motivo: {1}")
        @CsvSource({
                "usuario.email.com, sem arroba",
                "usuario@, sem dominio",
                "usuario@dominio, sem ponto no dominio",
                "usuario@dominio.c, TLD com apenas um caractere",
                "usuario@dominio.123, TLD numerico",
                "@dominio.com, sem parte local"
        })
        @DisplayName("rejeita formatos quebrados mostrando o motivo")
        void testEmailInvalido(String email, String motivo) {
            assertFalse(validador.validarEmail(email), motivo);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("rejeita email nulo ou vazio")
        void testEmailNuloOuVazio(String email) {
            assertFalse(validador.validarEmail(email));
        }
    }

    @Nested
    @DisplayName("validação de senha")
    class ValidacaoSenha {

        @ParameterizedTest(name = "senha válida: {0}")
        @ValueSource(strings = {"Senha123", "abc12345", "1Password", "Teste2026"})
        @DisplayName("aceita senhas com pelo menos 8 caracteres, letras e números")
        void testSenhaValidaComLetrasENumeros(String senha) {
            assertTrue(validador.validarSenha(senha));
        }

        @Test
        @DisplayName("aceita exatamente 8 caracteres quando há letra e número")
        void testSenhaValidaNoLimiteMinimo() {
            assertTrue(validador.validarSenha("Abc12345"));
        }

        @ParameterizedTest(name = "{2}: \"{0}\" => {1}")
        @CsvSource({
                "Abc12345, true, tamanho mínimo + letra + número",
                "Abc1234, false, falta um caractere mesmo tendo letra e número",
                "abcdefgh, false, tamanho suficiente mas nenhum número",
                "12345678, false, tamanho suficiente mas nenhuma letra",
                "abc12345, true, letras minúsculas e números são suficientes",
                "A1234567, true, uma única letra já satisfaz a regra de letra"
        })
        @DisplayName("tabela de decisão da senha: tamanho, presença de letra e presença de número")
        void testSenhaComoTabelaDeDecisao(String senha, boolean esperado, String motivo) {
            assertEquals(esperado, validador.validarSenha(senha), motivo);
        }

        @ParameterizedTest(name = "senha inválida: \"{0}\" - motivo: {1}")
        @CsvSource({
                "Abc123, curta demais mesmo contendo letras e numeros",
                "SenhaValida, sem numeros",
                "12345678, sem letras",
                "ABCDEFGH, sem numeros",
                "00000000, sem letras"
        })
        @DisplayName("rejeita senhas que violam uma regra específica")
        void testSenhaInvalida(String senha, String motivo) {
            assertFalse(validador.validarSenha(senha), motivo);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("rejeita senha nula ou vazia")
        void testSenhaNulaOuVazia(String senha) {
            assertFalse(validador.validarSenha(senha));
        }
    }

    private static String textoComTamanho(int tamanho) {
        return "a".repeat(tamanho);
    }
}
