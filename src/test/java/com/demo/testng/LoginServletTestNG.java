package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho LoginServlet — bám sát BR-AUTH-01 và BR-AUTH-02.
 */
public class LoginServletTestNG {

    private AuthService authService;
    private LoginServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        servlet = new LoginServlet(authService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"})
    public void testDoGetWhenNotLoggedInForwardsToLoginJsp() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"})
    public void testDoGetWhenAlreadyLoggedInShouldRedirectToShows() throws Exception {
        // BR-AUTH-01: Nếu đã đăng nhập mà gọi GET /login phải redirect sang /shows (Phát hiện Seeded Bug #2)
        User activeUser = new User(1, "admin", "admin@cinema.vn", "Admin123", "ADMIN", true);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(activeUser);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/shows");
    }

    @Test(groups = {"smoke"})
    public void testDoPostLoginSuccessCreatesSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@cinema.vn", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/shows");
    }

    @Test(groups = {"regression"})
    public void testDoPostLoginInvalidShowsError() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("wrong");
        when(authService.login("admin", "wrong")).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), contains("không đúng"));
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void testDoPostLockedAccountShowsError() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
    }
}
