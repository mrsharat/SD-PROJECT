package com.vetclinic.web;

import com.vetclinic.dao.OwnerDAO;
import com.vetclinic.dao.PetDAO;
import com.vetclinic.dao.TreatmentDAO;
import com.vetclinic.model.Treatment;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * javax.servlet controller for the clinic dashboard (GET / and GET /dashboard).
 */
public class DashboardServlet extends HttpServlet {

    private final OwnerDAO ownerDAO = new OwnerDAO();
    private final PetDAO petDAO = new PetDAO();
    private final TreatmentDAO treatmentDAO = new TreatmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html; charset=UTF-8");

        StringBuilder body = new StringBuilder();
        boolean dbOk = false;
        String error = null;

        try {
            int ownerCount = ownerDAO.countOwners();
            int petCount = petDAO.countPets();
            int treatmentCount = treatmentDAO.countTreatments();
            BigDecimal revenue = treatmentDAO.getTotalRevenueCompleted();
            Map<String, Object[]> statusSummary = treatmentDAO.getSummaryByStatus();
            List<Treatment> followUps = treatmentDAO.getUpcomingFollowUps();
            dbOk = true;

            body.append("<div class=\"kpi-grid\">\n")
                .append(kpiCard("Total Owners", String.valueOf(ownerCount), "kpi-teal", "/owners"))
                .append(kpiCard("Patients / Pets", String.valueOf(petCount), "kpi-blue", "/pets"))
                .append(kpiCard("Total Treatments", String.valueOf(treatmentCount), "kpi-purple", "/treatments"))
                .append(kpiCard("Completed Revenue", HtmlUtil.formatMoney(revenue), "kpi-green", "/treatments?status=Completed"))
                .append("</div>\n");

            body.append("<div class=\"grid-2\">\n");

            // Status summary table
            body.append("<section class=\"card\">\n")
                .append("  <div class=\"card-head\"><h2>Treatments by Status</h2>")
                .append("<a class=\"btn btn-secondary btn-sm\" href=\"/treatments\">View All</a></div>\n")
                .append("  <div class=\"table-wrap\"><table>\n")
                .append("    <thead><tr><th>Status</th><th>Count</th><th class=\"num\">Total Cost</th></tr></thead>\n")
                .append("    <tbody>\n");
            if (statusSummary.isEmpty()) {
                body.append("      <tr><td colspan=\"3\" class=\"empty\">No treatments recorded yet.</td></tr>\n");
            } else {
                for (Map.Entry<String, Object[]> entry : statusSummary.entrySet()) {
                    body.append("      <tr>")
                        .append("<td>").append(HtmlUtil.statusBadge(entry.getKey())).append("</td>")
                        .append("<td>").append(entry.getValue()[0]).append("</td>")
                        .append("<td class=\"num\">").append(HtmlUtil.formatMoney((BigDecimal) entry.getValue()[1])).append("</td>")
                        .append("</tr>\n");
                }
            }
            body.append("    </tbody>\n  </table></div>\n</section>\n");

            // Upcoming follow-ups
            body.append("<section class=\"card\">\n")
                .append("  <div class=\"card-head\"><h2>Upcoming Follow-up Appointments</h2>")
                .append("<a class=\"btn btn-primary btn-sm\" href=\"/treatments\">+ Add Treatment</a></div>\n")
                .append("  <div class=\"table-wrap\"><table>\n")
                .append("    <thead><tr><th>Follow-up</th><th>Pet</th><th>Owner</th><th>Vet</th><th>Diagnosis</th><th>Status</th></tr></thead>\n")
                .append("    <tbody>\n");
            if (followUps.isEmpty()) {
                body.append("      <tr><td colspan=\"6\" class=\"empty\">No upcoming follow-ups scheduled.</td></tr>\n");
            } else {
                for (Treatment t : followUps) {
                    body.append("      <tr>")
                        .append("<td>").append(HtmlUtil.esc(t.getFollowUpDate())).append("</td>")
                        .append("<td><strong>").append(HtmlUtil.esc(t.getPetName())).append("</strong></td>")
                        .append("<td>").append(HtmlUtil.esc(t.getOwnerName())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(t.getVetName())).append("</td>")
                        .append("<td>").append(HtmlUtil.esc(t.getDiagnosis())).append("</td>")
                        .append("<td>").append(HtmlUtil.statusBadge(t.getStatus())).append("</td>")
                        .append("</tr>\n");
                }
            }
            body.append("    </tbody>\n  </table></div>\n</section>\n");
            body.append("</div>\n");

        } catch (SQLException e) {
            error = "Database connection error: " + e.getMessage();
            body.append("<section class=\"card\"><p class=\"empty\">Check <code>config/db.properties</code> and ensure MySQL is running.</p></section>");
        }

        resp.getWriter().write(HtmlUtil.renderPage("Dashboard", "dashboard", dbOk, null, error, body.toString()));
    }

    private String kpiCard(String label, String value, String colorClass, String href) {
        return "  <a class=\"kpi-card " + colorClass + "\" href=\"" + href + "\">\n"
                + "    <div class=\"kpi-label\">" + HtmlUtil.esc(label) + "</div>\n"
                + "    <div class=\"kpi-value\">" + HtmlUtil.esc(value) + "</div>\n"
                + "  </a>\n";
    }
}
