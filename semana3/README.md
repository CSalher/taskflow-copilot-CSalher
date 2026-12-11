# Proyecto final · Semana 3 · GitHub Copilot

**Alumno:** `Carla Itzel Salazar Hernandez` · **Usuario de GitHub:** `CSalher`

## 1. Qué construí

| | Feature | Especificación |
|---|---|---|
| [X] | `GET /tasks/search?q=` — buscar tareas por título | [`specs/search.md`](../specs/search.md) |

## 2. El pull request

- **URL del PR (mergeado):** `https://github.com/CSalher/taskflow-copilot-CSalher/pull/5`
- **Commit del merge en `main`:** `5ef0c0e Merge pull request #5 from CSalher/feature/search`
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
| 1 | `BusquedaTareasControllerTest no probaba q=API, la búsqueda sin resultados (200 []) ni la petición sin token (401)` | `el agente revisor (semana3/revision.md)` | `agregué esos tests en el commit 8f3718a`

| 2 | ` La prueba no verifica el ordenamiento de títulos de API que no distingue entre mayúsculas y minúsculas` | `copilot` | `cambié desde VS Code Alfa de API por alfa de API (con minúscula), corrí mvn test y confirmo que sigue en verde.`

**Lo que el agente hizo bien a la primera** (una o dos líneas): `implementó el endpoint con la skill siguiendo la spec sin tocar los tests que ya existían.`

## 5. Comprobaciones REST

```text
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    GET /tasks/search?q=api devuelve 9 y 5, en ese orden
[OK]    GET /tasks/search?q=API devuelve lo mismo (no distingue mayúsculas)
[OK]    GET /tasks/search?q=zzz devuelve 200 con []
[OK]    GET /tasks/search?q=(espacios) responde 400 con el mensaje de la spec
[OK]    GET /tasks/search sin q responde 400 con el mensaje de la spec
[OK]    GET /tasks/search sin token responde 401
App detenida (PID 26436).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 14/14 OK
```

## 6. Créditos de la semana

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `$3.41  337 Ai credits` |
| Implementación con la skill (`AI Credits` del PF-2) | `0.95` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `0.91` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `0` |
