# Proveeduría escolar – Portafolio de evidencias

Sistema de consola en Java para administrar una proveeduría escolar: productos (uniformes y libros),
clientes, inventario y ventas. Los datos se guardan en MySQL.

**Curso:** SOFT-04 Programación Orientada a Objetos – CENFOTEC
**Estudiante:** Silvia Calvo G.

## Arquitectura

El proyecto usa los patrones **MVC** y **DAO**:

```
Menu (ui) → Controller (tl) → Gestor (bl.logic) → DAO (dl.daos) → MySQL
```

| Paquete | Responsabilidad |
|---|---|
| `cg.sil.ui` | Vista: menú de consola. Solo lee y muestra, sin lógica de negocio. |
| `cg.sil.tl` | Controlador: conecta la vista con la lógica y convierte errores de SQL. |
| `cg.sil.bl.entities` | Entidades: `Producto` (abstracta), `Libro`, `LibroLectura`, `LibroEjercicios`, `Uniforme`, `Cliente`, `Venta`, `DetalleVenta`, `Inventario`, `Canasta` e interfaz `Totalizable`. |
| `cg.sil.bl.logic` | Gestores: reglas de negocio de productos, clientes y ventas. |
| `cg.sil.bl.exceptions` | Excepciones propias: `DatoInvalidoException`, `StockInsuficienteException`, `ProductoNoEncontradoException`, `PersistenciaException`. |
| `cg.sil.dl` | Conexión a MySQL (`Connector`, `DBAccess`). |
| `cg.sil.dl.daos` | Acceso a datos: `DAOProducto`, `DAOCliente`, `DAOVenta`. |
| `cg.sil.utils` | `Validador`: validaciones reutilizables. |

## Pilares de la POO aplicados

- **Abstracción:** `Producto` es abstracta y define `getCategoria()`; `Totalizable` es una interfaz.
- **Herencia:** `Libro`, `Uniforme`, `LibroLectura` y `LibroEjercicios` heredan de `Producto`.
- **Polimorfismo:** el listado de productos llama a `getCategoria()` y `toString()` sin conocer la subclase.
- **Encapsulamiento:** atributos privados, getters y setters con validación en constructores y setters.
- **Relaciones:** asociación (`Venta`–`Cliente`), composición (`Venta`–`DetalleVenta`), agregación (`Inventario`–`Producto`) y dependencia (`Cliente.comprar(Canasta)`).

## Persistencia

- Los datos se cargan de MySQL a memoria al iniciar el programa.
- Cada cambio se guarda **primero en la base de datos** y solo después en memoria.
- Confirmar una venta guarda la venta, sus detalles y el descuento de stock en **una sola transacción**.

## Cómo ejecutarlo

1. **Requisitos:** JDK instalado y un servidor MySQL o MariaDB.
2. **Base de datos:** ejecute el script `docs/sql/database.sql` en su cliente MySQL (por ejemplo Beekeeper Studio).
3. **Credenciales:** copie `DB.properties.example` como `DB.properties` en la raíz del proyecto y complete su usuario y contraseña:
   ```
   db.url=jdbc:mysql://localhost:3306/proveeduria
   db.usuario=su_usuario
   db.contrasenia=su_contrasenia
   ```
   `DB.properties` está en `.gitignore`: nunca se sube al repositorio.
4. **Conector:** agregue `lib/mysql-connector-j-26.10.0.jar` a las librerías del proyecto (en IntelliJ: *File → Project Structure → Libraries → + → Java*).
5. **Ejecutar:** corra la clase `cg.sil.Main`.

## Documentación

- Diagrama UML: `docs/uml/`
- Script de base de datos: `docs/sql/database.sql`
