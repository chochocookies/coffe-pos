package coffeepos.controller;
import coffeepos.model.MasterDataModel;
import java.util.List;
public class MasterDataController {
    private final MasterDataModel model=new MasterDataModel();
    public List<Object[]> load(String table,String[] columns){return model.load(table,columns);}
    public boolean save(String table,String[] columns,Object[] values){return model.save(table,columns,values);}
    public boolean update(String table,String[] columns,Object[] values,int id){return model.update(table,columns,values,id);}
    public Object[] findById(String table,String[] columns,int id){return model.findById(table,columns,id);}
    public boolean delete(String table,int id){return model.delete(table,id);}
}
