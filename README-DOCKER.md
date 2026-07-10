# MongoDB en Docker: error de credenciales al levantar la app

Guía de referencia (reutilizable en otros proyectos) sobre el error típico:

```
com.mongodb.MongoSecurityException: Exception authenticating ...
Authentication failed
```

que aparece al levantar la aplicación Java contra un MongoDB en Docker, y que
además se manifiesta de forma intermitente ("al hacer un cambio en vivo se rompe").

## Causa raíz

Las variables de entorno `MONGO_INITDB_ROOT_USERNAME` / `MONGO_INITDB_ROOT_PASSWORD`
de la imagen oficial de Mongo **solo se ejecutan una vez**: la primera vez que el
contenedor arranca con el directorio `/data/db` completamente vacío. Ese directorio
está respaldado por el volumen `mongo-data` de `docker-compose.yaml`.

Esto significa que:

- Si el volumen `mongo-data` ya existía (de una prueba anterior, con otro usuario/clave
  o incluso sin autenticación), al cambiar las credenciales en `docker-compose.yaml`
  **Mongo las ignora silenciosamente**: no hay ningún error en `docker compose up`,
  el contenedor arranca "normal", pero el usuario `admin` con la clave `admin123`
  que espera tu `application.properties` nunca se creó (o tiene otra clave).
- La app entonces falla con `Authentication failed`, aunque a simple vista la
  configuración de `docker-compose.yaml` y `application.properties` coincidan.
- Como el contenedor sigue "arriba" y el `healthcheck` original solo hacía
  `db.adminCommand({ping:1})` **sin autenticarse** (el comando `ping` no requiere
  auth en Mongo), Docker lo reportaba como `healthy` aunque las credenciales
  configuradas no funcionaran realmente. Es un falso positivo que oculta el problema.

## Qué se corrigió

1. **`docker-compose.yaml` — healthcheck real con autenticación**
   Antes:
   ```yaml
   test: ["CMD","mongosh","--eval","db.adminCommand({ping:1})"]
   ```
   Ahora:
   ```yaml
   test: ["CMD","mongosh","-u","admin","-p","admin123","--authenticationDatabase","admin","--eval","db.adminCommand({ping:1})"]
   ```
   Así, si las credenciales no funcionan, el contenedor se marca como `unhealthy`
   de inmediato en vez de dar un falso "todo bien".

2. **Comentario explícito junto al volumen** advirtiendo que
   `MONGO_INITDB_ROOT_*` solo aplica en un volumen vacío, para que el problema
   se detecte al leer el archivo y no solo cuando ya falló.

3. **`container_name` y `restart: unless-stopped` en `mongo-express`**
   para que su comportamiento sea consistente con el servicio `mongodb`.

## Solución inmediata (para tu entorno actual)

El volumen `mongo-data` de tu máquina probablemente ya tiene datos con
credenciales distintas a `admin` / `admin123`. Hay que recrearlo vacío:

```bash
# 1. Bajar los contenedores Y borrar el volumen (pierdes los datos de Mongo local)
docker compose down -v

# 2. Levantar de nuevo: esta vez sí se ejecuta MONGO_INITDB_ROOT_* sobre un volumen vacío
docker compose up -d

# 3. Verificar que el healthcheck queda "healthy" (ya autentica de verdad)
docker compose ps

# 4. (Opcional) Verificar manualmente la autenticación
docker exec -it biblioteca-mongo mongosh -u admin -p admin123 --authenticationDatabase admin --eval "db.adminCommand({ping:1})"
```

Si no puedes perder los datos existentes, la alternativa es conectarte al Mongo
ya en marcha y crear/actualizar el usuario manualmente en lugar de tocar
`MONGO_INITDB_ROOT_*`:

```bash
docker exec -it biblioteca-mongo mongosh --eval '
db.getSiblingDB("admin").createUser({
  user: "admin",
  pwd: "admin123",
  roles: [{ role: "root", db: "admin" }]
})'
```

> Si el usuario ya existe y solo cambió la clave, usa `updateUser` en vez de `createUser`.

## Checklist para depurar este tipo de error en cualquier proyecto

- [ ] ¿El `healthcheck` del contenedor de Mongo se autentica de verdad, o solo hace `ping`?
      Un `ping` sin auth puede reportar `healthy` con credenciales rotas.
- [ ] ¿Cambiaste `MONGO_INITDB_ROOT_USERNAME/PASSWORD` con el volumen ya creado?
      Si sí, esas variables se ignoran hasta que borres el volumen.
- [ ] ¿La URI de conexión de la app incluye `authSource=admin`? El usuario root de
      `MONGO_INITDB_ROOT_*` se crea en la base `admin`, no en la base de la app.
      (`spring.data.mongodb.uri=mongodb://user:pass@host:puerto/miDB?authSource=admin`)
- [ ] `docker logs <contenedor-mongo>` — en el primer arranque con volumen vacío debe
      aparecer `Successfully added user: { "user" : "admin" ... }`. Si no aparece,
      el volumen no estaba vacío y las credenciales activas son otras.
- [ ] `docker volume ls` / `docker volume inspect <volumen>` para confirmar si el
      volumen es nuevo o viene de una ejecución anterior.
- [ ] Si usas `depends_on`, usa `condition: service_healthy` (no solo `service_started`)
      para que los servicios dependientes esperen a que Mongo esté realmente listo
      y autenticado, no solo "arrancado".

## Buena práctica para nuevos proyectos

Para evitar este problema desde el inicio:

- Nunca reutilices un volumen de Mongo entre distintos set de credenciales sin
  documentarlo (o usa `docker compose down -v` como parte del reset del entorno
  de desarrollo).
- Haz que el `healthcheck` autentique con las mismas credenciales que usará la
  aplicación, no un comando sin auth — así el estado `healthy`/`unhealthy` de
  Docker es una señal fiable.
- Mantén sincronizadas las credenciales entre `docker-compose.yaml` y el
  `application.properties`/`application.yml` de la app (mismo usuario, clave,
  base de datos y `authSource`).
