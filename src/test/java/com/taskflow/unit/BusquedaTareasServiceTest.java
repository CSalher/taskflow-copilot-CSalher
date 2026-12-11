package com.taskflow.unit;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusquedaTareasServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void buscarPorTitulo_ordenaPorTituloIgnorandoMayusculas() throws TaskValidationException {
        Task zeta = tarea(1L, "Zeta de API");
        Task alfa = tarea(2L, "alfa de API");
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zeta, alfa));

        assertEquals(List.of(alfa, zeta), service.buscarPorTitulo("api"));
    }

    @Test
    void buscarPorTitulo_recortaConsultaAntesDeLlamarAlRepositorio() throws TaskValidationException {
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());

        service.buscarPorTitulo("  api ");

        verify(repository).findByTitleContainingIgnoreCase("api");
    }

    @Test
    void buscarPorTitulo_null_lanzaValidacionSinConsultarRepositorio() {
        TaskValidationException exception = assertThrows(TaskValidationException.class,
                () -> service.buscarPorTitulo(null));

        assertEquals("El parámetro 'q' es obligatorio.", exception.getMessage());
        verify(repository, never()).findByTitleContainingIgnoreCase(anyString());
    }

    @Test
    void buscarPorTitulo_vacioTrasRecortar_lanzaValidacionSinConsultarRepositorio() {
        TaskValidationException exception = assertThrows(TaskValidationException.class,
                () -> service.buscarPorTitulo("   "));

        assertEquals("El parámetro 'q' es obligatorio.", exception.getMessage());
        verify(repository, never()).findByTitleContainingIgnoreCase(anyString());
    }

    private Task tarea(Long id, String titulo) throws TaskValidationException {
        return new Task(id, titulo, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
    }
}
