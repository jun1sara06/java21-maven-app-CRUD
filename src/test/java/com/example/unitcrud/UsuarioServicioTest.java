package com.example.unitcrud;

import com.example.dao.UsuarioDao;
import com.example.excepcion.EmailDuplicadoException;
import com.example.excepcion.UsuarioNoEncontradoException;
import com.example.modelo.Usuario;
import com.example.servicio.UsuarioServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UsuarioServicioTest {

    @Mock
    private UsuarioDao usuarioDao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    private Map<Long, Usuario> baseDatosFake;
    private AtomicLong secuenciaId;

    @BeforeEach
    void setUp() {
        baseDatosFake = new HashMap<>();
        secuenciaId = new AtomicLong(1L);

        lenient().when(usuarioDao.save(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario u = invocacion.getArgument(0);
            if (u.getId() == null) {
                u.setId(secuenciaId.getAndIncrement());
            }
            baseDatosFake.put(u.getId(), u);
            return u;
        });

        lenient().when(usuarioDao.findById(anyLong())).thenAnswer(invocacion -> {
            Long id = invocacion.getArgument(0);
            return Optional.ofNullable(baseDatosFake.get(id));
        });

        lenient().when(usuarioDao.findByEmail(anyString())).thenAnswer(invocacion -> {
            String email = invocacion.getArgument(0);
            return baseDatosFake.values().stream()
                    .filter(u -> u.getEmail() != null && u.getEmail().equals(email))
                    .findFirst();
        });

        lenient().when(usuarioDao.findAll()).thenAnswer(invocacion -> new ArrayList<>(baseDatosFake.values()));

        lenient().when(usuarioDao.deleteById(anyLong())).thenAnswer(invocacion -> {
            Long id = invocacion.getArgument(0);
            return baseDatosFake.remove(id) != null;
        });
    }

    private void assertUsuarioIgual(Usuario esperado, Usuario actual) {
        assertAll(
                () -> assertThat(actual.getId()).isEqualTo(esperado.getId()),
                () -> assertThat(actual.getNombre()).isEqualTo(esperado.getNombre()),
                () -> assertThat(actual.getEmail()).isEqualTo(esperado.getEmail()),
                () -> assertThat(actual.getPassword()).isEqualTo(esperado.getPassword()),
                () -> assertThat(actual.isActivo()).isEqualTo(esperado.isActivo()));
    }

    @Test
    void crearUsuarioCaminoFeliz() {
        Usuario resultado = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");

        Usuario esperado = new Usuario(1L, "Ana Lopez", "ana@correo.com", "secreto123", true);
        assertUsuarioIgual(esperado, resultado);
        assertThat(baseDatosFake).containsKey(1L);
        verify(usuarioDao).save(any(Usuario.class));
    }

    @Test
    void crearUsuarioCorreoYaExisteNoFeliz() {
        usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");
        clearInvocations(usuarioDao);

        assertThrows(EmailDuplicadoException.class,
                () -> usuarioServicio.crear("Otra Ana", "ana@correo.com", "clave456"));

        assertThat(baseDatosFake).hasSize(1);
        verify(usuarioDao, never()).save(any(Usuario.class));
    }

    @Test
    void borrarUsuarioCaminoFeliz() {
        Usuario creado = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");
        clearInvocations(usuarioDao);

        usuarioServicio.borrar(creado.getId());

        assertThat(baseDatosFake).doesNotContainKey(creado.getId());
        verify(usuarioDao).deleteById(creado.getId());
    }

    @Test
    void borrarUsuarioNoExisteNoFeliz() {
        assertThrows(UsuarioNoEncontradoException.class, () -> usuarioServicio.borrar(99L));

        verify(usuarioDao).deleteById(99L);
    }

    @Test
    void actualizarPasswordCaminoFeliz() {
        Usuario creado = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "vieja123");
        clearInvocations(usuarioDao);

        Usuario actualizado = usuarioServicio.actualizarPassword(creado.getId(), "nueva456");

        Usuario esperado = new Usuario(creado.getId(), "Ana Lopez", "ana@correo.com", "nueva456", true);
        assertUsuarioIgual(esperado, actualizado);
        assertThat(baseDatosFake.get(creado.getId()).getPassword()).isEqualTo("nueva456");
        verify(usuarioDao).save(creado);
    }

    @Test
    void actualizarPasswordNoExisteNoFeliz() {
        assertThrows(UsuarioNoEncontradoException.class, () -> usuarioServicio.actualizarPassword(99L, "nueva456"));

        verify(usuarioDao, never()).save(any(Usuario.class));
    }

    @Test
    void buscarPorEmailCaminoFeliz() {
        Usuario creado = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");
        clearInvocations(usuarioDao);

        Usuario encontrado = usuarioServicio.buscarPorEmail("ana@correo.com");

        assertUsuarioIgual(creado, encontrado);
        verify(usuarioDao).findByEmail("ana@correo.com");
    }

    @Test
    void buscarPorIdCaminoFeliz() {
        Usuario creado = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");
        clearInvocations(usuarioDao);

        Usuario encontrado = usuarioServicio.buscarPorId(creado.getId());

        assertUsuarioIgual(creado, encontrado);
        verify(usuarioDao).findById(creado.getId());
    }

    @Test
    void buscarTodosCaminoFeliz() {
        Usuario u1 = usuarioServicio.crear("Ana Lopez", "ana@correo.com", "secreto123");
        Usuario u2 = usuarioServicio.crear("Luis Perez", "luis@correo.com", "clave789");
        List<Usuario> esperados = List.of(u1, u2);
        clearInvocations(usuarioDao);

        List<Usuario> resultado = usuarioServicio.buscarTodos();

        assertThat(resultado).hasSize(esperados.size());
        for (int i = 0; i < esperados.size(); i++) {
            assertUsuarioIgual(esperados.get(i), resultado.get(i));
        }
        verify(usuarioDao).findAll();
    }
}