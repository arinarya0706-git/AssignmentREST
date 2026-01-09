package com.api.orders;
import com.api.db.DBConnection;
import javax.servlet.http.*;
import javax.servlet.*;
import java.io.*;
import java.sql.*;
import org.json.*;

public class OrdersServlet extends HttpServlet {

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();

    try(Connection con = DBConnection.getConnection()) {
        JSONObject body = new JSONObject(req.getReader().lines().reduce("",(a,b)->a+b));

        String orderDate = body.getString("order_date");
        int customerId = body.getInt("customer_id");
        int shipId = body.getInt("shipping_contact_mech_id");
        int billId = body.getInt("billing_contact_mech_id");
        JSONArray items = body.getJSONArray("order_items");

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO Order_Header(order_date,customer_id,shipping_contact_mech_id,billing_contact_mech_id) VALUES(?,?,?,?)",
            Statement.RETURN_GENERATED_KEYS
        );
        ps.setDate(1, Date.valueOf(orderDate));
        ps.setInt(2, customerId);
        ps.setInt(3, shipId);
        ps.setInt(4, billId);
        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        rs.next();
        int orderId = rs.getInt(1);

        PreparedStatement psi = con.prepareStatement(
            "INSERT INTO Order_Item(order_id,product_id,quantity,status) VALUES(?,?,?,?)"
        );

        for(int i=0;i<items.length();i++){
            JSONObject it = items.getJSONObject(i);
            psi.setInt(1, orderId);
            psi.setInt(2, it.getInt("product_id"));
            psi.setInt(3, it.getInt("quantity"));
            psi.setString(4, it.getString("status"));
            psi.executeUpdate();
        }

        res.setStatus(201);
        out.print(new JSONObject().put("message","Order Created").put("order_id",orderId));
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}

@Override
protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();
    String path = req.getPathInfo();

    if(path==null || path.equals("/")){
        res.setStatus(404);
        out.print(new JSONObject().put("error","Order ID required"));
        return;
    }

    int orderId = Integer.parseInt(path.replace("/",""));
    try(Connection con = DBConnection.getConnection()){
        PreparedStatement ps = con.prepareStatement("SELECT * FROM Order_Header WHERE order_id=?");
        ps.setInt(1,orderId);
        ResultSet r = ps.executeQuery();
        if(!r.next()){
            res.setStatus(404);
            out.print(new JSONObject().put("error","Order not found"));
            return;
        }

        JSONObject order = new JSONObject();
        order.put("order_id", r.getInt("order_id"));
        order.put("order_date", r.getDate("order_date").toString());
        order.put("customer_id", r.getInt("customer_id"));
        order.put("shipping_contact_mech_id", r.getInt("shipping_contact_mech_id"));
        order.put("billing_contact_mech_id", r.getInt("billing_contact_mech_id"));

        PreparedStatement psi = con.prepareStatement("SELECT * FROM Order_Item WHERE order_id=?");
        psi.setInt(1,orderId);
        ResultSet ri = psi.executeQuery();
        JSONArray arr = new JSONArray();
        while(ri.next()){
            JSONObject it = new JSONObject();
            it.put("order_item_seq_id",ri.getInt("order_item_seq_id"));
            it.put("product_id",ri.getInt("product_id"));
            it.put("quantity",ri.getInt("quantity"));
            it.put("status",ri.getString("status"));
            arr.put(it);
        }
        order.put("order_items",arr);
        out.print(order);
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}

@Override
protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();
    int orderId = Integer.parseInt(req.getPathInfo().replace("/",""));

    try(Connection con = DBConnection.getConnection()){
        JSONObject body = new JSONObject(req.getReader().lines().reduce("",(a,b)->a+b));
        if(body.has("shipping_contact_mech_id")){
            PreparedStatement ps = con.prepareStatement("UPDATE Order_Header SET shipping_contact_mech_id=? WHERE order_id=?");
            ps.setInt(1,body.getInt("shipping_contact_mech_id"));
            ps.setInt(2,orderId);
            ps.executeUpdate();
        }
        if(body.has("billing_contact_mech_id")){
            PreparedStatement ps = con.prepareStatement("UPDATE Order_Header SET billing_contact_mech_id=? WHERE order_id=?");
            ps.setInt(1,body.getInt("billing_contact_mech_id"));
            ps.setInt(2,orderId);
            ps.executeUpdate();
        }
        out.print(new JSONObject().put("message","Order Updated"));
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}

@Override
protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json");
    PrintWriter out = res.getWriter();
    int orderId = Integer.parseInt(req.getPathInfo().replace("/",""));

    try(Connection con = DBConnection.getConnection()){
        PreparedStatement ps1 = con.prepareStatement("DELETE FROM Order_Item WHERE order_id=?");
ps1.setInt(1, orderId);
ps1.executeUpdate();

PreparedStatement ps2 = con.prepareStatement("DELETE FROM Order_Header WHERE order_id=?");
ps2.setInt(1, orderId);
ps2.executeUpdate();

        out.print(new JSONObject().put("message","Order Deleted"));
    } catch(Exception e){
        res.setStatus(400);
        out.print(new JSONObject().put("error",e.getMessage()));
    }
}
}
