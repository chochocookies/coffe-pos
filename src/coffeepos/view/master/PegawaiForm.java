package coffeepos.view.master;
public class PegawaiForm extends MasterCrudPanel { public PegawaiForm(){super("Pegawai","users","pegawai",new String[]{"nama","jabatan","no_hp","alamat","gaji"},new String[]{"Nama","Jabatan","Nomor HP","Alamat","Gaji"});} public static void main(String[] a){coffeepos.utils.PanelTestHarness.show(new PegawaiForm(),"Pegawai");} }
