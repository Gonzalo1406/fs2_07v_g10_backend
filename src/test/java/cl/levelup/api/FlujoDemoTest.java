package cl.levelup.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:levelup_test;MODE=MariaDB;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password=",
    "app.jwt.secret=YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXowMTIzNDU=",
    "app.bootstrap-admin.email=admin@example.test", "app.bootstrap-admin.password=TestDemo2026!"
})
@AutoConfigureMockMvc
@org.springframework.test.context.TestExecutionListeners(org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class)
class FlujoDemoTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    // Permite verificar el flujo sin abrir sockets y sin el proveedor Surefire
    // cuando se trabaja en un entorno offline con las dependencias ya compiladas.
    public static void main(String[] args) throws Exception {
        var contexto = new org.springframework.test.context.TestContextManager(FlujoDemoTest.class);
        var test = new FlujoDemoTest();
        contexto.beforeTestClass();
        contexto.prepareTestInstance(test);
        var metodo = FlujoDemoTest.class.getDeclaredMethod("administradorPuedeEditarStock");
        contexto.beforeTestMethod(test, metodo);
        try { test.administradorPuedeEditarStock(); System.out.println("Flujo de administrador y stock: OK"); test.compraYPermisos(); System.out.println("Flujo de compra y roles: OK"); }
        finally { contexto.afterTestMethod(test, metodo, null); contexto.afterTestClass(); }
    }

    @Test void administradorPuedeEditarStock() throws Exception {
        var login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@example.test\",\"password\":\"TestDemo2026!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("ADMINISTRADOR")).andReturn();
        String token = mapper.readTree(login.getResponse().getContentAsString()).get("token").asText();
        var lista = mvc.perform(get("/api/v1/productos")).andExpect(status().isOk()).andReturn();
        var producto = mapper.readTree(lista.getResponse().getContentAsString()).get(0).deepCopy();
        var actualizado = (com.fasterxml.jackson.databind.node.ObjectNode) producto;
        actualizado.put("stock", 37);
        long id = actualizado.get("idProducto").asLong();
        mvc.perform(put("/api/v1/productos/{id}", id).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(37));
        mvc.perform(get("/api/v1/productos/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(37));
    }

    @Test void compraYPermisos() throws Exception {
        var registro = mvc.perform(post("/api/v1/usuarios/registro").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Cliente de prueba\",\"apellido\":\"Demo\",\"email\":\"cliente@example.test\",\"password\":\"ClientePrueba2026!\",\"fechaNacimiento\":\"2000-01-01\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE")).andReturn();
        long idUsuario = mapper.readTree(registro.getResponse().getContentAsString()).get("idUsuario").asLong();
        var login = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"cliente@example.test\",\"password\":\"ClientePrueba2026!\"}"))
            .andExpect(status().isOk()).andReturn();
        String cliente = mapper.readTree(login.getResponse().getContentAsString()).get("token").asText();
        var orden = mvc.perform(post("/api/v1/ordenes").header("Authorization","Bearer "+cliente).contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Cliente\",\"apellidos\":\"Demo\",\"correo\":\"cliente@example.test\",\"calle\":\"Calle demo 1\",\"region\":\"Metropolitana\",\"comuna\":\"Maipú\",\"items\":[{\"codigo\":\"JM001\",\"cantidad\":1}]}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.numero").isString()).andExpect(jsonPath("$.items[0].codigo").value("JM001")).andReturn();
        String numero = mapper.readTree(orden.getResponse().getContentAsString()).get("numero").asText();
        mvc.perform(get("/api/v1/ordenes/mias").header("Authorization","Bearer "+cliente)).andExpect(status().isOk()).andExpect(jsonPath("$[0].numero").value(numero));
        var adminLogin = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"admin@example.test\",\"password\":\"TestDemo2026!\"}")).andExpect(status().isOk()).andReturn();
        String admin=mapper.readTree(adminLogin.getResponse().getContentAsString()).get("token").asText();
        mvc.perform(patch("/api/v1/usuarios/{id}/rol",idUsuario).param("rol","VENDEDOR").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("VENDEDOR"));
        mvc.perform(get("/api/v1/ordenes").header("Authorization","Bearer "+cliente)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/auth/me").header("Authorization","Bearer "+cliente)).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("VENDEDOR"));
        var lista = mvc.perform(get("/api/v1/productos")).andExpect(status().isOk()).andReturn();
        var producto = mapper.readTree(lista.getResponse().getContentAsString()).get(0);
        mvc.perform(put("/api/v1/productos/{id}", producto.get("idProducto").asLong()).header("Authorization","Bearer "+cliente)
            .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(producto))).andExpect(status().isForbidden());
    }
}
