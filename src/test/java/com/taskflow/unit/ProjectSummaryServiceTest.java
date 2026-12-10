package com.taskflow.unit;

import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectSummaryServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project project = new Project(2L, "App Móvil", "Descripción", 1L, null);

    @Test
    void resumen_cuentaPorEstadoYCalculaVencidas() {
        LocalDate ayer = LocalDate.now().minusDays(1);
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea(1L, TaskStatus.TODO, ayer),
                tarea(2L, TaskStatus.TODO, null),
                tarea(3L, TaskStatus.IN_PROGRESS, LocalDate.now().plusDays(1)),
                tarea(4L, TaskStatus.DONE, ayer)));

        ProjectSummaryResponse esperado = new ProjectSummaryResponse(2L, "App Móvil", 4,
                Map.of(TaskStatus.TODO, 2L, TaskStatus.IN_PROGRESS, 1L, TaskStatus.DONE, 1L), 1);
        assertEquals(esperado, service.resumen(project));
    }

    @Test
    void resumen_proyectoSinTareas_devuelveCerosEnCadaEstado() {
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of());

        ProjectSummaryResponse esperado = new ProjectSummaryResponse(2L, "App Móvil", 0,
                Map.of(TaskStatus.TODO, 0L, TaskStatus.IN_PROGRESS, 0L, TaskStatus.DONE, 0L), 0);
        assertEquals(esperado, service.resumen(project));
    }

    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) {
        try {
            return new Task(id, "Tarea " + id, "Descripción", status, Priority.MED, 2L, 1L, dueDate);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba inválido", e);
        }
    }
}
