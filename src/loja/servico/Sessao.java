package loja.servico;

import loja.modelo.usuario.Administrador;
import loja.modelo.usuario.Cliente;
import loja.modelo.usuario.Usuario;


public class Sessao {

    private Usuario usuarioAtual;

    public void autenticar(Usuario usuario) {
        this.usuarioAtual = usuario;
    }

    public void encerrar() {
        this.usuarioAtual = null;
    }

    public Usuario getUsuarioAtual() {
        return usuarioAtual;
    }

    public boolean estaAutenticado() {
        return usuarioAtual != null;
    }

    public Cliente exigirCliente() {
        if (!(usuarioAtual instanceof Cliente)) {
            throw new IllegalStateException("Nenhum cliente autenticado");
        }
        return (Cliente) usuarioAtual;
    }

    public Administrador exigirAdministrador() {
        if (!(usuarioAtual instanceof Administrador)) {
            throw new IllegalStateException("Nenhum administrador autenticado");
        }
        return (Administrador) usuarioAtual;
    }
}
