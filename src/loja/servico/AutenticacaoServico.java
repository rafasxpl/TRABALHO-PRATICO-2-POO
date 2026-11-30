
package loja.servico;

import loja.excecao.AutenticacaoException;
import loja.excecao.DadoInvalidoException;
import loja.excecao.LoginDuplicadoException;
import loja.excecao.PersistenciaException;
import loja.modelo.usuario.Administrador;
import loja.modelo.usuario.Cliente;
import loja.modelo.usuario.Usuario;
import loja.repositorio.RepositorioUsuarios;

public class AutenticacaoServico {

    private final RepositorioUsuarios repositorio;
    private final Sessao sessao;

    public AutenticacaoServico(
            RepositorioUsuarios repositorio,
            Sessao sessao) {
        this.repositorio = repositorio;
        this.sessao = sessao;
    }

    public Usuario login(String login, String senha)
            throws AutenticacaoException {

        Usuario usuario = repositorio.buscarPorLogin(login);

        if (usuario == null || !usuario.conferirSenha(senha)) {
            throw new AutenticacaoException(
                "Login ou senha inválidos"
            );
        }

        sessao.autenticar(usuario);
        return usuario;
    }

    public Cliente cadastrarCliente(
            String nome,
            String cpf,
            String email,
            String endereco,
            String login,
            String senha)
            throws LoginDuplicadoException,
                   DadoInvalidoException,
                   PersistenciaException {

        if (nome == null || nome.isBlank()
                || login == null || login.isBlank()
                || senha == null || senha.isBlank()) {

            throw new DadoInvalidoException(
                "Nome, login e senha são obrigatórios"
            );
        }

        if (repositorio.buscarPorLogin(login) != null) {
            throw new LoginDuplicadoException(
                "Já existe um usuário com o login '" + login + "'"
            );
        }

        int maiorId = 0;

        for (Usuario usuario : repositorio.listar()) {
            if (usuario.getId() > maiorId) {
                maiorId = usuario.getId();
            }
        }

        int novoId = maiorId + 1;

        Cliente cliente = new Cliente(
            novoId, nome, login, senha, cpf, email, endereco
        );

        repositorio.adicionar(cliente);
        repositorio.salvar();

        return cliente;
    }

    public Usuario getUsuarioAtual() {
        return sessao.getUsuarioAtual();
    }

    public boolean estaAutenticado() {
        return sessao.estaAutenticado();
    }

    public Cliente exigirCliente() {
        return sessao.exigirCliente();
    }

    public Administrador exigirAdministrador() {
        return sessao.exigirAdministrador();
    }

    public void logout() {
        sessao.encerrar();
    }
}
