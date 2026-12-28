package com.vetclinic.web;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Shared HTML escaping, layout rendering, and badge helpers for javax.servlet pages.
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    public static String esc(Object value) {
        if (value == null) {
            return "";
        }
        String s = String.valueOf(value);
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String urlEncode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    public static String formatMoney(BigDecimal value) {
        return value == null ? "0.00" : String.format("%.2f", value);
    }

    public static String statusBadge(String status) {
        if (status == null) {
            return "";
        }
        String cls = switch (status) {
            case "Completed" -> "badge-completed";
            case "In Progress" -> "badge-progress";
            case "Scheduled" -> "badge-scheduled";
            case "Cancelled" -> "badge-cancelled";
            default -> "badge-default";
        };
        return "<span class=\"badge " + cls + "\">" + esc(status) + "</span>";
    }

    public static String renderPage(String pageTitle, String activeTab, boolean dbConnected,
                                    String msg, String err, String bodyHtml) {
        String dbPill = dbConnected
                ? "<span class=\"db-pill db-ok\">&#9679; MySQL Connected</span>"
                : "<span class=\"db-pill db-err\">&#9679; DB Disconnected</span>";

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n")
          .append("<meta charset=\"UTF-8\">\n")
          .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n")
          .append("<title>").append(esc(pageTitle)).append(" | Veterinary Clinic Management System</title>\n")
          .append("<link rel=\"stylesheet\" href=\"/assets/style.css\">\n")
          .append("</head>\n<body>\n")
          .append("<header class=\"topbar\">\n")
          .append("  <div class=\"topbar-inner\">\n")
          .append("    <div class=\"brand\">\n")
          .append("      <div class=\"brand-title\">Veterinary Clinic Management System</div>\n")
          .append("      <div class=\"brand-sub\">Domain: Community and Services &bull; javax.servlet &bull; JDBC &bull; MySQL</div>\n")
          .append("    </div>\n")
          .append("    ").append(dbPill).append("\n")
          .append("  </div>\n")
          .append("  <nav class=\"navbar\">\n")
          .append("    <div class=\"navbar-inner\">\n")
          .append(navLink("/dashboard", "Dashboard", "dashboard".equals(activeTab)))
          .append(navLink("/owners", "Owners", "owners".equals(activeTab)))
          .append(navLink("/pets", "Patients / Pets", "pets".equals(activeTab)))
          .append(navLink("/treatments", "Treatments", "treatments".equals(activeTab)))
          .append("    </div>\n")
          .append("  </nav>\n")
          .append("</header>\n")
          .append("<main class=\"container\">\n");

        if (msg != null && !msg.isBlank()) {
            sb.append("<div class=\"alert alert-ok\">").append(esc(msg)).append("</div>\n");
        }
        if (err != null && !err.isBlank()) {
            sb.append("<div class=\"alert alert-err\">").append(esc(err)).append("</div>\n");
        }

        sb.append(bodyHtml)
          .append("</main>\n")
          .append("<footer class=\"footer\">Veterinary Clinic Management System &bull; Java 21 + javax.servlet (Tomcat 9) + JDBC + MySQL</footer>\n")
          .append("</body>\n</html>\n");
        return sb.toString();
    }

    private static String navLink(String href, String label, boolean active) {
        return "      <a href=\"" + href + "\" class=\"nav-link" + (active ? " active" : "") + "\">"
                + esc(label) + "</a>\n";
    }
}
