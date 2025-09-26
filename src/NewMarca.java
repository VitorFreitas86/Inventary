
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.awt.event.ActionEvent;

public class NewMarca extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField txtMarca;
	private MarcaModelo parentFrame; 
	
	public static void main(String[] args) {
		
	}

	//Cria o frame e configura o laytou  adiciona os textfields, labels e botões
	public NewMarca(MarcaModelo parent){
		  this.parentFrame = parent; 
		setAlwaysOnTop(true);
		setTitle("Adicionar Marca");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 339, 147);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblMarca = new JLabel("Marca");
		lblMarca.setBounds(10, 26, 46, 14);
		contentPane.add(lblMarca);
		
		txtMarca = new JTextField();
		txtMarca.setBounds(66, 23, 190, 20);
		contentPane.add(txtMarca);
		txtMarca.setColumns(10);
		
		JButton btnAddMarca = new JButton("Confirmar");
		btnAddMarca.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				addMarcaCsv(); //Função que guarda a marca num ficheiro csv
			}
		});
		btnAddMarca.setBounds(41, 62, 117, 23);
		contentPane.add(btnAddMarca);
		
		JButton btnCancelMarca = new JButton("Cancelar");
		btnCancelMarca.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		btnCancelMarca.setBounds(168, 62, 117, 23);
		contentPane.add(btnCancelMarca);
		
		IdMarca(); //Função que efetua o incremento de id
	}
	
	//Adicionar marcas ao respetivo CSV
	private void addMarcaCsv() {		
		//Variável para a Marca
		String marca = txtMarca.getText();
		int id = ++ Constants.ULTIMO_ID;
		String linha = id + ";" + marca + "\n";
		
		//Verifica se o campo Departamento está vazio
		if (marca.isEmpty()) {
			JOptionPane.showMessageDialog(this, "O campo 'Marca' deve ser preenchido.", "Erro", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		//Tentará gravar o ficheiro, caso contrário mostra mensagem com erro
		try (FileWriter ficheiro = new FileWriter(Constants.MARCA_CSV, true)) { 
			File csv = new File(Constants.MARCA_CSV);
			
			if(!csv.exists() || csv.length() == 0) {
				ficheiro.write("ID;Marca\n");
			}
			
			ficheiro.write(linha);
			JOptionPane.showMessageDialog(this, "Marca " + marca + " guardada com sucesso");
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Erro ao guardar os dados.", "Erro", JOptionPane.ERROR_MESSAGE);
		}
		
		//Limpeza de campos
		txtMarca.setText("");
		 parentFrame.recarregarTabela();  // Notificar o frame principal para atualizar a tabela
	        dispose();
	}
	
	//Função que verifica os ids e efetua o respetivo incremento
	private void IdMarca() {
		File ficheiro = new File(Constants.MARCA_CSV);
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
