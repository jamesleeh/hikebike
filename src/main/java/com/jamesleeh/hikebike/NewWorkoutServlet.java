package com.jamesleeh.hikebike;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;

@WebServlet("/workouts/new")
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 11 * 1024 * 1024)
public class NewWorkoutServlet extends HttpServlet {
	private static TimeProvider timeProvider = new SystemTimeProvider();
	private static CodeGenerator codeGenerator = new DefaultCodeGenerator();
	private static CodeVerifier verifier = new DefaultCodeVerifier(codeGenerator, timeProvider);
	private final String tbotpSecret;
	
    public NewWorkoutServlet() {
    	tbotpSecret = env("TBOTP_SECRET", "");
        if (tbotpSecret.isBlank()) throw new IllegalStateException("TBOTP_SECRET must be configured");
    }
	
	
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/new.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String tbotp = req.getParameter("tbotp");
        ServletConfig servConfig = getServletConfig();
		if (tbotp  == null || tbotp .isEmpty() || !verifyKeyValid(tbotp)) {
			servConfig.getServletContext().getRequestDispatcher("/otpError.jsp").include(req, res);
		} else {        
	        String type = req.getParameter("type"), date = req.getParameter("date");
	        String miles = req.getParameter("miles"), elevation = req.getParameter("elevationGain"), minutes = req.getParameter("minutes");
	        String location = req.getParameter("location"), comments = req.getParameter("comments");
	        String error = validate(type, date, miles, elevation, minutes, location);
	        var image = req.getPart("image");
	        if (error == null && (image == null || image.getSize() == 0)) error = "Choose a photo for this workout.";
	        if (error == null && (image.getContentType() == null || !image.getContentType().toLowerCase().startsWith("image/"))) error = "The upload must be an image.";
	        if (error != null) {
	            req.setAttribute("error", error); req.setAttribute("today", date);
	            req.setAttribute("form", new Workout(date != null && date.length() >= 4 ? date.substring(0,4) : "2027", "", type, date, miles, elevation, minutes, location, comments, "", ""));
	            req.getRequestDispatcher("/WEB-INF/views/new.jsp").forward(req, res); return;
	        }
	        String year = date.substring(0, 4), id = UUID.randomUUID().toString();
	        try {
	            String key;
	            try (var input = image.getInputStream()) {
	                key = ListServlet.app(req).upload(image.getSubmittedFileName(), image.getContentType(), input.readAllBytes());
	            }
	            ListServlet.app(req).store().save(new Workout(year, id, type, date, miles, elevation, minutes, location,
	                comments == null ? "" : comments.trim(), key, Instant.now().toString()));
	        } catch (RuntimeException ex) {
	            req.setAttribute("error", "The workout could not be saved. Check the AWS configuration and try again.");
	            req.setAttribute("today", date);
	            req.setAttribute("form", new Workout(year, "", type, date, miles, elevation, minutes, location, comments, "", ""));
	            req.getRequestDispatcher("/WEB-INF/views/new.jsp").forward(req, res); return;
	        }
	        res.sendRedirect(req.getContextPath() + "/workouts/" + year + "/" + id);
		}
    }
    private String validate(String type, String date, String miles, String elevation, String minutes, String location) {
        if (!"Bike".equals(type) && !"Hike".equals(type)) return "Choose Bike or Hike.";
        try { LocalDate.parse(date); } catch (Exception ex) { return "Enter a valid date."; }
        if (!positiveOrZero(miles) || !positiveOrZero(elevation) || !positiveOrZero(minutes)) return "Miles, elevation, and time must be zero or greater.";
        if (location == null || location.isBlank()) return "Enter a location.";
        return null;
    }
    private boolean positiveOrZero(String value) { try { return Double.parseDouble(value) >= 0 && Double.isFinite(Double.parseDouble(value)); } catch (Exception ex) { return false; } }
	
    private boolean verifyKeyValid(String otp) {
		return verifier.isValidCode("", otp);
	}
    
    private static String env(String key, String fallback) { String value = System.getenv(key); return value == null || value.isBlank() ? fallback : value; }

}
