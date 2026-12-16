# engineering-flow-mcp

Servidor MCP (Spring Boot + Spring AI) que guía a la IA de cada programador (Claude Code, Codex, Cursor…) por un flujo de ingeniería común: entender la tarea antes de programar, acordar un diseño corto, trabajar en partes pequeñas con tests y terminar en un PR fácil de revisar. Todos los proyectos de la empresa usan las mismas reglas, escritas en markdown.

El servidor **solo lee** las reglas (ficheros markdown de [rules/](rules/)). No programa, no ejecuta nada y no escribe en ningún sitio: la IA de cada programador escribe el código y ejecuta los comandos en su ordenador.

## El flujo

```mermaid
flowchart TD
    eng((Desarrollador)) -->|idea| grill[Preguntar la especificación:<br/>solo lectura, 4 preguntas de casos límite]
    grill -->|lee| ctx[Reglas de la empresa<br/>markdown, solo lectura]
    grill --> doc[Documento de diseño de 15 líneas,<br/>acordado antes de tocar código]
    doc --> wt[Rama aparte:<br/>la principal sigue limpia]
    wt --> ok{¿Especificación<br/>aprobada?}
    ok -->|no| doc
    ok -->|sí| agent[La IA programa una parte vertical + tests]
    agent --> ci[Compilar + tests + lint]
    ci -->|falla: lo arregla| agent
    ci -->|pasa| pr[PR pequeño:<br/>5 min de revisión humana]
    pr --> eng
```

1. **Contexto**: la IA lee las reglas generales y las de su tecnología.
2. **Preguntas**: lee el proyecto sin tocar nada y hace al programador 4 preguntas difíciles sobre casos límite.
3. **Diseño**: con las respuestas, un diseño de 15 líneas que el programador aprueba antes de tocar código.
4. **Partir**: si el cambio es grande, un plan de partes verticales pequeñas, cada una con su diseño, rama, tests y PR.
5. **Programar**: una parte, con sus tests, en su propia rama.
6. **Comprobar**: compilar, tests y lint, hasta que todo pase.
7. **Revisar**: contra el diseño, y un PR pequeño que una persona revisa en 5 minutos.

## Arquitectura

```mermaid
flowchart TB
    subgraph pc[Máquina de cada programador]
        ai[Su IA: Claude Code, Codex…]
        code[Código del proyecto]
    end
    subgraph srv[Servidor MCP central, abierto sin cuenta, solo lectura · Spring Boot 3.5 + Spring AI, HTTP]
        t1[Dar el contexto]
        t2[Preguntar la especificación]
        t3[Plantilla del diseño]
        t4[Partir un cambio grande]
        t5[Decir qué comandos comprueban:<br/>compilar, tests, lint]
        t6[Revisar contra el diseño]
        rules[(Reglas markdown<br/>de toda la empresa)]
    end
    ai -->|usa por HTTP| t1
    t1 -->|lee| rules
    ai -->|programa y lanza los comandos| code
```

## Herramientas

| Herramienta | Qué da | Lee |
| --- | --- | --- |
| `get_context` | Reglas generales; con `stack`, también las de esa tecnología. Sin `stack`, la lista de tecnologías | `general.md`, `stacks/<stack>/rules.md` |
| `get_spec_questions` | Cómo preguntar la especificación | `steps/spec-questions.md` |
| `get_design_template` | La plantilla del diseño | `steps/design-template.md` |
| `get_split_guide` | Cómo partir un cambio grande | `steps/split-change.md` |
| `get_check_commands` | Los comandos de compilar, tests y lint de una tecnología | `stacks/<stack>/commands.md` |
| `get_review_checklist` | Cómo revisar contra el diseño | `steps/review-checklist.md` |

## Arrancarlo

Necesita Java 17 y Maven.

```bash
mvn spring-boot:run
```

Escucha en `http://localhost:8080/mcp` (MCP por HTTP, *streamable*). Para un servidor:

```bash
mvn package
java -jar target/engineering-flow-mcp-0.1.0.jar --engineering-flow.rules-folder=/ruta/a/rules
```

**Va abierto, sin cuentas:** ponlo solo dentro de la red de la empresa, nunca en internet.

## Conectar la IA

Claude Code (`.mcp.json` en la raíz del proyecto):

```json
{
  "mcpServers": {
    "engineering-flow": {
      "type": "http",
      "url": "http://<servidor>:8080/mcp"
    }
  }
}
```

o desde la terminal:

```bash
claude mcp add --transport http engineering-flow http://<servidor>:8080/mcp
```

Codex (`~/.codex/config.toml`):

```toml
[mcp_servers.engineering-flow]
url = "http://<servidor>:8080/mcp"
```

Cualquier otro cliente MCP con transporte HTTP sirve igual.

## Escribir las reglas

[rules/](rules/) viene con la estructura y los ficheros **vacíos**: cada empresa escribe las suyas. Valen para toda la empresa y cambiar una regla es un PR a este repositorio. El servidor lee los ficheros en cada llamada: un cambio se sirve sin reiniciar.

```
rules/
├─ general.md                  arquitectura y convenciones comunes
├─ stacks/
│  ├─ spring-boot/
│  │  ├─ rules.md              reglas de esa tecnología
│  │  └─ commands.md           cómo compilar, probar y pasar el lint
│  └─ angular/
│     ├─ rules.md
│     └─ commands.md
└─ steps/
   ├─ spec-questions.md        cómo preguntar la especificación
   ├─ design-template.md       la plantilla del diseño
   ├─ split-change.md          cómo partir un cambio grande
   └─ review-checklist.md      cómo revisar contra el diseño
```

- **Una regla:** edita el markdown.
- **Una tecnología nueva:** crea `rules/stacks/<nombre>/` con `rules.md` y `commands.md`. No hay que tocar código.
- **Un paso nuevo del flujo:** un markdown en `rules/steps/`, su entrada en `Step` y su herramienta en `StepGuideTools`.

## Tests

```bash
mvn test
```

`CompanyRulesTest` comprueba que la carpeta `rules/` real tiene todos sus ficheros: si una tecnología o un paso se añade sin ellos, falla ahí. `McpServerTest` arranca el servidor y le habla por HTTP como lo hace la IA, con las reglas de prueba de `src/test/resources/rules`.

## Estructura

```
rules/                               reglas de la empresa (markdown)
src/main/java/…/rules/               RuleLibrary: lee rules/, nunca escribe
src/main/java/…/tools/               las herramientas MCP
src/main/resources/application.yml   puerto, carpeta de reglas e instrucciones para la IA
src/test/java/…                      tests
src/test/resources/rules/            reglas de prueba para los tests
```
