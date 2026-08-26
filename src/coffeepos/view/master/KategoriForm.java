package coffeepos.view.master;
public class KategoriForm extends MasterCrudPanel { public KategoriForm(){super("Kategori","category","kategori",new String[]{"nama_kategori","deskripsi"},new String[]{"Nama Kategori","Deskripsi"});} public static void main(String[] a){coffeepos.utils.PanelTestHarness.show(new KategoriForm(),"Kategori");} }
