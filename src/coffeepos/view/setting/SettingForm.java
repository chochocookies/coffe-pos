package coffeepos.view.setting;

import coffeepos.controller.SettingController;
import coffeepos.entity.Setting;
import coffeepos.utils.AppConstants;
import coffeepos.utils.ImageHelper;
import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class SettingForm extends JFrame {
    private final SettingController controller = new SettingController();
    private int settingId;
    private JTextField txtNamaCafe, txtTelepon, txtLogo, txtPrinter, txtPajak;
    private JTextArea txtAlamat;
    private JComboBox<String> cmbTema;
    private JLabel lblLogoPreview, lblStatus;

    public SettingForm() { initComponents(); loadData(); setLocationRelativeTo(null); }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("CoffeePOS - Pengaturan");
        setSize(760, 620);
        JPanel root = new JPanel(new BorderLayout(22, 18)); root.setBackground(AppConstants.BACKGROUND); root.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));
        JPanel header = new JPanel(new BorderLayout(14, 4)); header.setOpaque(false);
        JLabel title = new JLabel("Pengaturan Cafe"); title.setFont(new Font("Segoe UI", Font.BOLD, 28)); title.setForeground(AppConstants.PRIMARY);
        JLabel sub = new JLabel("Kelola identitas cafe, printer, dan pajak transaksi"); sub.setForeground(AppConstants.BUTTON);
        JPanel titleBox = new JPanel(); titleBox.setOpaque(false); titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS)); titleBox.add(title); titleBox.add(sub);
        lblLogoPreview = new JLabel(); lblLogoPreview.setPreferredSize(new Dimension(64,64)); lblLogoPreview.setHorizontalAlignment(SwingConstants.CENTER); ImageIcon logo=ImageHelper.loadIcon(AppConstants.LOGO_PATH+"logo_64.png"); if(logo!=null)lblLogoPreview.setIcon(logo);
        header.add(lblLogoPreview, BorderLayout.WEST); header.add(titleBox, BorderLayout.CENTER); root.add(header, BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout()); form.setBackground(AppConstants.WHITE); form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(AppConstants.SECONDARY), BorderFactory.createEmptyBorder(24,26,24,26)));
        GridBagConstraints g = new GridBagConstraints(); g.insets=new Insets(7,8,7,8); g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1;
        txtNamaCafe=field(form,g,0,"Nama Cafe *",false); txtAlamat=area(form,g,1,"Alamat"); txtTelepon=field(form,g,2,"Telepon",false); txtLogo=field(form,g,3,"Logo",false); txtPrinter=field(form,g,4,"Printer",false); txtPajak=field(form,g,5,"Pajak (%)",false);
        g.gridx=0;g.gridy=6;form.add(new JLabel("Tema"),g); cmbTema=new JComboBox<>(new String[]{"Modern Coffee","Classic Coffee","Minimal Light"});g.gridx=1;form.add(cmbTema,g);
        JButton browse=new JButton("Pilih Logo..."); coffeepos.utils.UIStyler.secondary(browse); g.gridx=2;g.gridy=3;g.weightx=0;form.add(browse,g); browse.addActionListener(e->chooseLogo());
        root.add(form,BorderLayout.CENTER);
        JPanel footer=new JPanel(new BorderLayout());footer.setOpaque(false);lblStatus=new JLabel(" ");lblStatus.setForeground(AppConstants.SUCCESS);footer.add(lblStatus,BorderLayout.WEST);JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));actions.setOpaque(false);JButton save=new JButton("SIMPAN PERUBAHAN");JButton reset=new JButton("RESET");JButton back=new JButton("KEMBALI");coffeepos.utils.UIStyler.primary(save);coffeepos.utils.UIStyler.warning(reset);coffeepos.utils.UIStyler.secondary(back);actions.add(save);actions.add(reset);actions.add(back);footer.add(actions,BorderLayout.EAST);root.add(footer,BorderLayout.SOUTH);setContentPane(root);
        save.addActionListener(e->save()); reset.addActionListener(e->loadData()); back.addActionListener(e->dispose());
    }
    private JTextField field(JPanel p,GridBagConstraints g,int row,String label,boolean x){g.gridx=0;g.gridy=row;g.gridwidth=1;g.weightx=0.25;p.add(new JLabel(label),g);JTextField f=new JTextField();coffeepos.utils.UIStyler.styleTextField(f);g.gridx=1;g.gridwidth=2;g.weightx=1;p.add(f,g);return f;}
    private JTextArea area(JPanel p,GridBagConstraints g,int row,String label){g.gridx=0;g.gridy=row;g.weightx=0.25;p.add(new JLabel(label),g);JTextArea a=new JTextArea(3,20);a.setLineWrap(true);a.setWrapStyleWord(true);coffeepos.utils.UIStyler.styleTextField(a);g.gridx=1;g.gridwidth=2;g.weightx=1;p.add(new JScrollPane(a),g);return a;}
    private void loadData(){Setting s=controller.load();settingId=s.getId();txtNamaCafe.setText(s.getNamaCafe());txtAlamat.setText(s.getAlamatCafe());txtTelepon.setText(s.getTeleponCafe());txtLogo.setText(s.getLogoCafe());txtPrinter.setText(s.getPrinterName());txtPajak.setText(String.valueOf(s.getPajakPersen()));if(s.getTema()!=null)cmbTema.setSelectedItem(s.getTema());lblStatus.setText("Data pengaturan dimuat");}
    private void save(){boolean ok=controller.save(txtNamaCafe.getText(),txtAlamat.getText(),txtTelepon.getText(),txtLogo.getText(),txtPrinter.getText(),(String)cmbTema.getSelectedItem(),txtPajak.getText(),settingId);if(ok){lblStatus.setText("Tersimpan");JOptionPane.showMessageDialog(this,"Pengaturan berhasil disimpan.","Sukses",JOptionPane.INFORMATION_MESSAGE);}else{lblStatus.setText("Validasi gagal");JOptionPane.showMessageDialog(this,"Periksa nama cafe dan pajak (0 sampai 100).","Validasi",JOptionPane.WARNING_MESSAGE);}}
    private void chooseLogo(){JFileChooser chooser=new JFileChooser();chooser.setFileFilter(new FileNameExtensionFilter("PNG/JPG Images","png","jpg","jpeg"));if(chooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){File f=chooser.getSelectedFile();txtLogo.setText(f.getAbsolutePath());lblStatus.setText("Logo dipilih");}}
    public static void main(String[] args){EventQueue.invokeLater(()->new SettingForm().setVisible(true));}
}
