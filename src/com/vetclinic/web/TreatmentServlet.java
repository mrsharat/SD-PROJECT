package com.vetclinic.web;

import com.vetclinic.dao.PetDAO;
import com.vetclinic.dao.TreatmentDAO;
import com.vetclinic.model.Pet;
import com.vetclinic.model.Treatment;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * javax.servlet controller for managing the 'treatments' table (/treatments).
 */
public class TreatmentServlet extends HttpServlet {

    private static final String[] STATUSES = {"Scheduled", "In Progress", "Completed", "Cancelled"};

    private final TreatmentDAO treatmentDAO = new TreatmentDAO();
    private final PetDAO petDAO = new PetDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");

        String msg = req.getParameter("msg");
        String err = req.getParameter("err");
        String statusFilter = trim(req.getParameter("status"));
        int petFilter = parseIntOrZero(trim(req.getParameter("petId")));
        String editParam = trim(req.getParameter("edit"));

        boolean dbOk = false;
        Treatment editTreatment = null;
        StringBuilder body = new StringBuilder();

        try {
            List<Pet> pets = petDAO.getAllPets();
            List<Treatment> list;

            if (petFilter > 0) {
                list = treatmentDAO.getTreatmentsByPet(petFilter);
                if (!statusFilter.isEmpty()) {
                    list.removeIf(t -> !statusFilter.equalsIgnoreCase(t.getStatus()));
                }
            } else if (!statusFilter.isEmpty()) {
                list = treatmentDAO.getTreatmentsByStatus(statusFilter);
            } else {
                list = treatmentDAO.getAllTreatments();
            }

            if (!editParam.isEmpty()) {
                int editId = parseIntOrZero(editParam);
                if (editId > 0) {
                    editTreatment = treatmentDAO.getTreatmentById(editId);
                }
            }
            dbOk = true;

            body.append("<div class=\"page-layout\">\n");

            // Table column
            body.append("<section class=\"card\">\n")
                .append("  <div class=\"card-head\"><h2>Treatment Records <span class=\"muted\">(").append(list.size()).append(")</span></h2></div>\n")
                .append("  <form class=\"toolbar\" method=\"get\" action=\"/treatments\">\n")
                .append("    <select name=\"status\">\n")
                .append("      <option value=\"\">All Statuses</option>\n");
            for (String s : STATUSES) {
                body.append("      <option value=\"").append(s).append("\"").append(s.equalsIgnoreCase(statusFilter) ? " selected" : "").append(">").append(s).append("</option>\n");
            }
            body.append("    </select>\n")
                .append("    <select name=\"petId\">\n")
                .append("      <option value=\"0\">All Pets</option>\n");
            for (Pet p : pets) {
                body.append("      <option value=\"").append(p.getPetId()).append("\"").append(p.getPetId() == petFilter ? " selected" : "").append(">")
                    .append(HtmlUtil.esc(p.getPetName())).append(" (").append(HtmlUtil.esc(p.getOwnerName())).append(")</option>\n");
            }
            body.append("    </select>\n")
                .append("    <button class=\"btn btn-primary\" type=\"submit\">Filter</button>\n")
                .append("    <a class=\"btn btn-secondary\" href=\"/treatments\">Show All</a>\n")
                .append("  </form>\n")
                .append("  <div class=\"table-wrap\"><table>\n")
                .append("    <thead><tr><th>ID</th><th>Date</th><th>Pet</th><th>Owner</th><th>Vet</th><th>Diagnosis</th><th class=\"num\">Cost</th><th>Follow-up</th><th>Status</th><th>Actions</th></tr></thead>\n")
                .append("    <tbody>\n");

            if (list.isEmpty()) {
                body.append("      <tr><td colspan=\"10\" class=\"empty\">No treatments found.</td></tr>\n");
            } else {
                for (Treatment t : list) {
                    body.append("      <tr>")
                        .append("<td>").append(t.getTreatmentId()).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(t.getTreatmentDate())).append("</td>")
                        .append("<td><strong>").append(HtmlUtil.esc(t.getPetName())).append("</strong></td>")
                        .append("<td>").append(HtmlUtil.esc(t.getOwnerName())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(t.getVetName())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(t.getDiagnosis())).append("</td>")
                        .append("<td class=\"num\">").append(HtmlUtil.formatMoney(t.getCost())).append("</td>")
                        .append("<td>").append(t.getFollowUpDate() == null ? "-" : HtmlUtil.esc(t.getFollowUpDate())).append("</td>")
                        .append("<td>").append(HtmlUtil.statusBadge(t.getStatus())).append("</td>")
                        .append("<td class=\"actions\">")
                        .append("<a class=\"btn btn-secondary btn-xs\" href=\"/treatments?edit=").append(t.getTreatmentId()).append("\">Edit</a> ")
                        .append("<form method=\"post\" action=\"/treatments\" class=\"inline-form\" onsubmit=\"return confirm('Delete this treatment record?');\">")
                        .append("<input type=\"hidden\" name=\"action\" value=\"delete\">")
                        .append("<input type=\"hidden\" name=\"treatment_id\" value=\"").append(t.getTreatmentId()).append("\">")
                        .append("<button class=\"btn btn-danger btn-xs\" type=\"submit\">Delete</button></form>")
                        .append("</td>")
                        .append("</tr>\n");
                }
            }
            body.append("    </tbody>\n  </table></div>\n</section>\n");

            // Form column
            boolean editing = editTreatment != null;
            body.append("<aside class=\"card form-card\">\n")
                .append("  <h2>").append(editing ? "Edit Treatment #" + editTreatment.getTreatmentId() : "Record New Treatment").append("</h2>\n")
                .append("  <form method=\"post\" action=\"/treatments\">\n")
                .append("    <input type=\"hidden\" name=\"action\" value=\"").append(editing ? "update" : "add").append("\">\n");
            if (editing) {
                body.append("    <input type=\"hidden\" name=\"treatment_id\" value=\"").append(editTreatment.getTreatmentId()).append("\">\n");
            }

            body.append("    <label>Patient / Pet *<select name=\"pet_id\" required>\n");
            for (Pet p : pets) {
                boolean selected = editing && editTreatment.getPetId() == p.getPetId();
                body.append("      <option value=\"").append(p.getPetId()).append("\"").append(selected ? " selected" : "").append(">")
                    .append("#").append(p.getPetId()).append(" - ").append(HtmlUtil.esc(p.getPetName()))
                    .append(" (").append(HtmlUtil.esc(p.getOwnerName())).append(")</option>\n");
            }
            body.append("    </select></label>\n")
                .append("    <label>Treatment Date *<input type=\"date\" name=\"treatment_date\" required value=\"")
                .append(editing ? editTreatment.getTreatmentDate() : LocalDate.now()).append("\"></label>\n")
                .append("    <label>Veterinarian Name *<input type=\"text\" name=\"vet_name\" required value=\"")
                .append(editing ? HtmlUtil.esc(editTreatment.getVetName()) : "").append("\"></label>\n")
                .append("    <label>Diagnosis *<input type=\"text\" name=\"diagnosis\" required value=\"")
                .append(editing ? HtmlUtil.esc(editTreatment.getDiagnosis()) : "").append("\"></label>\n")
                .append("    <label>Medication<input type=\"text\" name=\"medication\" value=\"")
                .append(editing ? HtmlUtil.esc(editTreatment.getMedication()) : "").append("\"></label>\n")
                .append("    <label>Cost *<input type=\"number\" step=\"0.01\" min=\"0\" name=\"cost\" required value=\"")
                .append(editing && editTreatment.getCost() != null ? editTreatment.getCost().toPlainString() : "0.00").append("\"></label>\n")
                .append("    <label>Follow-up Date<input type=\"date\" name=\"follow_up_date\" value=\"")
                .append(editing && editTreatment.getFollowUpDate() != null ? editTreatment.getFollowUpDate() : "").append("\"></label>\n")
                .append("    <label>Status<select name=\"status\">\n");
            for (String s : STATUSES) {
                boolean selected = editing && s.equalsIgnoreCase(editTreatment.getStatus());
                body.append("      <option value=\"").append(s).append("\"").append(selected ? " selected" : "").append(">").append(s).append("</option>\n");
            }
            body.append("    </select></label>\n")
                .append("    <label>Treatment Description<textarea name=\"treatment_description\" rows=\"3\">")
                .append(editing ? HtmlUtil.esc(editTreatment.getTreatmentDescription()) : "").append("</textarea></label>\n")
                .append("    <div class=\"form-btns\">\n")
                .append("      <button class=\"btn btn-primary\" type=\"submit\">").append(editing ? "Save Changes" : "Add Treatment").append("</button>\n")
                .append("      <a class=\"btn btn-secondary\" href=\"/treatments\">").append(editing ? "Cancel" : "Clear").append("</a>\n")
                .append("    </div>\n")
                .append("  </form>\n</aside>\n");

            body.append("</div>\n");
        } catch (SQLException e) {
            err = "Database error: " + e.getMessage();
        }

        resp.getWriter().write(HtmlUtil.renderPage("Treatments", "treatments", dbOk, msg, err, body.toString()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = trim(req.getParameter("action"));

        try {
            switch (action) {
                case "add" -> {
                    Treatment t = parseTreatment(req);
                    int id = treatmentDAO.addTreatment(t);
                    resp.sendRedirect("/treatments?msg=" + HtmlUtil.urlEncode("Treatment recorded with ID #" + id));
                }
                case "update" -> {
                    Treatment t = parseTreatment(req);
                    t.setTreatmentId(Integer.parseInt(trim(req.getParameter("treatment_id"))));
                    treatmentDAO.updateTreatment(t);
                    resp.sendRedirect("/treatments?msg=" + HtmlUtil.urlEncode("Treatment #" + t.getTreatmentId() + " updated."));
                }
                case "delete" -> {
                    int id = Integer.parseInt(trim(req.getParameter("treatment_id")));
                    treatmentDAO.deleteTreatment(id);
                    resp.sendRedirect("/treatments?msg=" + HtmlUtil.urlEncode("Treatment #" + id + " deleted."));
                }
                default -> resp.sendRedirect("/treatments");
            }
        } catch (Exception e) {
            resp.sendRedirect("/treatments?err=" + HtmlUtil.urlEncode(e.getMessage()));
        }
    }

    private Treatment parseTreatment(HttpServletRequest req) {
        int petId = Integer.parseInt(trim(req.getParameter("pet_id")));
        Date date = Date.valueOf(LocalDate.parse(trim(req.getParameter("treatment_date"))));
        String vet = trim(req.getParameter("vet_name"));
        String diagnosis = trim(req.getParameter("diagnosis"));
        if (vet.isEmpty() || diagnosis.isEmpty()) {
            throw new IllegalArgumentException("Veterinarian Name and Diagnosis are required.");
        }
        BigDecimal cost = new BigDecimal(trim(req.getParameter("cost")));
        if (cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost cannot be negative.");
        }
        String followUpStr = trim(req.getParameter("follow_up_date"));
        Date followUp = followUpStr.isEmpty() ? null : Date.valueOf(LocalDate.parse(followUpStr));
        String status = trim(req.getParameter("status"));
        if (status.isEmpty()) {
            status = "Scheduled";
        }
        return new Treatment(
                petId,
                date,
                vet,
                diagnosis,
                emptyToNull(req.getParameter("treatment_description")),
                emptyToNull(req.getParameter("medication")),
                cost,
                followUp,
                status
        );
    }

    private int parseIntOrZero(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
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
