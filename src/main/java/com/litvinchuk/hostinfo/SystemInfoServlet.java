package com.litvinchuk.hostinfo;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

/**
 * Віддає інформацію про хост і JVM, на якому крутиться сервіс.
 */
@WebServlet("/system")
public class SystemInfoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Runtime runtime = Runtime.getRuntime();
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>System Info</title></head><body>");
        out.println("<h1>System Information</h1>");
        out.println("<table border='1' cellpadding='8'>");
        row(out, "OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        row(out, "Architecture", System.getProperty("os.arch"));
        row(out, "CPU Cores", String.valueOf(runtime.availableProcessors()));
        row(out, "System Load Average", String.format("%.2f", osBean.getSystemLoadAverage()));
        row(out, "JVM Total Memory", formatBytes(runtime.totalMemory()));
        row(out, "JVM Free Memory", formatBytes(runtime.freeMemory()));
        row(out, "JVM Max Memory", formatBytes(runtime.maxMemory()));
        row(out, "Java Version", System.getProperty("java.version"));
        row(out, "User", System.getProperty("user.name"));
        out.println("</table>");
        out.println("<p><a href='version'>build metadata</a></p>");
        out.println("</body></html>");
    }

    private void row(PrintWriter out, String label, String value) {
        out.println("<tr><td><b>" + label + "</b></td><td>" + value + "</td></tr>");
    }

    private String formatBytes(long bytes) {
        return String.format("%d MB", bytes / (1024 * 1024));
    }
}
