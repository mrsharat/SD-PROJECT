package com.vetclinic.web;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.model.Owner;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * javax.servlet controller for managing the 'owners' table (/owners).
 */
public class OwnerServlet extends HttpServlet {

    private final OwnerDAO ownerDAO = new OwnerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");

        String msg = req.getParameter("msg");
        String err = req.getParameter("err");
        String q = trim(req.getParameter("q"));
        String editParam = trim(req.getParameter("edit"));

        boolean dbOk = false;
        Owner editOwner = null;
        StringBuilder body = new StringBuilder();

        try {
            List<Owner> owners = q.isEmpty() ? ownerDAO.getAllOwners() : ownerDAO.searchOwners(q);
            if (!editParam.isEmpty()) {
                try {
                    editOwner = ownerDAO.getOwnerById(Integer.parseInt(editParam));
                } catch (NumberFormatException ignored) {
                }
            }
            dbOk = true;

            body.append("<div class=\"page-layout\">\n");

            // Table column
            body.append("<section class=\"card\">\n")
                .append("  <div class=\"card-head\"><h2>Registered Owners <span class=\"muted\">(").append(owners.size()).append(")</span></h2></div>\n")
                .append("  <form class=\"toolbar\" method=\"get\" action=\"/owners\">\n")
                .append("    <input type=\"text\" name=\"q\" placeholder=\"Search by name, phone, or email...\" value=\"").append(HtmlUtil.esc(q)).append("\">\n")
                .append("    <button class=\"btn btn-primary\" type=\"submit\">Search</button>\n")
                .append("    <a class=\"btn btn-secondary\" href=\"/owners\">Show All</a>\n")
                .append("  </form>\n")
                .append("  <div class=\"table-wrap\"><table>\n")
                .append("    <thead><tr><th>ID</th><th>Full Name</th><th>Phone</th><th>Email</th><th>Address</th><th>Actions</th></tr></thead>\n")
                .append("    <tbody>\n");

            if (owners.isEmpty()) {
                body.append("      <tr><td colspan=\"6\" class=\"empty\">No owners found.</td></tr>\n");
            } else {
                for (Owner o : owners) {
                    body.append("      <tr>")
                        .append("<td>").append(o.getOwnerId()).append("</td>")
                        .append("<td><strong>").append(HtmlUtil.esc(o.getFullName())).append("</strong></td>")
                        .append("<td>").append(HtmlUtil.esc(o.getPhone())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(o.getEmail())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(o.getAddress())).append("</td>")
                        .append("<td class=\"actions\">")
                        .append("<a class=\"btn btn-secondary btn-xs\" href=\"/owners?edit=").append(o.getOwnerId()).append("\">Edit</a> ")
                        .append("<form method=\"post\" action=\"/owners\" class=\"inline-form\" onsubmit=\"return confirm('Delete owner and all their pets/treatments?');\">")
                        .append("<input type=\"hidden\" name=\"action\" value=\"delete\">")
                        .append("<input type=\"hidden\" name=\"owner_id\" value=\"").append(o.getOwnerId()).append("\">")
                        .append("<button class=\"btn btn-danger btn-xs\" type=\"submit\">Delete</button></form>")
                        .append("</td>")
                        .append("</tr>\n");
                }
            }
            body.append("    </tbody>\n  </table></div>\n</section>\n");

            // Form column
            boolean editing = editOwner != null;
            body.append("<aside class=\"card form-card\">\n")
                .append("  <h2>").append(editing ? "Edit Owner #" + editOwner.getOwnerId() : "Add New Owner").append("</h2>\n")
                .append("  <form method=\"post\" action=\"/owners\">\n")
                .append("    <input type=\"hidden\" name=\"action\" value=\"").append(editing ? "update" : "add").append("\">\n");
            if (editing) {
                body.append("    <input type=\"hidden\" name=\"owner_id\" value=\"").append(editOwner.getOwnerId()).append("\">\n");
            }
            body.append("    <label>Full Name *<input type=\"text\" name=\"full_name\" required value=\"").append(editing ? HtmlUtil.esc(editOwner.getFullName()) : "").append("\"></label>\n")
                .append("    <label>Phone *<input type=\"text\" name=\"phone\" required value=\"").append(editing ? HtmlUtil.esc(editOwner.getPhone()) : "").append("\"></label>\n")
                .append("    <label>Email<input type=\"email\" name=\"email\" value=\"").append(editing ? HtmlUtil.esc(editOwner.getEmail()) : "").append("\"></label>\n")
                .append("    <label>Address<textarea name=\"address\" rows=\"3\">").append(editing ? HtmlUtil.esc(editOwner.getAddress()) : "").append("</textarea></label>\n")
                .append("    <div class=\"form-btns\">\n")
                .append("      <button class=\"btn btn-primary\" type=\"submit\">").append(editing ? "Save Changes" : "Add Owner").append("</button>\n")
                .append("      <a class=\"btn btn-secondary\" href=\"/owners\">").append(editing ? "Cancel" : "Clear").append("</a>\n")
                .append("    </div>\n")
                .append("  </form>\n</aside>\n");

            body.append("</div>\n");
        } catch (SQLException e) {
            err = "Database error: " + e.getMessage();
        }

        resp.getWriter().write(HtmlUtil.renderPage("Owners", "owners", dbOk, msg, err, body.toString()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = trim(req.getParameter("action"));

        try {
            switch (action) {
                case "add" -> {
                    String name = trim(req.getParameter("full_name"));
                    String phone = trim(req.getParameter("phone"));
                    if (name.isEmpty() || phone.isEmpty()) {
                        resp.sendRedirect("/owners?err=" + HtmlUtil.urlEncode("Full Name and Phone are required."));
                        return;
                    }
                    int id = ownerDAO.addOwner(new Owner(name, phone, emptyToNull(req.getParameter("email")), emptyToNull(req.getParameter("address"))));
                    resp.sendRedirect("/owners?msg=" + HtmlUtil.urlEncode("Owner added with ID #" + id));
                }
                case "update" -> {
                    int id = Integer.parseInt(trim(req.getParameter("owner_id")));
                    String name = trim(req.getParameter("full_name"));
                    String phone = trim(req.getParameter("phone"));
                    if (name.isEmpty() || phone.isEmpty()) {
                        resp.sendRedirect("/owners?edit=" + id + "&err=" + HtmlUtil.urlEncode("Full Name and Phone are required."));
                        return;
                    }
                    ownerDAO.updateOwner(new Owner(id, name, phone, emptyToNull(req.getParameter("email")), emptyToNull(req.getParameter("address")), null));
                    resp.sendRedirect("/owners?msg=" + HtmlUtil.urlEncode("Owner #" + id + " updated."));
                }
                case "delete" -> {
                    int id = Integer.parseInt(trim(req.getParameter("owner_id")));
                    ownerDAO.deleteOwner(id);
                    resp.sendRedirect("/owners?msg=" + HtmlUtil.urlEncode("Owner #" + id + " deleted."));
                }
                default -> resp.sendRedirect("/owners");
            }
        } catch (Exception e) {
            resp.sendRedirect("/owners?err=" + HtmlUtil.urlEncode(e.getMessage()));
        }
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private String emptyToNull(String s) {
        String t = trim(s);
        return t.isEmpty() ? null : t;
    }
}
