package loja.visao.comum;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import loja.excecao.AutenticacaoException;
import loja.modelo.usuario.Administrador;
import loja.modelo.usuario.Cliente;
import loja.modelo.usuario.Usuario;
import loja.servico.AutenticacaoServico;
import loja.servico.PedidoServico;
import loja.servico.ProdutoServico;
import loja.visao.cliente.TelaPrincipalCliente;


public class TelaLogin extends TelaBase {

    private final AutenticacaoServico autenticacaoServico;
    private final ProdutoServico produtoServico;
    private final PedidoServico pedidoServico;

    private JTextField campoLogin;
    private JPasswordField campoSenha;

    public TelaLogin(AutenticacaoServico autenticacaoServico, ProdutoServico produtoServico,
                      PedidoServico pedidoServico) {
        super("Loja Virtual - Login", 360, 230);
        this.autenticacaoServico = autenticacaoServico;
        this.produtoServico = produtoServico;
        this.pedidoServico = pedidoServico;
        inicializar();
    }

    @Override
    protected void montarComponentes() {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        campoLogin = new JTextField(15);
        campoSenha = new JPasswordField(15);

        c.gridx = 0;
        c.gridy = 0;
        painel.add(new JLabel("Login:"), c);
        c.gridx = 1;
        painel.add(campoLogin, c);
        c.gridx = 0;
        c.gridy = 1;
        painel.add(new JLabel("Senha:"), c);
        c.gridx = 1;
        painel.add(campoSenha, c);

        JButton botaoEntrar = new JButton("Entrar");
        botaoEntrar.addActionListener(e -> autenticar());

        JButton botaoCadastrar = new JButton("Criar conta de cliente");
        botaoCadastrar.addActionListener(e -> abrirCadastro());

        JPanel painelBotoes = new JPanel(new FlowLayout());
        painelBotoes.add(botaoEntrar);
        painelBotoes.add(botaoCadastrar);

        add(painel, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(botaoEntrar);
    }

    private void autenticar() {
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());
        try {
            Usuario usuario = autenticacaoServico.login(login, senha);

            if (usuario instanceof Cliente) {
                Cliente cliente = (Cliente) usuario;
                TelaPrincipalCliente telaCliente = new TelaPrincipalCliente(
                        cliente, produtoServico, pedidoServico);
                telaCliente.setVisible(true);
                dispose();
            } else if (usuario instanceof Administrador) {
                mostrarAviso("Login de administrador reconhecido (perfil ADMIN).\n"
                        + "A tela do administrador será aberta aqui quando o Membro 5 "
                        + "entregar a TelaPrincipalAdmin.");
            }
        } catch (AutenticacaoException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void abrirCadastro() {
        TelaCadastroCliente telaCadastro = new TelaCadastroCliente(autenticacaoServico);
        telaCadastro.setVisible(true);
    }
}
