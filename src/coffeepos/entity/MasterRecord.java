package coffeepos.entity;

public class MasterRecord {
    private int id;
    private String code;
    private String name;
    private String category;
    private String phone;
    private String address;
    private String status;
    private double value;
    public int getId(){return id;} public void setId(int v){id=v;}
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getAddress(){return address;} public void setAddress(String v){address=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public double getValue(){return value;} public void setValue(double v){value=v;}
}
