package jdr.ms_security.Interceptors;

import jdr.ms_security.Exceptions.SecurityExceptionPers;
import jdr.ms_security.Services.ValidatorsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityInterceptorTest {

    @Mock
    private ValidatorsService validatorService;

    @InjectMocks
    private SecurityInterceptor interceptor;

    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void permiteElRegistroSinValidarPermisos() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/users");

        assertTrue(interceptor.preHandle(request, response, new Object()));
        verifyNoInteractions(validatorService);
    }

    @Test
    void permiteElAccesoCuandoElUsuarioTienePermiso() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users");
        when(validatorService.validationRolePermission(request, "/api/users", "GET")).thenReturn(true);

        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void bloqueaElAccesoCuandoElUsuarioNoTienePermiso() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users");
        when(validatorService.validationRolePermission(request, "/api/users", "GET")).thenReturn(false);

        assertThrows(SecurityExceptionPers.class,
                () -> interceptor.preHandle(request, response, new Object()));
    }
}
