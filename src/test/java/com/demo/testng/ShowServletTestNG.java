package com.demo.testng;

import com.demo.model.MovieShow;
import com.demo.model.User;
import com.demo.service.ShowService;
import com.demo.servlet.ShowServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho ShowServlet — bám sát BR-SHOW-01 và BR-SHOW-07.
 */
public class ShowServletTestNG {

    private ShowService showService;
    private ShowServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        showService = mock(ShowService.class);
        servlet = new ShowServlet(showService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"})
    public void testDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(showService, never()).findAll();
    }

    @Test(groups = {"regression"})
    public void testDoPostCreateShowSuccess() throws Exception {
        User admin = new User(1, "admin", "admin@cinema.vn", "Admin123", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("MV-010");
        when(req.getParameter("title")).thenReturn("Interstellar");
        when(req.getParameter("genre")).thenReturn("Sci-Fi");
        when(req.getParameter("ticketPrice")).thenReturn("120000");
        when(req.getParameter("seats")).thenReturn("100");
        when(showService.findAll()).thenReturn(List.of(
                new MovieShow(6, "MV-010", "Interstellar", 120_000, 100, "Sci-Fi")
        ));
        when(req.getRequestDispatcher("/WEB-INF/views/shows.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(showService).create("MV-010", "Interstellar", 120_000, 100, "Sci-Fi");
        verify(req).setAttribute(eq("success"), contains("Thêm suất chiếu mới thành công"));
        verify(dispatcher).forward(req, resp);
    }
}
