# Proyecto final · Semana 3 · GitHub Copilot

**Alumno:** `Carla Itzel Salazar Hernandez` · **Usuario de GitHub:** `CSalher`

## 1. Qué construí

| | Feature | Especificación |
|---|---|---|
| [X] | `GET /tasks/search?q=` — buscar tareas por título | [`specs/search.md`](../specs/search.md) |

## 2. El pull request

- **URL del PR (mergeado):** `https://github.com/CSalher/taskflow-copilot-CSalher/pull/5`
- **Commit del merge en `main`:** `3f206df Merge pull request #4 from CSalher/dia4-equipo`
- **Comentarios de Copilot code review:** `1`

## 3. Cómo lo hice


| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/search` y copié la spec a `specs/` | `git log --oneline main..feature/search` (antes del merge) |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully`) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto:`) |
| Tests | `mvn test` en verde | `Tests run: 79, Failures: 0, Errors: 0,
Skipped: 0` |
| Comprobación REST | `verificar.ps1` con `casos-search.ps1` | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR |

## 4. Qué hizo el agente y qué corregí yo


| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|
| 1 | `` |

**Lo que el agente hizo bien a la primera** (una o dos líneas): ``

## 5. Comprobaciones REST

```text
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
App detenida (PID 18900).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 8/8 OK
```

## 6. Créditos de la semana

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `$3.41  337 Ai credits` |
| Implementación con la skill (`AI Credits` del PF-2) | `0.95` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `0.42` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `0` |
