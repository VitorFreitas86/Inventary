import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class NewUser extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtUsername, txtNome;
	private JComboBox<String> cbDep;
	private Utilizadores parentFrame; 
	
	public static void main(String[] args) {
		
	}

	//configura layout, labels, textfields e botoes
	public NewUser(Utilizadores parent) {
		//Identifica o frame parent para atulizar a tabela quando adicionado novo utilizador
	    this.parentFrame = parent; 
		setTitle("Adicionar Utilizador");
		setAlwaysOnTop(true);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 357, 209);
	   	setLocationRelativeTo(null); 
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNome = new JLabel("Nome");
		lblNome.setBounds(10, 28, 96, 14);
		contentPane.add(lblNome);
		
		JLabel lblUsername = new JLabel("Nome de utilizador");
		lblUsername.setBounds(10, 62, 111, 14);
		contentPane.add(lblUsername);
		
		JLabel lblDepartamento = new JLabel("Departamento");
		lblDepartamento.setBounds(10, 98, 96, 14);
		contentPane.add(lblDepartamento);
		
		txtUsername = new JTextField();
		txtUsername.setBounds(131, 59, 201, 20);
		contentPane.add(txtUsername);
		txtUsername.setColumns(10);
		
		txtNome = new JTextField();
		txtNome.setColumns(10);
		txtNome.setBounds(131, 25, 201, 20);
		contentPane.add(txtNome);
		
		cbDep = new JComboBox<>();
		cbDep.setBounds(131, 94, 201, 22);
		contentPane.add(cbDep);
		
		comboBoxDep(); //Função que irá popular a combobox de departamento
		
		JButton btnConfUser = new JButton("Confirmar");
		btnConfUser.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				addUserCsv();
			}
		});
		btnConfUser.setBounds(131, 130, 96, 23);
		contentPane.add(btnConfUser);
		
		JButton btnCancelUser = new JButton("Cancelar");
		btnCancelUser.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		btnCancelUser.setBounds(237, 130, 96, 23);
		contentPane.add(btnCancelUser);
		

		idUser(); //chama a função que adiciona um id à entrada
	}
	
	//Função que irá popular a combobox de departamento
	private void comboBoxDep() {
		try (BufferedReader reader = new BufferedReader(new FileReader(Constants.DEPARTAMENTOS_CSV))){//Ficheiro que estão guardados os departamentos
			
			String linha;
			reader.readLine();
			
			while ((linha = reader.readLine()) != null) {
				String[] divide = linha.split(";");
				
				if (divide.length > 1) {
                    String departamento = divide[1];  // A segunda coluna contém o nome do departamento                   
					// Adicionar o nome ao JComboBox
                    cbDep.addItem(departamento);
                }
			}
			
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Erro ao carregar informação.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	//Função que adiciona os utilizadores ao ficheiro csv
	private void addUserCsv() {
		String nome = txtNome.getText();
		String username = txtUsername.getText();
		Object departamento = cbDep.getSelectedItem();
		int id = ++Constants.ULTIMO_ID;
		String linha = id + ";" + nome + ";" + username + ";" + departamento + "\n";
		
		//Verifica se o campo Departamento está vazio, se for o caso apresenta mensagem
		if (nome.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Nome' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}if (username.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Username' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		//Tentará gravar o ficheiro, caso contrário mostra mensagem com erro
		try (FileWriter ficheiro = new FileWriter(Constants.UTILIZADORES_CSV, true)) {
			File csv = new File(Constants.UTILIZADORES_CSV);
			
			if(!csv.exists() || csv.length() == 0) {
				ficheiro.write("ID;Nome;NomedeUtilizador;Departamento\n");
			}
			
			ficheiro.write(linha);
			JOptionPane.showMessageDialog(this, "Utilizador " + username + " guardado com sucesso");
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao guardar os dados.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
		
		//Limpeza de campos
		txtNome.setText("");
		txtUsername.setText("");
		  parentFrame.recarregarTabela();  // Notificar o frame principal para atualizar a tabela
	        dispose();
	}
	
	//chama a função que adiciona um id à entrada
	private void idUser() {
		File ficheiro = new File(Constants.UTILIZADORES_CSV);
		if (!ficheiro.exists()) return;	//Começa do 0 se o ficheiro for novo
		
		//Irá verificar os IDs existentes no ficheiro, e caso não consiga irá mostrar mensagem de erro
		try (BufferedReader reader = new BufferedReader(new FileReader(ficheiro))){
			String linha;
			String ultimaLinha = null;
			
			while ((linha = reader.readLine()) != null) {
				ultimaLinha = linha;
			}
			
			if (ultimaLinha != null) {
				String[] divide = ultimaLinha.split(";");
				Constants.ULTIMO_ID = Integer.parseInt(divide[0]);
			}
			
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao verificar o último ID. O ficheiro pode estar corrompido.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
	}
		
}
