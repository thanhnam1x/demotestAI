package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho RegisterServlet và LogoutServlet — bám sát BR-AUTH-03 đến BR-AUTH-05.
 */
public class RegisterAndLogoutServletTestNG {

    private AuthService authService;
    private RegisterServlet registerServlet;
    private LogoutServlet logoutServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        registerServlet = new RegisterServlet(authService);
        logoutServlet = new LogoutServlet(authService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"})
    public void testRegisterPostSuccessForwardsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("member99");
        when(req.getParameter("email")).thenReturn("member99@cinema.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("member99", "member99@cinema.vn", "Pass123", "Pass123"))
                .thenReturn(new User(10, "member99", "member99@cinema.vn", "Pass123", "USER", true));
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        registerServlet.doPost(req, resp);

        verify(req).setAttribute(eq("success"), contains("Đăng ký thành công"));
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void testRegisterPostInvalidPreservesInputAndForwardsBack() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("ab@cinema.vn");
        when(req.getParameter("password")).thenReturn("Pass123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("ab", "ab@cinema.vn", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập phải từ 3–20 ký tự"));
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        registerServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập phải từ 3–20 ký tự");
        verify(req).setAttribute("username", "ab");
        verify(req).setAttribute("email", "ab@cinema.vn");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"smoke"})
    public void testLogoutInvalidatesSessionAndRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(session);

        logoutServlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
