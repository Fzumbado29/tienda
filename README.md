# Tienda

## Ejecutar en local

Clone [el repositorio Tienda](https://github.com/Fzumbado29/tienda) con una cuenta de GitHub que tenga acceso y abra la rama compartida para la revisión.

1. Abra el proyecto Maven en NetBeans con JDK 21 o use Maven desde la carpeta que contiene `pom.xml`.
2. En una instancia local de MySQL, ejecute el `creaTablas.sql` de `RecursosLec03` con una cuenta administradora. Ese script reemplaza el esquema `techshop`, así que úselo para preparar una instancia de pruebas.
3. Seleccione el esquema `techshop` y ejecute también [registro.sql](src/main/resources/registro.sql) con esa cuenta. El usuario de aplicación que crea el material de clase tiene permisos de lectura y escritura de datos. Una vez creada la tabla, configure `SPRING_SQL_INIT_MODE=never` para que el usuario de aplicación pueda arrancar con esos permisos.
4. Ejecute `mvn spring-boot:run` o use **Run** en NetBeans. Abra [la Tienda](http://localhost:8080).

La conexión predeterminada usa el esquema y el usuario de demostración del SQL de clase. Para otra instancia, puede definir `TIENDA_DB_URL`, `TIENDA_DB_USER` y `TIENDA_DB_PASSWORD`. También puede crear `application-local.properties` junto a `pom.xml` y usar las propiedades de Spring directamente. Git ignora este archivo.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/techshop
spring.datasource.username=usuario_de_mysql
spring.datasource.password=clave_local_de_mysql
spring.sql.init.mode=never
```

## Probar desde la aplicación

- Entre al catálogo y agregue un producto con existencias. Abra **Ver Carrito**, cambie una cantidad y compruebe el total. Con un usuario activo del esquema de clase, complete la compra y abra la factura.
- Entre con un usuario con rol `ADMIN`. En **Administración**, abra el listado de constantes y **Permisos**. Busque un usuario, asígnele un rol disponible y compruebe que se puede revocar.

## Firebase y correo

El catálogo, el carrito y la administración de constantes y permisos funcionan con MySQL. Para subir una imagen, indique el archivo local de cuenta de servicio con `TIENDA_FIREBASE_CREDENTIALS` (por ejemplo, `file:C:/datos/firebase.json`) y el bucket con `TIENDA_FIREBASE_BUCKET`. `TIENDA_FIREBASE_PATH` permite cambiar la carpeta dentro del bucket. Las propiedades equivalentes en `application-local.properties` son `firebase.credentials`, `firebase.bucket.name` y `firebase.storage.path`.

Para probar los correos de activación y recuperación, configure `TIENDA_MAIL_USERNAME`, `TIENDA_MAIL_PASSWORD` y, si cambia la dirección de la aplicación, `TIENDA_URL`. Puede definir `spring.mail.username`, `spring.mail.password` y `servidor.http` en el archivo local. Guarde el JSON de Firebase y la configuración privada fuera del repositorio.
