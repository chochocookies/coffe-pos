package coffeepos.model;
import coffeepos.dao.MasterDataDao;
import java.util.List;
public class MasterDataModel {
    private final MasterDataDao dao=new MasterDataDao();
    public List<Object[]> load(String table,String[] columns){return dao.findAll(table,columns);}
    public boolean save(String table,String[] columns,Object[] values){StringBuilder s=new StringBuilder("INSERT INTO ").append(table).append(" ("); for(int i=0;i<columns.length;i++){if(i>0)s.append(",");s.append(columns[i]);} s.append(") VALUES ("); for(int i=0;i<columns.length;i++){if(i>0)s.append(",");s.append("?");} s.append(")"); return dao.execute(s.toString(),values);}
    public boolean update(String table,String[] columns,Object[] values,int id){return dao.update(table,columns,values,id);}
    public Object[] findById(String table,String[] columns,int id){return dao.findById(table,columns,id);}
    public boolean delete(String table,int id){return dao.execute("DELETE FROM "+table+" WHERE id=?",id);}
}
