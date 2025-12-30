package sistemacadastrodecliente.view;

import com.toedter.calendar.JDateChooser;
import sistemacadastrodecliente.dao.ClienteDAO;
import sistemacadastrodecliente.model.Cliente;
import sistemacadastrodecliente.model.enums.UF;
import sistemacadastrodecliente.util.ValidadorCPF;
import sistemacadastrodecliente.util.ValidadorCEP;
import sistemacadastrodecliente.util.ValidarIdade;
import sistemacadastrodecliente.view.temas.Tema;
import sistemacadastrodecliente.view.temas.TemaEnum;
import sistemacadastrodecliente.util.CampoDataComCalendario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import javax.swing.text.DefaultFormatterFactory;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class TelaCadastroCliente extends JFrame {

    private JComboBox<TemaEnum> cbTema;
    private TemaEnum temaSelecionado = TemaEnum.CLARO;

    private JTextField txtNome, txtEmail, txtEndereco, txtNumero, txtCidade;
    private JFormattedTextField txtCPF, txtTelefone, txtCEP;
    private CampoDataComCalendario campoDataNascimento;
    private JComboBox<UF> cbEstado;
    private JTextArea txtObservacao;
    private JTable tabelaClientes;
    private DefaultTableModel modelTabela;

    private int idSelecionado = -1;
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public TelaCadastroCliente() {
        setTitle("Cadastro de Cliente");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ===== PAINEL TOPO - TEMA =====
        JPanel painelTopo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelTopo.add(new JLabel("Tema:"));
        cbTema = new JComboBox<>(TemaEnum.values());
        cbTema.setSelectedItem(temaSelecionado);
        cbTema.addActionListener(e -> {
            temaSelecionado = (TemaEnum) cbTema.getSelectedItem();
            aplicarTemaSelecionado();
        });
        painelTopo.add(cbTema);
        add(painelTopo, BorderLayout.NORTH);

        // ===== FORMULÁRIO E ABA DE OBSERVAÇÃO =====
        JPanel painelFormulario = criarPainelCliente();

        txtObservacao = new JTextArea(8, 50);
        JScrollPane scrollObs = new JScrollPane(txtObservacao);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cliente", painelFormulario);
        abas.addTab("Observação", scrollObs);

        // ===== BOTÕES =====
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSalvar = new JButton("Salvar", new ImageIcon("src/sistemacadastrodecliente/view/icons/salvar.png"));
        JButton btnEditar = new JButton("Editar", new ImageIcon("src/sistemacadastrodecliente/view/icons/editar.png"));
        JButton btnExcluir = new JButton("Excluir", new ImageIcon("src/sistemacadastrodecliente/view/icons/excluir.png"));
        JButton btnLimpar = new JButton("Limpar", new ImageIcon("src/sistemacadastrodecliente/view/icons/limpar.png"));

        btnSalvar.addActionListener((ActionEvent e) -> salvarCliente());
        btnEditar.addActionListener((ActionEvent e) -> editarCliente());
        btnExcluir.addActionListener((ActionEvent e) -> excluirCliente());
        btnLimpar.addActionListener((ActionEvent e) -> limparCampos());

        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnLimpar);

        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.add(abas, BorderLayout.CENTER);
        painelCentral.add(painelBotoes, BorderLayout.SOUTH);

        add(painelCentral, BorderLayout.CENTER);

        // ===== TABELA =====
        modelTabela = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Telefone", "Cidade"}, 0);
        tabelaClientes = new JTable(modelTabela);
        tabelaClientes.removeColumn(tabelaClientes.getColumnModel().getColumn(0));
        tabelaClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelaClientes.getSelectedRow() != -1) {
                carregarCamposSelecionados();
            }
        });
        JScrollPane scrollTabela = new JScrollPane(tabelaClientes);
        scrollTabela.setPreferredSize(new Dimension(1100, 250));
        add(scrollTabela, BorderLayout.SOUTH);

        carregarTabela();
        adicionarValidacoesDinamicas();
        aplicarTemaSelecionado();

        setVisible(true);
    }

    private JPanel criarPainelCliente() {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Nome
        c.gridx = 0; c.gridy = 0;
        painel.add(new JLabel("Nome:"), c);
        c.gridx = 1; c.gridwidth = 3;
        txtNome = new JTextField(30);
        painel.add(txtNome, c);

        // CPF
        c.gridx = 0; c.gridy = 1; c.gridwidth = 1;
        painel.add(new JLabel("CPF:"), c);
        c.gridx = 1;
        txtCPF = new JFormattedTextField(createMask("###.###.###-##"));
        painel.add(txtCPF, c);

        // Data Nascimento
        c.gridx = 2;
        painel.add(new JLabel("Data Nasc:"), c);
        c.gridx = 3;
        campoDataNascimento = new CampoDataComCalendario();
        painel.add(campoDataNascimento, c);

        // Email
        c.gridx = 0; c.gridy = 2; c.gridwidth = 3;
        painel.add(new JLabel("E-mail:"), c);
        c.gridx = 1;
        txtEmail = new JTextField(30);
        painel.add(txtEmail, c);

        // Telefone
        c.gridx = 0; c.gridy = 3; c.gridwidth = 1;
        painel.add(new JLabel("Telefone:"), c);
        c.gridx = 1;
        txtTelefone = new JFormattedTextField(createMask("(##) #####-####"));
        painel.add(txtTelefone, c);

        // CEP
        c.gridx = 0; c.gridy = 4;
        painel.add(new JLabel("CEP:"), c);
        c.gridx = 1;
        txtCEP = new JFormattedTextField(createMask("#####-###"));
        painel.add(txtCEP, c);

        // Endereço
        c.gridx = 2;
        painel.add(new JLabel("Endereço:"), c);
        c.gridx = 3;
        txtEndereco = new JTextField(30); // maior
        painel.add(txtEndereco, c);

        // Nº
        c.gridx = 0; c.gridy = 5;
        painel.add(new JLabel("Nº:"), c);
        c.gridx = 1;
        txtNumero = new JTextField(10);
        painel.add(txtNumero, c);

        // Cidade
        c.gridx = 2;
        painel.add(new JLabel("Cidade:"), c);
        c.gridx = 3;
        txtCidade = new JTextField(20); // maior
        painel.add(txtCidade, c);

        // Estado
        c.gridx = 0; c.gridy = 6;
        painel.add(new JLabel("Estado:"), c);
        c.gridx = 1;
        cbEstado = new JComboBox<>(UF.values());
        cbEstado.setSelectedItem(UF.SELECIONE);
        painel.add(cbEstado, c);

        return painel;
    }

    private MaskFormatter createMask(String mask) {
        try {
            MaskFormatter mf = new MaskFormatter(mask);
            mf.setPlaceholderCharacter('_');
            return mf;
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void aplicarTemaSelecionado() {
        Tema.aplicarTema(getContentPane(), temaSelecionado);

        if (tabelaClientes != null) {
            tabelaClientes.setBackground(temaSelecionado.getBackground());
            tabelaClientes.setForeground(temaSelecionado.getForeground());
            tabelaClientes.getTableHeader().setBackground(temaSelecionado.getBackground().darker());
            tabelaClientes.getTableHeader().setForeground(temaSelecionado.getForeground());
        }

        if (campoDataNascimento != null) {
            campoDataNascimento.aplicarTema(temaSelecionado);
        }
    }

    private Cliente getClienteFromFields() {
        String nome = txtNome.getText().trim();
        String cpf = txtCPF.getText().replaceAll("[^0-9]", "");
        LocalDate dataNascimento = campoDataNascimento.getDate();
        String email = txtEmail.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String endereco = txtEndereco.getText().trim();
        String numero = txtNumero.getText().trim();
        String cidade = txtCidade.getText().trim();
        UF estado = (UF) cbEstado.getSelectedItem();
        String cep = txtCEP.getText().replace("-", "").trim();
        String observacao = txtObservacao.getText().trim();

        boolean valido = true;

        if (nome.isEmpty()) { txtNome.setBorder(BorderFactory.createLineBorder(Color.RED)); valido = false; }
        else { txtNome.setBorder(BorderFactory.createLineBorder(Color.GREEN)); }

        if (!ValidadorCPF.validar(cpf)) { txtCPF.setBorder(BorderFactory.createLineBorder(Color.RED)); valido = false; }
        else { txtCPF.setBorder(BorderFactory.createLineBorder(Color.GREEN)); }

        if (dataNascimento == null || !ValidarIdade.validarIdadeMinima(dataNascimento)) { campoDataNascimento.setBorder(BorderFactory.createLineBorder(Color.RED)); valido = false; }
        else { campoDataNascimento.setBorder(BorderFactory.createLineBorder(Color.GREEN)); }

        if (!ValidadorCEP.validar(cep)) { txtCEP.setBorder(BorderFactory.createLineBorder(Color.RED)); valido = false; }
        else { txtCEP.setBorder(BorderFactory.createLineBorder(Color.GREEN)); }

        if (estado == UF.SELECIONE) { cbEstado.setBorder(BorderFactory.createLineBorder(Color.RED)); valido = false; }
        else { cbEstado.setBorder(BorderFactory.createLineBorder(Color.GREEN)); }

        if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) { txtEmail.setBorder(BorderFactory.createLineBorder(Color.RED)); valido = false; }
        else { txtEmail.setBorder(BorderFactory.createLineBorder(Color.GREEN)); }

        if (!valido) {
            JOptionPane.showMessageDialog(this, "Preencha corretamente os campos destacados em vermelho.");
            return null;
        }

        Cliente c = new Cliente();
        c.setNome(nome); c.setCpf(cpf); c.setDataNascimento(dataNascimento);
        c.setEmail(email); c.setTelefone(telefone); c.setEndereco(endereco);
        c.setNumero(numero); c.setCidade(cidade); c.setUf(estado.getSigla());
        c.setCep(cep); c.setObservacao(observacao);
        return c;
    }

    private void salvarCliente() {
        Cliente c = getClienteFromFields();
        if (c == null) return;
        clienteDAO.cadastrar(c);
        carregarTabela();
        limparCampos();
    }

    private void editarCliente() {
        if (idSelecionado == -1) { JOptionPane.showMessageDialog(this, "Selecione um cliente para editar."); return; }
        Cliente c = getClienteFromFields();
        if (c == null) return;
        c.setId(idSelecionado);
        clienteDAO.atualizar(c);
        carregarTabela();
        limparCampos();
    }

    private void excluirCliente() {
        if (idSelecionado == -1) { JOptionPane.showMessageDialog(this, "Selecione um cliente para excluir."); return; }
        int confirm = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir o cliente?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        clienteDAO.excluir(idSelecionado);
        carregarTabela();
        limparCampos();
    }

    private void carregarTabela() {
        modelTabela.setRowCount(0);
        List<Cliente> clientes = clienteDAO.listar();
        for (Cliente c : clientes) {
            modelTabela.addRow(new Object[]{c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getCidade()});
        }
    }

    private void carregarCamposSelecionados() {
        int linha = tabelaClientes.getSelectedRow();
        if (linha == -1) return;
        idSelecionado = (int) modelTabela.getValueAt(linha, 0);
        Cliente c = clienteDAO.buscarPorCpf((String) modelTabela.getValueAt(linha, 2));
        if (c == null) return;

        txtNome.setText(c.getNome());
        txtCPF.setText(c.getCpf());
        campoDataNascimento.setDate(c.getDataNascimento());
        txtEmail.setText(c.getEmail());
        txtTelefone.setText(c.getTelefone());
        txtCEP.setText(c.getCep());
        txtEndereco.setText(c.getEndereco());
        txtNumero.setText(c.getNumero());
        txtCidade.setText(c.getCidade());
        cbEstado.setSelectedItem(UF.valueOf(c.getUf()));
        txtObservacao.setText(c.getObservacao());
    }

    private void limparCampos() {
        idSelecionado = -1;
        txtNome.setText(""); txtNome.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        txtCPF.setText(""); txtCPF.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        campoDataNascimento.setDate(null); campoDataNascimento.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        txtEmail.setText(""); txtTelefone.setText(""); txtCEP.setText(""); txtCEP.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        txtEndereco.setText(""); txtNumero.setText(""); txtCidade.setText("");
        cbEstado.setSelectedItem(UF.SELECIONE); cbEstado.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        txtObservacao.setText(""); tabelaClientes.clearSelection();
    }

    private void adicionarValidacoesDinamicas() {
        txtNome.getDocument().addDocumentListener(SimpleDocumentListener.of(() -> {
            txtNome.setBorder(BorderFactory.createLineBorder(txtNome.getText().trim().isEmpty() ? Color.RED : Color.GREEN));
        }));

        txtCPF.getDocument().addDocumentListener(SimpleDocumentListener.of(() -> {
            String cpf = txtCPF.getText().replaceAll("[^0-9]", "");
            txtCPF.setBorder(BorderFactory.createLineBorder(ValidadorCPF.validar(cpf) ? Color.GREEN : Color.RED));
        }));

        txtCEP.getDocument().addDocumentListener(SimpleDocumentListener.of(() -> {
            txtCEP.setBorder(BorderFactory.createLineBorder(ValidadorCEP.validar(txtCEP.getText()) ? Color.GREEN : Color.RED));
        }));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TelaCadastroCliente::new);
    }
}
