package com.clinicmanager.controller;

import com.clinicmanager.dto.SlotDTO;
import com.clinicmanager.service.TimeSlotService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet(urlPatterns = {"/api/slots"})
public class SlotServlet extends HttpServlet {

    private final TimeSlotService timeSlotService = new TimeSlotService();
    private final ObjectMapper mapper = new ObjectMapper();

    public SlotServlet() {
        mapper.registerModule(new JavaTimeModule());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String doctorIdStr = request.getParameter("doctorId");
        String dateStr = request.getParameter("date");

        if (doctorIdStr == null || dateStr == null || doctorIdStr.isEmpty() || dateStr.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\": \"doctorId et date requis.\"}");
            return;
        }

        try {
            Long doctorId = Long.parseLong(doctorIdStr);
            LocalDate date = LocalDate.parse(dateStr);

            List<SlotDTO> slots = timeSlotService.generateAvailableSlots(doctorId, date, LocalDateTime.now());
            response.getWriter().write(mapper.writeValueAsString(slots));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
