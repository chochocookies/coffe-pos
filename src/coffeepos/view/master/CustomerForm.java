package coffeepos.view.master;
public class CustomerForm extends MasterCrudPanel { public CustomerForm(){super("Customer","user","customer",new String[]{"nama_customer","no_hp","alamat","email"},new String[]{"Nama Customer","Nomor HP","Alamat","Email"});} public static void main(String[] a){coffeepos.utils.PanelTestHarness.show(new CustomerForm(),"Customer");} }
