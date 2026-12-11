# Laboratorio DEV: fallo de arranque, rollback y evidencia en Floci

No requiere cuenta AWS, credenciales AWS, Terraform ni un despliegue. Requiere
Docker Engine con Compose v2, Git, Bash, OpenSSL, `jq` y GNU `timeout`. La primera
ejecución descarga imágenes y dependencias de compilación; los contenedores
en ejecución quedan en una red interna dedicada sin publicar puertos ni montar
el socket de Docker.

Desde la raíz:

```bash
bash labs/floci-rollback/run.sh
```

El script crea un proyecto Compose único y genera valores desechables en memoria.
No lee el `.env` de la aplicación y construye las imágenes solo con los
archivos de aplicación del commit en `HEAD`, sin copiar archivos locales. Al terminar intenta retirar sus contenedores,
volúmenes e imágenes de prueba. El workflow **CloudOps Lab** ejecuta la misma
entrada y conserva los resultados PASS en el log del trabajo.

## Qué se comprueba

1. La imagen base de Spring Boot y el frontend Next.js arrancan con PostgreSQL.
   El probe comprueba el health de Spring y que Next.js entregue la página de
   login. Registra una cuenta ficticia, inicia sesión por la API con contraseña,
   publica con el token recibido y verifica que se pueda releer el ID y contenido.
2. Una segunda imagen del mismo código, con un ID distinto, recibe una
   configuración inválida de servidor. Se comprueba que el contenedor salga con
   código 1, que Spring reporte el error esperado de `server.port` y que no
   pase el probe de readiness. Se simula una falla de configuración, no una
   regresión binaria ni un ataque.
3. Se recrea solo el backend desde la imagen base exacta. Se espera readiness y
   se verifica por API que el mismo registro siga presente, sin recrear
   el contenedor ni el volumen PostgreSQL. Esto ejercita continuidad de datos
   durante el reemplazo del backend, no backups ni recuperación de la base.
4. Se escriben y leen en CloudWatch Logs **emulado** tres marcadores sintéticos:
   `baseline-ready`, `candidate-failed`, `rollback-ready`. Solo incluyen fase
   e ID de imagen. Floci recibe las llamadas en su propia interfaz loopback;
   la firma usa valores ficticios del emulador, nunca credenciales AWS.

Este laboratorio no modifica la demo estática. La comprobación de la ruta web
es HTTP, no un test de navegador autenticado; el flujo de la interfaz sigue en
el job **Community flow in Chromium**. No valida CloudWatch, ECS, RDS, IAM ni
un despliegue en AWS reales. El paso siguiente, si se aprueba, es codificar
y validar por separado esa infraestructura en DEV.
