package com.vetclinic.web;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.dao.PetDAO;
import com.vetclinic.model.Owner;
import com.vetclinic.model.Pet;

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
 * javax.servlet controller for managing the 'patients_pets' table (/pets).
 */
public class PetServlet extends HttpServlet {

    private static final String[] GENDERS = {"Male", "Female", "Unknown"};

    private final PetDAO petDAO = new PetDAO();
    private final OwnerDAO ownerDAO = new OwnerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");

        String msg = req.getParameter("msg");
        String err = req.getParameter("err");
        String q = trim(req.getParameter("q"));
        String ownerFilterStr = trim(req.getParameter("ownerId"));
        String editParam = trim(req.getParameter("edit"));

        boolean dbOk = false;
        Pet editPet = null;
        StringBuilder body = new StringBuilder();

        try {
            List<Owner> owners = ownerDAO.getAllOwners();
            int ownerFilter = parseIntOrZero(ownerFilterStr);

            List<Pet> pets;
            if (!q.isEmpty()) {
                pets = petDAO.searchPets(q);
            } else if (ownerFilter > 0) {
                pets = petDAO.getPetsByOwner(ownerFilter);
            } else {
                pets = petDAO.getAllPets();
            }

            if (!editParam.isEmpty()) {
                int editId = parseIntOrZero(editParam);
                if (editId > 0) {
                    editPet = petDAO.getPetById(editId);
                }
            }
            dbOk = true;

            body.append("<div class=\"page-layout\">\n");

            // Table column
            body.append("<section class=\"card\">\n")
                .append("  <div class=\"card-head\"><h2>Registered Patients / Pets <span class=\"muted\">(").append(pets.size()).append(")</span></h2></div>\n")
                .append("  <form class=\"toolbar\" method=\"get\" action=\"/pets\">\n")
                .append("    <input type=\"text\" name=\"q\" placeholder=\"Search pet, species, breed, or owner...\" value=\"").append(HtmlUtil.esc(q)).append("\">\n")
                .append("    <select name=\"ownerId\">\n")
                .append("      <option value=\"0\">All Owners</option>\n");
            for (Owner o : owners) {
                body.append("      <option value=\"").append(o.getOwnerId()).append("\"")
                    .append(o.getOwnerId() == ownerFilter ? " selected" : "").append(">")
                    .append(HtmlUtil.esc(o.getFullName())).append("</option>\n");
            }
            body.append("    </select>\n")
                .append("    <button class=\"btn btn-primary\" type=\"submit\">Filter</button>\n")
                .append("    <a class=\"btn btn-secondary\" href=\"/pets\">Show All</a>\n")
                .append("  </form>\n")
                .append("  <div class=\"table-wrap\"><table>\n")
                .append("    <thead><tr><th>ID</th><th>Pet</th><th>Species</th><th>Breed</th><th>Gender</th><th>DOB</th><th>Wt (kg)</th><th>Owner</th><th>Actions</th></tr></thead>\n")
                .append("    <tbody>\n");

            if (pets.isEmpty()) {
                body.append("      <tr><td colspan=\"9\" class=\"empty\">No pets found.</td></tr>\n");
            } else {
                for (Pet p : pets) {
                    body.append("      <tr>")
                        .append("<td>").append(p.getPetId()).append("</td>")
                        .append("<td><strong>").append(HtmlUtil.esc(p.getPetName())).append("</strong></td>")
                        .append("<td>").append(HtmlUtil.esc(p.getSpecies())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(p.getBreed())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(p.getGender())).append("</td>")
                        .append("<td>").append(p.getDateOfBirth() == null ? "-" : HtmlUtil.esc(p.getDateOfBirth())).append("</td>")
                        .append("<td>").append(p.getWeightKg() == null ? "-" : HtmlUtil.esc(p.getWeightKg().toPlainString())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(p.getOwnerName())).append("</td>")
                        .append("<td class=\"actions\">")
                        .append("<a class=\"btn btn-secondary btn-xs\" href=\"/pets?edit=").append(p.getPetId()).append("\">Edit</a> ")
                        .append("<form method=\"post\" action=\"/pets\" class=\"inline-form\" onsubmit=\"return confirm('Delete pet and all its treatments?');\">")
                        .append("<input type=\"hidden\" name=\"action\" value=\"delete\">")
                        .append("<input type=\"hidden\" name=\"pet_id\" value=\"").append(p.getPetId()).append("\">")
                        .append("<button class=\"btn btn-danger btn-xs\" type=\"submit\">Delete</button></form>")
                        .append("</td>")
                        .append("</tr>\n");
                }
            }
            body.append("    </tbody>\n  </table></div>\n</section>\n");

            // Form column
            boolean editing = editPet != null;
            body.append("<aside class=\"card form-card\">\n")
                .append("  <h2>").append(editing ? "Edit Pet #" + editPet.getPetId() : "Register New Pet").append("</h2>\n")
                .append("  <form method=\"post\" action=\"/pets\">\n")
                .append("    <input type=\"hidden\" name=\"action\" value=\"").append(editing ? "update" : "add").append("\">\n");
            if (editing) {
                body.append("    <input type=\"hidden\" name=\"pet_id\" value=\"").append(editPet.getPetId()).append("\">\n");
            }

            body.append("    <label>Owner *<select name=\"owner_id\" required>\n");
            for (Owner o : owners) {
                boolean selected = editing && editPet.getOwnerId() == o.getOwnerId();
                body.append("      <option value=\"").append(o.getOwnerId()).append("\"").append(selected ? " selected" : "").append(">")
                    .append("#").append(o.getOwnerId()).append(" - ").append(HtmlUtil.esc(o.getFullName())).append("</option>\n");
            }
            body.append("    </select></label>\n")
                .append("    <label>Pet Name *<input type=\"text\" name=\"pet_name\" required value=\"").append(editing ? HtmlUtil.esc(editPet.getPetName()) : "").append("\"></label>\n")
                .append("    <label>Species *<input type=\"text\" name=\"species\" required placeholder=\"Dog, Cat, Bird...\" value=\"").append(editing ? HtmlUtil.esc(editPet.getSpecies()) : "").append("\"></label>\n")
                .append("    <label>Breed<input type=\"text\" name=\"breed\" value=\"").append(editing ? HtmlUtil.esc(editPet.getBreed()) : "").append("\"></label>\n")
                .append("    <label>Gender<select name=\"gender\">\n");
            for (String g : GENDERS) {
                boolean selected = editing && g.equalsIgnoreCase(editPet.getGender());
                body.append("      <option value=\"").append(g).append("\"").append(selected ? " selected" : "").append(">").append(g).append("</option>\n");
            }
            body.append("    </select></label>\n")
                .append("    <label>Date of Birth<input type=\"date\" name=\"date_of_birth\" value=\"").append(editing && editPet.getDateOfBirth() != null ? editPet.getDateOfBirth() : "").append("\"></label>\n")
                .append("    <label>Weight (kg)<input type=\"number\" step=\"0.01\" min=\"0\" name=\"weight_kg\" value=\"").append(editing && editPet.getWeightKg() != null ? editPet.getWeightKg().toPlainString() : "").append("\"></label>\n")
                .append("    <label>Medical Notes<textarea name=\"medical_notes\" rows=\"3\">").append(editing ? HtmlUtil.esc(editPet.getMedicalNotes()) : "").append("</textarea></label>\n")
                .append("    <div class=\"form-btns\">\n")
                .append("      <button class=\"btn btn-primary\" type=\"submit\">").append(editing ? "Save Changes" : "Register Pet").append("</button>\n")
                .append("      <a class=\"btn btn-secondary\" href=\"/pets\">").append(editing ? "Cancel" : "Clear").append("</a>\n")
                .append("    </div>\n")
                .append("  </form>\n</aside>\n");

            body.append("</div>\n");
        } catch (SQLException e) {
            err = "Database error: " + e.getMessage();
        }

        resp.getWriter().write(HtmlUtil.renderPage("Patients / Pets", "pets", dbOk, msg, err, body.toString()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = trim(req.getParameter("action"));

        try {
            switch (action) {
                case "add" -> {
                    Pet pet = parsePet(req);
                    int id = petDAO.addPet(pet);
                    resp.sendRedirect("/pets?msg=" + HtmlUtil.urlEncode("Pet registered with ID #" + id));
                }
                case "update" -> {
                    Pet pet = parsePet(req);
                    pet.setPetId(Integer.parseInt(trim(req.getParameter("pet_id"))));
                    petDAO.updatePet(pet);
                    resp.sendRedirect("/pets?msg=" + HtmlUtil.urlEncode("Pet #" + pet.getPetId() + " updated."));
                }
                case "delete" -> {
                    int id = Integer.parseInt(trim(req.getParameter("pet_id")));
                    petDAO.deletePet(id);
                    resp.sendRedirect("/pets?msg=" + HtmlUtil.urlEncode("Pet #" + id + " deleted."));
                }
                default -> resp.sendRedirect("/pets");
            }
        } catch (Exception e) {
            resp.sendRedirect("/pets?err=" + HtmlUtil.urlEncode(e.getMessage()));
        }
    }

    private Pet parsePet(HttpServletRequest req) {
        int ownerId = Integer.parseInt(trim(req.getParameter("owner_id")));
        String name = trim(req.getParameter("pet_name"));
        String species = trim(req.getParameter("species"));
        if (name.isEmpty() || species.isEmpty()) {
            throw new IllegalArgumentException("Pet Name and Species are required.");
        }
        String dobStr = trim(req.getParameter("date_of_birth"));
        Date dob = dobStr.isEmpty() ? null : Date.valueOf(LocalDate.parse(dobStr));

        String weightStr = trim(req.getParameter("weight_kg"));
        BigDecimal weight = weightStr.isEmpty() ? null : new BigDecimal(weightStr);
        if (weight != null && weight.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Weight cannot be negative.");
        }

        return new Pet(
                ownerId,
                name,
                species,
                emptyToNull(req.getParameter("breed")),
                trim(req.getParameter("gender")).isEmpty() ? "Unknown" : trim(req.getParameter("gender")),
                dob,
                weight,
                emptyToNull(req.getParameter("medical_notes"))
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
