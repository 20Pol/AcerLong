# AcerLong VWS – Sistema Web de Gestión de Almacén (WMS)

Aplicación web del proyecto final de **Sistemas de Información Empresarial**: WMS para el Centro de
Distribución de Corporación Aceros Arequipa en Arequipa (Variante de Uchumayo km 5.5).

**Tecnologías:** Java 21 · Spring Boot 4.2 (Spring MVC, Spring Data JPA, Spring Security, Validation,
Actuator, DevTools) · Thymeleaf · MySQL 8 · Bootstrap 5 · html5-qrcode · Chart.js · Lombok · Maven.

## 1. Requisitos

- JDK 21
- MySQL 8.x (local o con Docker)
- Conexión a internet en el navegador (Bootstrap, Chart.js y las librerías QR se cargan desde CDN)

## 2. Base de datos

Opción A – Docker (recomendado):

```bash

docker compose up -d        # MySQL 8.4 en localhost:3306, usuario root / clave root
```

Opción B – MySQL instalado: la aplicación crea la base `acerlong_vws` automáticamente
(`createDatabaseIfNotExist=true`). Si su usuario/clave no es `root/root`, cambie
`spring.datasource.username` y `spring.datasource.password` en `src/main/resources/application.properties`
o use variables de entorno:

```bash
# Windows PowerShell
$env:DB_USER="root"; $env:DB_PASS="su_clave"
# Linux / macOS
export DB_USER=root DB_PASS=su_clave
```

Las tablas se crean solas a partir de las entidades JPA (`spring.jpa.hibernate.ddl-auto=update`).

## 3. Ejecutar

En Windows, inicia el motor de base de datos y ejecuta estos comandos desde PowerShell en la carpeta del proyecto. Si Maven no encuentra Java, configura `JAVA_HOME` para esta terminal. El ejemplo usa el JDK incluido con Android Studio en este equipo. Ajusta la ruta si tu JDK está en otra carpeta.

```powershell
$env:JAVA_HOME = 'D:\Android Studio\jbr'
# Si usas MariaDB de XAMPP, inicia MySQL en su panel y ejecuta esta línea:
# $env:DB_URL = 'jdbc:mariadb://127.0.0.1:3306/acerlong_vws'
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

Abrir http://localhost:8080

La primera vez se cargan **datos de demostración** (usuarios, productos, zonas con racks, clientes,
2 recepciones ubicadas, 1 despacho con guía y 1 pedido pendiente). Para no cargarlos, poner
`acerlong.datos-demo=false` antes del primer arranque. Para empezar de cero, borre la base:
`DROP DATABASE acerlong_vws;`

### Usuarios de prueba (contraseña: `acerlong123`)

| Usuario      | Rol                       | Qué puede hacer |
|--------------|---------------------------|-----------------|
| `admin`      | Administrador             | Todo, usuarios y auditoría |
| `jefe`       | Jefe de almacén           | Todo lo operativo, maestros, aprobar ajustes |
| `jperez`     | Recepcionista             | Recepción, pesaje, lotes, etiquetas QR, ubicar |
| `lquispe`    | Operador de almacén       | Ubicar lotes, traslados, picking, conteos |
| `mrojas`     | Auxiliar de despacho      | Pedidos, picking, despacho y guía |
| `controller` | Controller de inventario  | Conteos cíclicos, kárdex, trazabilidad, reportes |

## 4. Recorrido sugerido (demo)

1. **Recepción** (`jperez`): abrir la recepción en patio → registrar pesaje (ej. bruto 56 000, tara 15 900)
   → ver conciliación → agregar lotes → imprimir **Etiquetas QR** → cerrar recepción.
2. **Ubicar lotes** (`lquispe`): escanear/escribir el código del lote → ver las 3 ubicaciones sugeridas
   → escanear/escribir la ubicación → confirmar (se registra INGRESO en el kárdex).
3. **Pedidos** (`mrojas`): abrir el pedido pendiente → *Generar picking* (asigna lotes FIFO y reserva stock).
4. **Picking** (`lquispe`, desde el celular): escanear ubicación y lote de cada tarea → completar.
5. **Despachos** (`mrojas`): despachar el pedido listo → se emite la **guía de remisión** (imprimible / PDF)
   y se registra la SALIDA en el kárdex.
6. **Inventario**: stock en tiempo real, kárdex (exportable a Excel/CSV) y trazabilidad por lote.
7. **Conteo cíclico** (`controller` programa y cuenta, `jefe` aprueba ajustes).
8. **Panel** (`jefe`): stock crítico, ocupación por zona, despachos del día, exactitud de inventario.

Archivo de ejemplo para *Pedidos → Importar CSV*: `docs/pedidos-ejemplo.csv`.

## 5. Barra de tareas pendientes

Debajo de la barra superior aparece **"Por hacer"** con lo que falta en cada etapa (camiones en patio,
recepciones por cerrar, lotes por ubicar, pedidos sin picking, pickings en curso, pedidos por despachar,
ajustes por aprobar y conteos abiertos). Cada usuario ve solo las tareas de su rol y el menú lateral muestra
contadores. Las pantallas de recepción y pedido tienen una barra de pasos con el **siguiente paso** a realizar.

## 6. Dónde conseguir los QR

- Lotes: *Recepción* → abrir una recepción → **Etiquetas QR**.
- Ubicaciones: *Maestros → Ubicaciones* → elegir zona → **Etiquetas QR**.
Se pueden imprimir o escanear directamente desde la pantalla de la PC; también se puede escribir el código.

## 7. Escaneo QR en celulares

La cámara del navegador solo funciona en **HTTPS** o en `localhost`. Para probar desde un celular en la
misma red puede:
- usar un túnel HTTPS (ngrok, Cloudflare Tunnel) hacia el puerto 8080, o
- en Chrome Android activar `chrome://flags/#unsafely-treat-insecure-origin-as-secure` con la IP de la PC.

Siempre se puede escribir el código manualmente en el campo.

## 8. Estructura

```
src/main/java/com/acerlong/acerlong_vws/
├── config/       SecurityConfig, DataInitializer, GlobalControllerAdvice
├── common/       BusinessException, SecurityUtils
├── seguridad/    Usuario, Rol, UsuarioDetailsService, UsuarioController
├── maestros/     Producto, Zona, Ubicacion, Cliente, Transportista (+ repos y controlador)
├── recepcion/    Recepcion, Lote, RecepcionService, RecepcionController
├── inventario/   Stock, MovimientoKardex, InventarioService, SugerenciaUbicacionService, controladores
├── despacho/     Pedido, OrdenPicking, Despacho, servicios y controladores
├── conteo/       ConteoCiclico, DetalleConteo, ConteoService, ConteoController
├── panel/        PanelService, PanelController (panel y reportes)
└── auditoria/    Auditoria, AuditoriaService
src/main/resources/templates/   vistas Thymeleaf (una carpeta por módulo + fragments/)
src/main/resources/static/      css/app.css, js/escaner-qr.js
```

## 9. Requerimientos cubiertos

| RF | Funcionalidad | Ruta |
|----|---------------|------|
| RF001–RF003 | Arribo, guía y conciliación guía vs balanza | `/recepciones` |
| RF004 | Lotes y etiquetas QR | `/recepciones/{id}` → Etiquetas QR |
| RF005, RF024 | Zonas, ubicaciones y maestros | `/maestros/...` |
| RF006–RF008 | Sugerencia de ubicación, confirmación por QR, traslados | `/ubicaciones` |
| RF009–RF011 | Pedidos (manual / CSV), picking FIFO con escaneo QR | `/pedidos`, `/picking` |
| RF012–RF013 | Pesaje de salida y guía de remisión | `/despachos` |
| RF014–RF015 | Stock en tiempo real y kárdex (CSV) | `/inventario/stock`, `/inventario/kardex` |
| RF016–RF017 | Conteos cíclicos y aprobación de ajustes | `/conteos` |
| RF018 | Trazabilidad por lote | `/inventario/trazabilidad` |
| RF019–RF022 | Panel y reportes | `/panel`, `/reportes` |
| RF023, RF025 | Login por roles y auditoría | `/admin/usuarios`, `/admin/auditoria` |

## 10. Pruebas

```bash
./mvnw test
```

`DominioTest` prueba las reglas de negocio sin base de datos (conciliación de pesos, capacidad de
ubicaciones, familias por zona, peso proporcional del lote). `AcerlongVwsApplicationTests` está
deshabilitada porque necesita MySQL.

## 11. Notas de alcance (prototipo académico)

- La guía de remisión se genera como página imprimible (Imprimir → Guardar como PDF); no se envía a SUNAT/OSE.
- Los códigos QR de las etiquetas se generan en el navegador (qrcodejs) y la lectura usa html5-qrcode.
- El saldo del kárdex se calcula en `InventarioService` dentro de la misma transacción que modifica el stock.

## Inicio rápido en Windows

Ejecute una sola vez en PowerShell:

```powershell
.\start.ps1
```

El script inicia Docker Desktop si es necesario, levanta MySQL 8.4, espera a que esté listo, detecta Java y ejecuta Spring Boot. La aplicación quedará disponible en http://localhost:8080.

Para detener únicamente la base de datos sin borrar sus datos:

```powershell
.\stop.ps1
```

## Administración de la base de datos

Con Docker puede inspeccionar y ejecutar SQL sin instalar otro servidor:

```powershell
# Conectarse a MySQL
 docker exec -it acerlong-mysql mysql -uroot -proot acerlong_vws

# Mostrar tablas
 docker exec -it acerlong-mysql mysql -uroot -proot -e "USE acerlong_vws; SHOW TABLES;"

# Exportar respaldo
 docker exec acerlong-mysql mysqldump -uroot -proot acerlong_vws > respaldo.sql

# Restaurar respaldo
Get-Content respaldo.sql | docker exec -i acerlong-mysql mysql -uroot -proot acerlong_vws

# Ver registros de MySQL
 docker logs acerlong-mysql
```

También puede usar MySQL Workbench, DBeaver o HeidiSQL con:

- Servidor: `localhost`
- Puerto: `3306`
- Base: `acerlong_vws`
- Usuario: `root`
- Contraseña: `root`

Para comenzar con datos demo desde una base vacía:

```powershell
.\reset-db.ps1
.\start.ps1
```

La contraseña predeterminada de Docker coincide con la aplicación. Si cambia `MYSQL_ROOT_PASSWORD`, también debe cambiar `DB_PASS` al iniciar.
