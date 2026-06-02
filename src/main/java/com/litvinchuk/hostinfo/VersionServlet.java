package com.litvinchuk.hostinfo;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Віддає метадані збірки, які згенерував наш Gradle-плагін
 * ({@code build-metadata.properties} лежить у classpath усередині WAR).
 *
 * <p>Це реальний кейс: на проді корисно бачити, який саме коміт і версія
 * зараз задеплоєні, без читання логів CI.</p>
 */
@WebServlet("/version")
public class VersionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader()
                .getResourceAsStream("build-metadata.properties")) {
            if (in != null) {
                props.load(in);
            }
        }

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Build Metadata</title></head><body>");
        out.println("<h1>Build Metadata</h1>");
        if (props.isEmpty()) {
            out.println("<p>build-metadata.properties не знайдено в classpath.</p>");
        } else {
            out.println("<table border='1' cellpadding='8'>");
            new TreeMap<>(props).forEach((k, v) ->
                    out.println("<tr><td><b>" + k + "</b></td><td>" + v + "</td></tr>"));
            out.println("</table>");
        }
        out.println("</body></html>");
    }
}
