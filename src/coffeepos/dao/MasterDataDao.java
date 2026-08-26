package coffeepos.dao;

import coffeepos.config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MasterDataDao {
    private final Connection connection = DatabaseConnection.getInstance().getConnection();
    public List<Object[]> findAll(String table, String[] columns) {
        List<Object[]> result = new ArrayList<Object[]>();
        if (connection == null) return result;
        StringBuilder sql = new StringBuilder("SELECT id");
        for(String column: columns) sql.append(", ").append(column);
        sql.append(" FROM ").append(table).append(" ORDER BY id DESC");
        try (PreparedStatement ps=connection.prepareStatement(sql.toString()); ResultSet rs=ps.executeQuery()) {
            while(rs.next()){ Object[] row=new Object[columns.length+1]; row[0]=rs.getInt("id"); for(int i=0;i<columns.length;i++) row[i+1]=rs.getObject(columns[i]); result.add(row); }
        } catch(SQLException e){ System.err.println("[MasterDataDao] findAll: "+e.getMessage()); }
        return result;
    }
    public boolean execute(String sql, Object... params) {
        if(connection==null) return false;
        try(PreparedStatement ps=connection.prepareStatement(sql)){ for(int i=0;i<params.length;i++) ps.setObject(i+1,params[i]); return ps.executeUpdate()>0; }
        catch(SQLException e){ System.err.println("[MasterDataDao] execute: "+e.getMessage()); return false; }
    }
    public boolean update(String table, String[] columns, Object[] values, int id) {
        if(connection==null) return false;
        StringBuilder sql = new StringBuilder("UPDATE ").append(table).append(" SET ");
        for (int i=0;i<columns.length;i++){ if(i>0) sql.append(","); sql.append(columns[i]).append("=?"); }
        sql.append(" WHERE id=?");
        Object[] params = new Object[values.length+1];
        System.arraycopy(values,0,params,0,values.length);
        params[values.length]=id;
        return execute(sql.toString(), params);
    }
    public Object[] findById(String table, String[] columns, int id) {
        if(connection==null) return null;
        StringBuilder sql = new StringBuilder("SELECT id");
        for(String c: columns) sql.append(", ").append(c);
        sql.append(" FROM ").append(table).append(" WHERE id=?");
        try (PreparedStatement ps=connection.prepareStatement(sql.toString())){
            ps.setInt(1,id);
            try (ResultSet rs=ps.executeQuery()){
                if (rs.next()){ Object[] row=new Object[columns.length+1]; row[0]=rs.getInt("id"); for(int i=0;i<columns.length;i++) row[i+1]=rs.getObject(columns[i]); return row; }
            }
        } catch(SQLException e){ System.err.println("[MasterDataDao] findById: "+e.getMessage()); }
        return null;
    }
}
