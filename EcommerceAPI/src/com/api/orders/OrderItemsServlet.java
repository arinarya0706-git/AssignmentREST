package com.api.orders;
import com.api.db.DBConnection;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import org.json.*;

public class OrderItemsServlet extends HttpServlet {

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();
    int orderId = Integer.parseInt(req.getPathInfo().split("/")[1]);

    try(Connection con = DBConnection.getConnection()){
        JSONObject b = new JSONObject(req.getReader().lines().reduce("",(a,c)->a+c));
        PreparedStatement ps = con.prepareStatement("INSERT INTO Order_Item(order_id,product_id,quantity,status) VALUES(?,?,?,?)");
        ps.setInt(1,orderId);
        ps.setInt(2,b.getInt("product_id"));
        ps.setInt(3,b.getInt("quantity"));
        ps.setString(4,b.getString("status"));
        ps.executeUpdate();
        res.setStatus(201);
        out.print(new JSONObject().put("message","Item Added"));
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}

@Override
protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();
    String[] p = req.getPathInfo().split("/");
    int orderItemSeq = Integer.parseInt(p[3]);

    try(Connection con = DBConnection.getConnection()){
        JSONObject b = new JSONObject(req.getReader().lines().reduce("",(a,c)->a+c));
        PreparedStatement ps = con.prepareStatement("UPDATE Order_Item SET quantity=?, status=? WHERE order_item_seq_id=?");
        ps.setInt(1,b.getInt("quantity"));
        ps.setString(2,b.getString("status"));
        ps.setInt(3,orderItemSeq);
        ps.executeUpdate();
        out.print(new JSONObject().put("message","Item Updated"));
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}

@Override
protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();
    int seq = Integer.parseInt(req.getPathInfo().split("/")[3]);
    try(Connection con = DBConnection.getConnection()){
        PreparedStatement ps = con.prepareStatement("DELETE FROM Order_Item WHERE order_item_seq_id=?");
ps.setInt(1, seq);
ps.executeUpdate();

        out.print(new JSONObject().put("message","Item Deleted"));
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}
}
