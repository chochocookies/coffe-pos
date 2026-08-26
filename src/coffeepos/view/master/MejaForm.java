package coffeepos.view.master;
public class MejaForm extends MasterCrudPanel { public MejaForm(){super("Meja","table","meja",new String[]{"nomor_meja","kapasitas","lokasi"},new String[]{"Nomor Meja","Kapasitas","Lokasi"});} public static void main(String[] a){coffeepos.utils.PanelTestHarness.show(new MejaForm(),"Meja");} }
